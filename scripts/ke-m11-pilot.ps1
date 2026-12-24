param([switch]$IsolatedFailureTest,[switch]$BenchmarkRanking,[switch]$TaskContext,[string]$GatewayDir,[switch]$AvaliarAgente,[string]$SnapshotSha='31a2eecf88cee7c10a127081864a44fe1a1e43ee')
if($BenchmarkRanking){$IsolatedFailureTest=$true}
if($GatewayDir){$TaskContext=$true}
if($AvaliarAgente -and !$GatewayDir){throw 'AvaliarAgente exige GatewayDir'}
$ErrorActionPreference='Stop'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Set-Location $root
$utf=[Text.UTF8Encoding]::new($false)
$repo='vinicius-ssantos/engineering-knowledge-engine'
if($SnapshotSha -notmatch '^[0-9a-f]{40}$'){throw 'snapshot invalido'}
$sha=(git rev-parse HEAD).Trim()
if($TaskContext){
  if($BenchmarkRanking){throw 'escolha um ensaio por vez'}
  if(git status --porcelain){throw 'workspace alterado'}
  $SnapshotSha=$sha
}
if($IsolatedFailureTest){
  if($PSVersionTable.PSVersion -lt [version]'7.4'){throw 'PowerShell 7.4 necessario'}
  if(git status --porcelain){throw 'workspace alterado'}
  if(Get-NetTCPConnection -LocalPort 18083,55439,11434 -State Listen -ErrorAction SilentlyContinue){throw 'porta do piloto ocupada'}
}
$jar=Join-Path $root 'target/engineering-knowledge-engine-0.0.1-SNAPSHOT.jar'
if(!(Test-Path $jar)){throw 'Execute mvnw verify primeiro'}
$java='C:\Program Files\Java\jdk-21\bin\java.exe'
if(!(Test-Path $java)){throw 'JDK21 ausente'}
$name='ke-m11-pilot-20261210'
if(docker ps -a --filter ('name=^/'+$name+'$') --format '{{.Names}}'){throw 'fixture existente; nao reutilizar'}
$dir=Join-Path $env:TEMP ('ke-m11-pilot-'+[guid]::NewGuid().ToString('N'))
[void][IO.Directory]::CreateDirectory($dir)
$proc=$null;$api=$null;$started=$false;$gw=$null
# taskkill /T encerra só a árvore do processo que este script iniciou.
function Stop-Gateway{if($script:gw -and !$script:gw.HasExited){taskkill /PID $script:gw.Id /T /F | Out-Null;$script:gw.WaitForExit()};$script:gw=$null}
$checks=[ordered]@{}
$metrics=[ordered]@{}
function Hash-Text([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{return -join ($h.ComputeHash([Text.Encoding]::UTF8.GetBytes($s))|ForEach-Object{$_.ToString('x2')})}finally{$h.Dispose()}}
function Ram {return (Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory/1MB}
$ollama=$null
$samples=[Collections.Generic.List[object]]::new()
$elapsed=[Diagnostics.Stopwatch]::StartNew()
$phaseName='preflight'
function ResourceCheck([int]$minimum){
  $free=Ram
  if($free -lt $minimum){throw 'RAM abaixo do limite de seguranca'}
  if($IsolatedFailureTest){
    $gpu=nvidia-smi --query-gpu=memory.used --format=csv,noheader,nounits
    if($LASTEXITCODE -ne 0 -or @($gpu).Count -ne 1 -or $gpu -notmatch '^[0-9]+$'){throw 'VRAM indisponivel ou ambigua'}
    $samples.Add([ordered]@{ms=$elapsed.ElapsedMilliseconds;phase=$phaseName;ram_free_gib=[math]::Round($free,3);vram_used_mib=[int]$gpu})
  }
}
function Start-PilotOllama {
  if(Get-NetTCPConnection -LocalPort 11434 -State Listen -ErrorAction SilentlyContinue){throw 'porta do Ollama ocupada'}
  $modelRoot=Join-Path $dir 'models'
  $relative='manifests/registry.ollama.ai/library/qwen3-embedding/0.6b'
  $source=Join-Path $HOME '.ollama/models'
  $dest=Join-Path $modelRoot $relative
  [void][IO.Directory]::CreateDirectory((Split-Path $dest))
  [void][IO.Directory]::CreateDirectory((Join-Path $modelRoot 'blobs'))
  Copy-Item -LiteralPath (Join-Path $source $relative) -Destination $dest
  if((Get-FileHash -LiteralPath $dest).Hash -ne 'ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d'){throw 'manifesto local divergente'}
  $model=Get-Content -LiteralPath $dest -Raw | ConvertFrom-Json
  foreach($blob in @($model.config)+@($model.layers)){
    if($blob.digest -notmatch '^sha256:[0-9a-f]{64}$'){throw 'digest invalido'}
    $file='blobs/'+$blob.digest.Replace(':','-')
    $copy=Join-Path $modelRoot $file
    Copy-Item -LiteralPath (Join-Path $source $file) -Destination $copy
    if((Get-FileHash -LiteralPath $copy).Hash -ne $blob.digest.Substring(7)){throw 'blob divergente'}
  }
  $config=@{OLLAMA_HOST='127.0.0.1:11434';OLLAMA_MODELS=$modelRoot;OLLAMA_NO_CLOUD='1';OLLAMA_NOPRUNE='1'}
  $script:ollama=Start-Process -FilePath (Get-Command ollama.exe).Source -ArgumentList 'serve' -Environment $config -WindowStyle Hidden -PassThru -RedirectStandardError (Join-Path $dir 'ollama.err') -RedirectStandardOutput (Join-Path $dir 'ollama.out')
  for($i=0;$i -lt 30;$i++){
    if($ollama.HasExited){throw 'Ollama proprio encerrou'}
    if(Get-NetTCPConnection -LocalPort 11434 -State Listen -OwningProcess $ollama.Id -ErrorAction SilentlyContinue){
      try{
        $catalog=Invoke-RestMethod -Uri 'http://127.0.0.1:11434/api/tags' -NoProxy -MaximumRedirection 0 -TimeoutSec 2
        if($catalog.models){return}
      }catch [System.Threading.Tasks.TaskCanceledException]{}
    }
    if($elapsed.Elapsed.TotalSeconds -ge 45){break}
    Start-Sleep -Milliseconds 300
  }
  throw 'Ollama proprio indisponivel'
}
function Assert-Unavailable([string]$check){
  $r=Invoke-WebRequest -Uri $readyUri -Headers @{Authorization='Bearer '+$token} -TimeoutSec 15 -SkipHttpErrorCheck -MaximumRedirection 0
  Expect ($r.StatusCode -eq 503 -and ($r.Content|ConvertFrom-Json).status -eq 'UNAVAILABLE') ('readiness_'+$check)
  $live=Invoke-RestMethod -Uri 'http://127.0.0.1:18083/api/v1/health/live' -TimeoutSec 5
  Expect ($live.status -eq 'UP') ('liveness_'+$check)
}
function JavaProcess([string]$phase,[string[]]$arguments){
  $out=Join-Path $dir ($phase+'.out')
  $err=Join-Path $dir ($phase+'.err')
  $a=@('-Xmx512m','-jar',$jar)+$arguments
  $script:phaseName=$phase
  $child=Start-Process -WindowStyle Hidden -FilePath $java -ArgumentList $a -PassThru -RedirectStandardOutput $out -RedirectStandardError $err; $null=$child.Handle; return $child
}
function Wait-Owned($p,[int]$seconds){
  $sw=[Diagnostics.Stopwatch]::StartNew()
  while(!$p.HasExited){
    if($sw.Elapsed.TotalSeconds -ge $seconds){throw 'timeout subprocesso proprio'}
    ResourceCheck 4
    Start-Sleep -Milliseconds 500
    $p.Refresh()
  }
  $p.WaitForExit(); if($null -eq $p.ExitCode -or $p.ExitCode -ne 0){throw ('Java falhou: '+$p.ExitCode)}
}
function Sql([string]$s){
  $out=$s|docker exec -i $name psql -X -q -v ON_ERROR_STOP=1 -U postgres -d ke_m11_pilot
  if($LASTEXITCODE -ne 0){throw 'SQL fixture falhou'}
  return $out
}
function Http([string]$path,[string]$json,[string]$token){
  ResourceCheck 4
  $headers=@{}
  if($token){$headers.Authorization='Bearer '+$token}
  $sw=[Diagnostics.Stopwatch]::StartNew()
  try{
    $r=Invoke-WebRequest -UseBasicParsing -Uri ('http://127.0.0.1:18083'+$path) -Method Post -ContentType 'application/json' -Headers $headers -Body ([Text.Encoding]::UTF8.GetBytes($json)) -TimeoutSec 30 -MaximumRedirection 0
    return [pscustomobject]@{code=[int]$r.StatusCode;data=([Text.Encoding]::UTF8.GetString($r.RawContentStream.ToArray())|ConvertFrom-Json);ms=[math]::Round($sw.Elapsed.TotalMilliseconds,2);bytes=$r.RawContentStream.Length}
  }catch{
    if($_.Exception.Response){return [pscustomobject]@{code=[int]$_.Exception.Response.StatusCode;data=$null;ms=[math]::Round($sw.Elapsed.TotalMilliseconds,2);bytes=0}}
    throw
  }
}
function Expect($ok,[string]$check){if(!$ok){throw ('FAIL '+$check)};$checks[$check]='PASS';Write-Output ('PASS '+$check)}
try{
  $ram=@()
  for($i=0;$i -lt 5;$i++){
    ResourceCheck 8
    $ram+=Ram
    if($ram[-1] -lt 8){throw 'preflight RAM'}
    if((Get-PSDrive C).Free/1GB -lt 15){throw 'preflight disco'}
    Start-Sleep -Milliseconds 250
  }
  if($IsolatedFailureTest){Start-PilotOllama}
  $models=(Invoke-RestMethod -Uri 'http://127.0.0.1:11434/api/tags' -MaximumRedirection 0 -TimeoutSec 3).models
  Expect (@($models|Where-Object{$_.name -eq 'qwen3-embedding:0.6b' -and $_.digest -eq 'ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d'}).Count -eq 1) 'modelo_local_digest'
  $metrics.ram_preflight_min_gib=[math]::Round(($ram|Measure-Object -Minimum).Minimum,2)
  $env:POSTGRES_PASSWORD=[guid]::NewGuid().ToString('N')
  $writer=[guid]::NewGuid().ToString('N');$reader=[guid]::NewGuid().ToString('N')
  docker run --rm -d --pull never --name $name --memory 512m --cpus 1 -p '127.0.0.1:55439:5432' -e POSTGRES_PASSWORD -e POSTGRES_DB=ke_m11_pilot pgvector/pgvector@sha256:b513c48566e4777cd3370451400000c78eda6a08131d68f4c31d4a76f27bd8fd | Out-Null
  if($LASTEXITCODE -ne 0){throw 'container fixture falhou'}
  $started=$true
  $ready=$false
  for($i=0;$i -lt 30;$i++){docker exec $name pg_isready -h 127.0.0.1 -U postgres -d ke_m11_pilot | Out-Null;if($LASTEXITCODE -eq 0){$ready=$true;break};Start-Sleep -Milliseconds 500}
  if(!$ready){throw 'DB indisponivel'}
  $schema=[IO.File]::ReadAllText((Join-Path $root 'src/main/resources/db/schema-v1.sql'))
  Sql $schema|Out-Null
  $sql="CREATE ROLE ke_writer LOGIN PASSWORD '$writer'; CREATE ROLE ke_reader LOGIN PASSWORD '$reader'; REVOKE ALL ON ke_snapshot_v1,ke_chunk_v1 FROM PUBLIC; GRANT USAGE ON SCHEMA public TO ke_writer,ke_reader; GRANT SELECT,INSERT ON ke_snapshot_v1,ke_chunk_v1 TO ke_writer; GRANT USAGE,SELECT ON SEQUENCE ke_chunk_v1_id_seq TO ke_writer; GRANT SELECT ON ke_snapshot_v1,ke_chunk_v1 TO ke_reader;"
  Sql $sql|Out-Null
  if($BenchmarkRanking){
    . (Join-Path $PSScriptRoot 'ke-m11-ranking.ps1')
    return
  }
  $manifest=Join-Path $dir 'manifest.json'
  $paths=@('docs/adr/0001-boundary.md','docs/adr/0003-autonomia-sem-gate-humano.md','docs/adr/0004-produto-e-qualificacao-m11.md','docs/THREAT-MODEL.md')
  $tarefaArgs=@()
  if($TaskContext){
    $plano=[IO.File]::ReadAllText((Join-Path $root 'benchmark/tarefas-m12-smoke.json'),$utf)|ConvertFrom-Json
    $paths=@($plano.paths)
    if($AvaliarAgente){$fase3=[IO.File]::ReadAllText((Join-Path $root 'benchmark/tarefas-fase3.json'),$utf)|ConvertFrom-Json;$paths=@($fase3.paths)}
    $tarefaArgs=@('--ke.v1.tarefa.enabled=true')
    if($GatewayDir){$tarefaArgs+='--ke.v1.mcp.enabled=true'}
  }
  [IO.File]::WriteAllText($manifest,(@{repository=$repo;commitSha=$SnapshotSha;paths=$paths}|ConvertTo-Json -Compress),$utf)
  $env:SPRING_DATASOURCE_URL='jdbc:postgresql://127.0.0.1:55439/ke_m11_pilot'
  $env:SPRING_DATASOURCE_USERNAME='ke_writer';$env:SPRING_DATASOURCE_PASSWORD=$writer
  $ingestArgs=@('--spring.profiles.active=recuperacao-pgvector,ingestao-corpus',('--ke.v1.repo-root='+$root),('--ke.v1.manifest-file='+$manifest),('--ke.v1.allowed-repository='+$repo),('--ke.v1.allowed-commit='+$SnapshotSha))
  $proc=JavaProcess 'ingest' $ingestArgs
  $limiteIngestao=180;if($AvaliarAgente){$limiteIngestao=1200}
  Wait-Owned $proc $limiteIngestao
  $row=docker exec $name psql -U postgres -d ke_m11_pilot -At -F '|' -c 'SELECT geracao,total_chunks,repositorio,commit_sha FROM ke_snapshot_v1;'
  if($LASTEXITCODE -ne 0 -or @($row).Count -ne 1){throw 'geracao nao publicada'}
  $parts=$row.Split('|');$gen=$parts[0];$chunks=[int]$parts[1]
  Expect ($gen -match '^[0-9a-f]{64}$' -and $chunks -gt 0 -and $parts[2] -eq $repo -and $parts[3] -eq $SnapshotSha) 'ingestao_real_git_ollama_pgvector'
  $metrics.chunks=$chunks
  $proc=JavaProcess 'ingest-repeat' $ingestArgs
  Wait-Owned $proc $limiteIngestao
  $count=docker exec $name psql -U postgres -d ke_m11_pilot -Atc 'SELECT count(*) FROM ke_chunk_v1;'
  Expect ([int]$count -eq $chunks) 'reingestao_idempotente'
  # Actual DB permissions, not application simulation. Check privileges without performing a mutation.
  $priv=docker exec $name psql -U postgres -d ke_m11_pilot -Atc "SELECT has_table_privilege('ke_reader','ke_chunk_v1','SELECT') AND NOT has_table_privilege('ke_reader','ke_chunk_v1','INSERT,UPDATE,DELETE') AND NOT has_table_privilege('ke_writer','ke_chunk_v1','UPDATE,DELETE');"
  Expect ($priv -eq 't') 'segregacao_roles'
  $env:SPRING_DATASOURCE_USERNAME='ke_reader';$env:SPRING_DATASOURCE_PASSWORD=$reader
  $token=[guid]::NewGuid().ToString('N')+[guid]::NewGuid().ToString('N')
  $grant=Join-Path $dir 'grants.json'
  $g=[ordered]@{tokenSha256=(Hash-Text $token);identity='ke-local-pilot';repository=$repo;commitSha=$SnapshotSha;generation=$gen;expiresAt=[DateTime]::UtcNow.AddMinutes($(if($AvaliarAgente){90}else{15})).ToString('o');revoked=$false}
  [IO.File]::WriteAllText($grant,(@{grants=@($g)}|ConvertTo-Json -Depth 5 -Compress),$utf)
  $api=JavaProcess 'api' (@('--spring.profiles.active=recuperacao-pgvector,contexto-api','--server.port=18083',('--ke.v1.grants-file='+$grant))+$tarefaArgs)
  $body=[ordered]@{repositorio=$repo;commitSha=$SnapshotSha;geracao=$gen;consulta='autonomia';modo='lexical';limite=5;kRrf=60}
  $json=$body|ConvertTo-Json -Compress
  $ready=$false
  for($i=0;$i -lt 40;$i++){
    if($api.HasExited){throw 'API encerrou'}
    try{$r=Http '/api/v1/contexto' $json $token;if($r.code -eq 200){$ready=$true;break}}catch{}
    Start-Sleep -Milliseconds 500
  }
  if(!$ready){throw 'API nao respondeu'}
  foreach($mode in @('lexical','vetorial','hibrida')){
    $body.modo=$mode;$json=$body|ConvertTo-Json -Compress
    $r=Http '/api/v1/contexto' $json $token
    Expect ($r.code -eq 200 -and $r.data.status -eq 'OK' -and $r.data.chunks.Count -gt 0 -and $r.bytes -le 50000) ('http_real_'+$mode)
    foreach($c in $r.data.chunks){
      if($c.repositorio -ne $repo -or $c.commitSha -ne $SnapshotSha -or $c.geracao -ne $gen -or (Hash-Text $c.conteudo) -ne $c.conteudoHash -or $c.confiabilidade -ne 'nao_confiavel'){throw 'procedencia divergente'}
    }
    $metrics[$mode+'_smoke_ms']=$r.ms
    if($IsolatedFailureTest){
      $phaseName='smoke-'+$mode
      $times=foreach($iteration in 1..5){
        $sample=Http '/api/v1/contexto' $json $token
        if($sample.code -ne 200 -or $sample.data.status -ne 'OK'){throw 'falha em consulta aquecida'}
        $sample.ms
      }
      $ordered=@($times|Sort-Object)
      $metrics[$mode+'_warm']=[ordered]@{samples_ms=$times;p50_ms=$ordered[2];p95_ms=$ordered[4];tokens='UNKNOWN'}
    }
  }
  if($TaskContext){
    $phaseName='tarefas'
    $metrics.tarefas=@(foreach($t in $plano.tarefas){
      $pedido=[ordered]@{schemaVersion=1;tarefaRef=$t.ref;tipo=$t.tipo;objetivo=$t.objetivo;repositorio=$repo;commitSha=$SnapshotSha;geracao=$gen;modo='hibrida';maxBytes=50000;prazoMs=30000}
      $p=Http '/api/v1/tarefa/contexto' ($pedido|ConvertTo-Json -Compress) $token
      $unica=[ordered]@{repositorio=$repo;commitSha=$SnapshotSha;geracao=$gen;consulta=$t.objetivo;modo='hibrida';limite=10;kRrf=60}
      $u=Http '/api/v1/contexto' ($unica|ConvertTo-Json -Compress) $token
      if($p.code -ne 200 -or $u.code -ne 200){throw ('tarefa sem resposta '+$t.ref+' '+$p.code+' '+$u.code)}
      foreach($c in $p.data.evidencias){if((Hash-Text $c.conteudo) -ne $c.conteudoHash){throw 'evidencia divergente'}}
      # Exploratório: mesmo orçamento aproximado da consulta única.
      $pedido.maxBytes=20000
      $e=Http '/api/v1/tarefa/contexto' ($pedido|ConvertTo-Json -Compress) $token
      if($e.code -ne 200){throw ('pacote reduzido sem resposta '+$t.ref)}
      $ec=@($e.data.evidencias|ForEach-Object{$_.caminho}|Select-Object -Unique)
      # Latência aquecida do pacote completo, depois das chamadas acima.
      $pedido.maxBytes=50000
      $amostras=@(foreach($n in 1..5){
        $a=Http '/api/v1/tarefa/contexto' ($pedido|ConvertTo-Json -Compress) $token
        if($a.code -ne 200){throw ('amostra sem resposta '+$t.ref)}
        $a.ms
      })
      $pc=@($p.data.evidencias|ForEach-Object{$_.caminho}|Select-Object -Unique)
      $uc=@($u.data.chunks|ForEach-Object{$_.caminho}|Select-Object -Unique)
      [ordered]@{ref=$t.ref;tipo=$t.tipo;esperados=@($t.esperados).Count
        pacote_acertos=@($t.esperados|Where-Object{$pc -contains $_}).Count;pacote_status=$p.data.status;pacote_trechos=@($p.data.evidencias).Count;pacote_omitidas=$p.data.orcamento.omitidas;pacote_bytes=$p.bytes;pacote_ms=$p.ms
        amostras_ms=$amostras
        reduzido_acertos=@($t.esperados|Where-Object{$ec -contains $_}).Count;reduzido_status=$e.data.status;reduzido_trechos=@($e.data.evidencias).Count;reduzido_bytes=$e.bytes
        unica_acertos=@($t.esperados|Where-Object{$uc -contains $_}).Count;unica_trechos=@($u.data.chunks).Count;unica_bytes=$u.bytes;unica_ms=$u.ms}
    })
    $checks.tarefas_executadas='PASS'
  }
  if($GatewayDir){
    . (Join-Path $PSScriptRoot 'ke-m11-gateway.ps1')
  }
  $phaseName='health'
  $checks.procedencia_trechos='PASS'
  Expect ((Http '/api/v1/contexto' $json '').code -eq 403) 'sem_credencial'
  $body.commitSha='a'*40
  Expect ((Http '/api/v1/contexto' ($body|ConvertTo-Json -Compress) $token).code -eq 403) 'sha_forgado'
  $body.commitSha=$SnapshotSha;$json=$body|ConvertTo-Json -Compress
  Expect ((Http '/api/contexto' $json $token).code -eq 403) 'legado_bloqueado'
  $live=Invoke-RestMethod -Uri 'http://127.0.0.1:18083/api/v1/health/live' -TimeoutSec 5
  Expect ($live.status -eq 'UP') 'liveness_real'
  $readyUri='http://127.0.0.1:18083/api/v1/health/ready?repositorio='+[Uri]::EscapeDataString($repo)+'&commitSha='+$SnapshotSha+'&geracao='+$gen
  $health=Invoke-RestMethod -Uri $readyUri -Headers @{Authorization='Bearer '+$token} -TimeoutSec 10
  Expect ($health.status -eq 'READY') 'readiness_real'
  $phaseName='backup'
  # Dump and restore only the disposable database, never the shared instance.
  docker exec $name pg_dump -U postgres -Fc -f /tmp/ke-m11.dump ke_m11_pilot
  if($LASTEXITCODE -ne 0){throw 'backup falhou'}
  $dump=docker exec $name sha256sum /tmp/ke-m11.dump
  if($LASTEXITCODE -ne 0 -or $dump -notmatch '^([a-f0-9]{64}) '){throw 'hash do backup indisponivel'}
  $metrics.dump_sha256=$Matches[1]
  docker exec $name createdb -U postgres ke_m11_restore
  if($LASTEXITCODE -ne 0){throw 'database restore falhou'}
  docker exec $name pg_restore -U postgres -d ke_m11_restore --exit-on-error /tmp/ke-m11.dump
  if($LASTEXITCODE -ne 0){throw 'restore falhou'}
  $after=docker exec $name sha256sum /tmp/ke-m11.dump
  Expect ($LASTEXITCODE -eq 0 -and $dump -eq $after) 'dump_integro'
  $logical="SELECT encode(sha256(convert_to(jsonb_build_array((SELECT jsonb_agg(s ORDER BY geracao) FROM ke_snapshot_v1 s),(SELECT jsonb_agg(c ORDER BY id) FROM ke_chunk_v1 c))::text,'UTF8')),'hex');"
  $original=docker exec $name psql -U postgres -d ke_m11_pilot -Atc $logical
  if($LASTEXITCODE -ne 0 -or $original -notmatch '^[a-f0-9]{64}$'){throw 'hash logico indisponivel'}
  $restored=docker exec $name psql -U postgres -d ke_m11_restore -Atc $logical
  Expect ($LASTEXITCODE -eq 0 -and $original -eq $restored) 'restore_hash_logico'
  $metrics.logical_sha256=$original
  Stop-Process -Id $api.Id -Force; $api.WaitForExit()
  $env:SPRING_DATASOURCE_URL='jdbc:postgresql://127.0.0.1:55439/ke_m11_restore'
  $api=JavaProcess 'restore-api' @('--spring.profiles.active=recuperacao-pgvector,contexto-api','--server.port=18083',('--ke.v1.grants-file='+$grant))
  $ready=$false
  for($i=0;$i -lt 40;$i++){
    if($api.HasExited){throw 'API restore encerrou'}
    try{$r=Http '/api/v1/contexto' $json $token;if($r.code -eq 200 -and $r.data.status -eq 'OK'){$ready=$true;break}}catch{}
    Start-Sleep -Milliseconds 500
  }
  Expect $ready 'backup_restore_consulta_real'
  foreach($c in $r.data.chunks){
    if($c.repositorio -ne $repo -or $c.commitSha -ne $SnapshotSha -or $c.geracao -ne $gen -or (Hash-Text $c.conteudo) -ne $c.conteudoHash){throw 'restore procedencia divergente'}
  }
  if($IsolatedFailureTest){
    $phaseName='db-off'
    Sql 'ALTER DATABASE ke_m11_restore ALLOW_CONNECTIONS false;' | Out-Null
    try{
      Assert-Unavailable 'db_off'
      Expect ((Http '/api/v1/contexto' $json $token).code -eq 503) 'consulta_db_off'
    }finally{Sql 'ALTER DATABASE ke_m11_restore ALLOW_CONNECTIONS true;' | Out-Null}
    $health=Invoke-RestMethod -Uri $readyUri -Headers @{Authorization='Bearer '+$token} -TimeoutSec 10
    Expect ($health.status -eq 'READY') 'db_recuperado'
    $phaseName='ollama-off'
    if($ollama.HasExited){throw 'Ollama encerrou antes do teste'}
    $ollama.Kill($true)
    $ollama.WaitForExit()
    Assert-Unavailable 'ollama_off'
    $body.modo='vetorial'
    Expect ((Http '/api/v1/contexto' ($body|ConvertTo-Json -Compress) $token).code -eq 503) 'vetorial_ollama_off'
    $body.modo='lexical'
    $lex=Http '/api/v1/contexto' ($body|ConvertTo-Json -Compress) $token
    Expect ($lex.code -eq 200 -and $lex.data.status -eq 'OK') 'lexical_ollama_off'
    $metrics.host_samples=$samples
    $metrics.vram_peak_mib=($samples.vram_used_mib|Measure-Object -Maximum).Maximum
    $metrics.ram_free_min_gib=($samples.ram_free_gib|Measure-Object -Minimum).Minimum
  }
  $phaseName='revocation'
  $g.revoked=$true
  $tmp=$grant+'.tmp'
  [IO.File]::WriteAllText($tmp,(@{grants=@($g)}|ConvertTo-Json -Depth 5 -Compress),$utf)
  [IO.File]::Replace($tmp,$grant,($grant+' .bak'.Trim())); Remove-Item ($grant+' .bak'.Trim())
  Expect ((Http '/api/v1/contexto' $json $token).code -eq 403) 'revogacao_real'
  try{Invoke-RestMethod -Uri $readyUri -Headers @{Authorization='Bearer '+$token} -TimeoutSec 10|Out-Null;throw 'readiness autorizou revogado'}catch{if(!$_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 403){throw}}
  $checks.readiness_revogado='PASS'
  $metrics.jar_sha256=(Get-FileHash -LiteralPath $jar).Hash.ToLowerInvariant()
  $metrics.postgresql=(docker exec $name psql -U postgres -d ke_m11_pilot -Atc 'SHOW server_version;')
  $metrics.pgvector=(docker exec $name psql -U postgres -d ke_m11_pilot -Atc "SELECT extversion FROM pg_extension WHERE extname='vector';")
  Write-Output (([ordered]@{status='PASS';testedRevision=$sha;sourceRevision=$SnapshotSha;generation=$gen;checks=$checks;metrics=$metrics;limitation='smoke local real; nao e benchmark holdout nem integracao Gateway/consumidor externo'}|ConvertTo-Json -Depth 6 -Compress))
}catch{
  Write-Output (([ordered]@{status='FAIL';testedRevision=$sha;phase=$phaseName;checks=$checks;host_samples=$samples;line=$_.InvocationInfo.ScriptLineNumber;errorType=$_.Exception.GetType().Name}|ConvertTo-Json -Depth 6 -Compress))
  throw 'Falha no piloto isolado. Consulte a fase e os checks registrados.'
}finally{
  Stop-Gateway
  foreach($p in @($proc,$api,$ollama)){if($p -and !$p.HasExited){Stop-Process -Id $p.Id -Force;$p.WaitForExit()}}
  if($started){docker stop $name|Out-Null}
  Remove-Item Env:POSTGRES_PASSWORD,Env:SPRING_DATASOURCE_URL,Env:SPRING_DATASOURCE_USERNAME,Env:SPRING_DATASOURCE_PASSWORD -ErrorAction SilentlyContinue
  # Ephemeral credentials/logs are never committed.
  if(Test-Path -LiteralPath $dir){
    $target=(Resolve-Path -LiteralPath $dir).Path
    if((Split-Path $target) -ne (Resolve-Path -LiteralPath $env:TEMP).Path.TrimEnd([IO.Path]::DirectorySeparatorChar) -or (Split-Path $target -Leaf) -notmatch '^ke-m11-pilot-[a-f0-9]{32}$'){throw 'diretorio temporario inesperado'}
    foreach($file in @('manifest.json','grants.json','grants.json.tmp','grants.json.bak')){
      Remove-Item -LiteralPath (Join-Path $target $file) -Force -ErrorAction SilentlyContinue
    }
    foreach($prefix in @('api','restore-api','ingest','ingest-repeat','ollama','gw-on','gw-off')){
      foreach($suffix in @('.out','.err')){
        Remove-Item -LiteralPath (Join-Path $target ($prefix+$suffix)) -Force -ErrorAction SilentlyContinue
      }
    }
    foreach($relative in @('models/blobs','models/manifests/registry.ollama.ai/library/qwen3-embedding')){
      $folder=Join-Path $target $relative
      if(Test-Path -LiteralPath $folder){
        foreach($item in Get-ChildItem -LiteralPath $folder -File){
          if($item.Name -match '^(sha256-[0-9a-f]{64}|0\.6b)$'){Remove-Item -LiteralPath $item.FullName}
        }
      }
    }
    foreach($relative in @('models/blobs','models/manifests/registry.ollama.ai/library/qwen3-embedding','models/manifests/registry.ollama.ai/library','models/manifests/registry.ollama.ai','models/manifests','models')){
      $folder=Join-Path $target $relative
      if(Test-Path -LiteralPath $folder){[IO.Directory]::Delete($folder)}
    }
    [IO.Directory]::Delete($target)
  }
}
