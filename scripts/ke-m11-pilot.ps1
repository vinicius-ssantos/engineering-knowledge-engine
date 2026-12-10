param([string]$SnapshotSha='31a2eecf88cee7c10a127081864a44fe1a1e43ee')
$ErrorActionPreference='Stop'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Set-Location $root
$utf=[Text.UTF8Encoding]::new($false)
$repo='vinicius-ssantos/engineering-knowledge-engine'
if($SnapshotSha -notmatch '^[0-9a-f]{40}$'){throw 'snapshot invalido'}
$sha=(git rev-parse HEAD).Trim()
$jar=Join-Path $root 'target/engineering-knowledge-engine-0.0.1-SNAPSHOT.jar'
if(!(Test-Path $jar)){throw 'Execute mvnw verify primeiro'}
$java='C:\Program Files\Java\jdk-21\bin\java.exe'
if(!(Test-Path $java)){throw 'JDK21 ausente'}
$name='ke-m11-pilot-20261210'
if(docker ps -a --filter ('name=^/'+$name+'$') --format '{{.Names}}'){throw 'fixture existente; nao reutilizar'}
$dir=Join-Path $env:TEMP ('ke-m11-pilot-'+[guid]::NewGuid().ToString('N'))
[void][IO.Directory]::CreateDirectory($dir)
$proc=$null;$api=$null;$started=$false
$checks=[ordered]@{}
$metrics=[ordered]@{}
function Hash-Text([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{return -join ($h.ComputeHash([Text.Encoding]::UTF8.GetBytes($s))|ForEach-Object{$_.ToString('x2')})}finally{$h.Dispose()}}
function Ram {return (Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory/1MB}
function ResourceCheck([int]$minimum){if((Ram) -lt $minimum){throw 'RAM abaixo do limite de seguranca'}}
function JavaProcess([string]$phase,[string[]]$arguments){
  $out=Join-Path $dir ($phase+'.out')
  $err=Join-Path $dir ($phase+'.err')
  $a=@('-Xmx512m','-jar',$jar)+$arguments
  $child=Start-Process -FilePath $java -ArgumentList $a -PassThru -RedirectStandardOutput $out -RedirectStandardError $err; $null=$child.Handle; return $child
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
    $r=Invoke-WebRequest -UseBasicParsing -Uri ('http://127.0.0.1:18083'+$path) -Method Post -ContentType 'application/json' -Headers $headers -Body ([Text.Encoding]::UTF8.GetBytes($json)) -TimeoutSec 30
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
    $ram+=Ram
    if($ram[-1] -lt 8){throw 'preflight RAM'}
    if((Get-PSDrive C).Free/1GB -lt 15){throw 'preflight disco'}
    Start-Sleep -Milliseconds 250
  }
  $models=(Invoke-RestMethod -Uri 'http://127.0.0.1:11434/api/tags' -TimeoutSec 3).models
  Expect (@($models|Where-Object{$_.name -eq 'qwen3-embedding:0.6b' -and $_.digest -eq 'ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d'}).Count -eq 1) 'modelo_local_digest'
  $metrics.ram_preflight_min_gib=[math]::Round(($ram|Measure-Object -Minimum).Minimum,2)
  $env:POSTGRES_PASSWORD=[guid]::NewGuid().ToString('N')
  $writer=[guid]::NewGuid().ToString('N');$reader=[guid]::NewGuid().ToString('N')
  docker run --rm -d --pull never --name $name --memory 512m --cpus 1 -p '127.0.0.1:55439:5432' -e POSTGRES_PASSWORD -e POSTGRES_DB=ke_m11_pilot pgvector/pgvector:pg17 | Out-Null
  if($LASTEXITCODE -ne 0){throw 'container fixture falhou'}
  $started=$true
  $ready=$false
  for($i=0;$i -lt 30;$i++){docker exec $name pg_isready -h 127.0.0.1 -U postgres -d ke_m11_pilot | Out-Null;if($LASTEXITCODE -eq 0){$ready=$true;break};Start-Sleep -Milliseconds 500}
  if(!$ready){throw 'DB indisponivel'}
  $schema=[IO.File]::ReadAllText((Join-Path $root 'src/main/resources/db/schema-v1.sql'))
  Sql $schema|Out-Null
  $sql="CREATE ROLE ke_writer LOGIN PASSWORD '$writer'; CREATE ROLE ke_reader LOGIN PASSWORD '$reader'; REVOKE ALL ON ke_snapshot_v1,ke_chunk_v1 FROM PUBLIC; GRANT USAGE ON SCHEMA public TO ke_writer,ke_reader; GRANT SELECT,INSERT ON ke_snapshot_v1,ke_chunk_v1 TO ke_writer; GRANT USAGE,SELECT ON SEQUENCE ke_chunk_v1_id_seq TO ke_writer; GRANT SELECT ON ke_snapshot_v1,ke_chunk_v1 TO ke_reader;"
  Sql $sql|Out-Null
  $manifest=Join-Path $dir 'manifest.json'
  $paths=@('docs/adr/0001-boundary.md','docs/adr/0003-autonomia-sem-gate-humano.md','docs/adr/0004-produto-e-qualificacao-m11.md','docs/THREAT-MODEL.md')
  [IO.File]::WriteAllText($manifest,(@{repository=$repo;commitSha=$SnapshotSha;paths=$paths}|ConvertTo-Json -Compress),$utf)
  $env:SPRING_DATASOURCE_URL='jdbc:postgresql://127.0.0.1:55439/ke_m11_pilot'
  $env:SPRING_DATASOURCE_USERNAME='ke_writer';$env:SPRING_DATASOURCE_PASSWORD=$writer
  $ingestArgs=@('--spring.profiles.active=recuperacao-pgvector,ingestao-corpus',('--ke.v1.repo-root='+$root),('--ke.v1.manifest-file='+$manifest),('--ke.v1.allowed-repository='+$repo),('--ke.v1.allowed-commit='+$SnapshotSha))
  $proc=JavaProcess 'ingest' $ingestArgs
  Wait-Owned $proc 180
  $row=docker exec $name psql -U postgres -d ke_m11_pilot -At -F '|' -c 'SELECT geracao,total_chunks,repositorio,commit_sha FROM ke_snapshot_v1;'
  if($LASTEXITCODE -ne 0 -or @($row).Count -ne 1){throw 'geracao nao publicada'}
  $parts=$row.Split('|');$gen=$parts[0];$chunks=[int]$parts[1]
  Expect ($gen -match '^[0-9a-f]{64}$' -and $chunks -gt 0 -and $parts[2] -eq $repo -and $parts[3] -eq $SnapshotSha) 'ingestao_real_git_ollama_pgvector'
  $metrics.chunks=$chunks
  $proc=JavaProcess 'ingest-repeat' $ingestArgs
  Wait-Owned $proc 180
  $count=docker exec $name psql -U postgres -d ke_m11_pilot -Atc 'SELECT count(*) FROM ke_chunk_v1;'
  Expect ([int]$count -eq $chunks) 'reingestao_idempotente'
  # Actual DB permissions, not application simulation. Check privileges without performing a mutation.
  $priv=docker exec $name psql -U postgres -d ke_m11_pilot -Atc "SELECT has_table_privilege('ke_reader','ke_chunk_v1','SELECT') AND NOT has_table_privilege('ke_reader','ke_chunk_v1','INSERT,UPDATE,DELETE') AND NOT has_table_privilege('ke_writer','ke_chunk_v1','UPDATE,DELETE');"
  Expect ($priv -eq 't') 'segregacao_roles'
  $env:SPRING_DATASOURCE_USERNAME='ke_reader';$env:SPRING_DATASOURCE_PASSWORD=$reader
  $token=[guid]::NewGuid().ToString('N')+[guid]::NewGuid().ToString('N')
  $grant=Join-Path $dir 'grants.json'
  $g=[ordered]@{tokenSha256=(Hash-Text $token);identity='ke-local-pilot';repository=$repo;commitSha=$SnapshotSha;generation=$gen;expiresAt=[DateTime]::UtcNow.AddMinutes(15).ToString('o');revoked=$false}
  [IO.File]::WriteAllText($grant,(@{grants=@($g)}|ConvertTo-Json -Depth 5 -Compress),$utf)
  $api=JavaProcess 'api' @('--spring.profiles.active=recuperacao-pgvector,contexto-api','--server.port=18083',('--ke.v1.grants-file='+$grant))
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
  }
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
  # Dump and restore only the disposable database, never the shared instance.
  docker exec $name pg_dump -U postgres -Fc -f /tmp/ke-m11.dump ke_m11_pilot
  if($LASTEXITCODE -ne 0){throw 'backup falhou'}
  docker exec $name createdb -U postgres ke_m11_restore
  if($LASTEXITCODE -ne 0){throw 'database restore falhou'}
  docker exec $name pg_restore -U postgres -d ke_m11_restore --exit-on-error /tmp/ke-m11.dump
  if($LASTEXITCODE -ne 0){throw 'restore falhou'}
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
  $g.revoked=$true
  $tmp=$grant+'.tmp'
  [IO.File]::WriteAllText($tmp,(@{grants=@($g)}|ConvertTo-Json -Depth 5 -Compress),$utf)
  [IO.File]::Replace($tmp,$grant,($grant+' .bak'.Trim())); Remove-Item ($grant+' .bak'.Trim())
  Expect ((Http '/api/v1/contexto' $json $token).code -eq 403) 'revogacao_real'
  try{Invoke-RestMethod -Uri $readyUri -Headers @{Authorization='Bearer '+$token} -TimeoutSec 10|Out-Null;throw 'readiness autorizou revogado'}catch{if(!$_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 403){throw}}
  $checks.readiness_revogado='PASS'
  $metrics.postgresql=(docker exec $name psql -U postgres -d ke_m11_pilot -Atc 'SHOW server_version;')
  $metrics.pgvector=(docker exec $name psql -U postgres -d ke_m11_pilot -Atc "SELECT extversion FROM pg_extension WHERE extname='vector';")
  Write-Output (([ordered]@{status='PASS';testedRevision=$sha;sourceRevision=$SnapshotSha;generation=$gen;checks=$checks;metrics=$metrics;limitation='smoke local real; nao e benchmark holdout nem integracao Gateway/consumidor externo'}|ConvertTo-Json -Depth 6 -Compress))
}catch{
  Write-Output ('PILOT_FAILED '+$_.Exception.Message)
  # Only error class/status lines; no secrets or raw corpus.
  foreach($file in @('ingest.err','ingest.out','ingest-repeat.err','api.err','api.out','restore-api.err','restore-api.out')){
    $p=Join-Path $dir $file
    if(Test-Path $p){Get-Content $p|Select-String 'ERROR|Exception|Caused by:'|Select-Object -Last 6|ForEach-Object{ $l=$_.Line;foreach($s in @($env:POSTGRES_PASSWORD,$writer,$reader,$token)){if($s){$l=$l.Replace($s,'[REDACTED]')}};Write-Output $l }}
  }
  throw
}finally{
  foreach($p in @($proc,$api)){if($p -and !$p.HasExited){Stop-Process -Id $p.Id -Force -ErrorAction SilentlyContinue}}
  if($started){docker stop $name|Out-Null}
  Remove-Item Env:POSTGRES_PASSWORD,Env:SPRING_DATASOURCE_URL,Env:SPRING_DATASOURCE_USERNAME,Env:SPRING_DATASOURCE_PASSWORD -ErrorAction SilentlyContinue
  # Ephemeral credentials/logs are never committed.
  if(Test-Path $dir){Remove-Item $dir -Recurse -Force}
}
