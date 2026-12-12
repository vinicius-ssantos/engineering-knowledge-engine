if(!$BenchmarkRanking -or !$started -or !$ollama -or $ollama.HasExited){throw 'execute pelo piloto isolado'}
# Executado no escopo do piloto, após criar a base descartável e antes de qualquer ingestão.
function Read-PinnedJson([string]$file,[string]$hash) {
  $bytes=[IO.File]::ReadAllBytes((Join-Path $root ('benchmark/'+$file)))
  if([Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes)) -ne $hash){throw 'artefato de benchmark divergente'}
  return ($utf.GetString($bytes) | ConvertFrom-Json -AsHashtable)
}
function Read-BlobLines($doc) {
  $info=[Diagnostics.ProcessStartInfo]::new('git')
  $info.UseShellExecute=$false
  $info.CreateNoWindow=$true
  $info.RedirectStandardOutput=$true
  $info.RedirectStandardError=$true
  foreach($key in @($info.Environment.Keys)){if($key -like 'GIT_*'){$info.Environment.Remove($key)|Out-Null}}
  foreach($arg in @('--no-replace-objects','--no-lazy-fetch','-C',(Join-Path (Split-Path $root) $doc.repository),'cat-file','blob',($doc.commit+':'+$doc.path))){
    $info.ArgumentList.Add($arg)
  }
  $gitProcess=[Diagnostics.Process]::Start($info)
  $buffer=[IO.MemoryStream]::new()
  try{
    $copy=$gitProcess.StandardOutput.BaseStream.CopyToAsync($buffer)
    if(!$gitProcess.WaitForExit(10000)){$gitProcess.Kill($true);throw 'timeout git'}
    [void]$copy.GetAwaiter().GetResult()
    $bytes=$buffer.ToArray()
    if($gitProcess.ExitCode -ne 0 -or $bytes.Length -ne $doc.bytes -or
       [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes)) -ne $doc.sha256){throw 'blob divergente'}
    return [regex]::Split($utf.GetString($bytes),'(?<=\n)')
  }finally{$buffer.Dispose();$gitProcess.Dispose()}
}
function Get-ReferenceRank($query,$result,$scope,$lines) {
  if($result.code -ne 200 -or $result.bytes -gt 50000 -or $result.data.status -notin @('OK','INSUFFICIENT_EVIDENCE') -or
     $result.data.totalResultados -ne $result.data.chunks.Count -or $result.data.chunks.Count -gt 10){throw 'resposta invalida'}
  $docRank=0;$spanRank=0;$rank=0;$last=[double]::PositiveInfinity
  $seen=[Collections.Generic.HashSet[string]]::new()
  foreach($chunk in $result.data.chunks){
    $rank++
    $key=$query.repo+'/'+$chunk.caminho
    $a=$chunk.linhaInicio;$b=$chunk.linhaFim
    if($chunk.repositorio -cne $scope.repository -or $chunk.commitSha -cne $scope.commitSha -or
       $chunk.geracao -cne $scope.generation -or $chunk.modeloDigest -cne $digest -or
       $chunk.transformacao -cne 'git-text-v1' -or $chunk.confiabilidade -cne 'nao_confiavel' -or
       !$lines.ContainsKey($key) -or $a -lt 1 -or $b -lt $a -or $b -gt $lines[$key].Count -or
       !$seen.Add("$key|$a|$b") -or $null -eq $chunk.score -or ![double]::IsFinite($chunk.score) -or $chunk.score -gt $last){
      throw 'escopo, ranking ou identidade divergente'
    }
    $last=$chunk.score
    $exact=$lines[$key][($a-1)..($b-1)] -join ''
    if((Hash-Text $exact) -cne $chunk.conteudoHash -or (Hash-Text $chunk.conteudo) -cne $chunk.conteudoHash){throw 'trecho divergente do Git'}
    if($chunk.caminho -ceq $query.path){
      if(!$docRank){$docRank=$rank}
      if(!$spanRank -and $a -le $query.end -and $b -ge $query.start){$spanRank=$rank}
    }
  }
  return [ordered]@{file=$docRank;overlap=$spanRank;returned=$rank;ms=$result.ms}
}
function Get-StrategySummary($rows,[string]$mode){
  $ranks=@($rows | ForEach-Object {$_[$mode]})
  if(!$ranks.Count){throw 'grupo vazio'}
  $times=@($ranks.ms|Sort-Object)
  $rr=0.0
  foreach($r in $ranks){if($r.overlap){$rr+=1.0/$r.overlap}}
  return [ordered]@{n=$ranks.Count;file_hits=@($ranks|Where-Object file -gt 0).Count
    overlap_hits=@($ranks|Where-Object overlap -gt 0).Count;mrr_overlap=[math]::Round($rr/$ranks.Count,5)
    p50_ms=$times[[math]::Ceiling(0.50*$times.Count)-1];p95_ms=$times[[math]::Ceiling(0.95*$times.Count)-1]}
}

$phaseName='validacao'
$digest='ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d'
$inventory=Read-PinnedJson 'inventario-corpus.json' 'a232bf5dfd6e71d8b778168c2c91bdfffa497488d9fedd0530b3de82da338964'
$holdout=Read-PinnedJson 'manifesto-holdout.json' '9fcbed4635a36624e35f7e0a5efedce11bb4c150196f48a1f9838f6d8e7832c2'
$queries=Read-PinnedJson 'consultas-holdout.json' $holdout.query_sha256
$excluded=@('central-mcp-gateway/docs/adr/0022-registered-oauth-clients.md','mcp-code-runtime/docs/adr/0004-resource-quota-tenant-auth.md')
$denied=@('central-mcp-gateway/docs/adr/0008-secrets-and-configuration-contract.md','mcp-dev-workspace/docs/adr/0011-secrets-environment.md')
$lines=[Collections.Generic.Dictionary[string,object]]::new([StringComparer]::Ordinal)
foreach($doc in $inventory.documents){
  if($doc.commit -cne $holdout.snapshots[$doc.repository]){throw 'snapshot divergente'}
  $key=$doc.repository+'/'+$doc.path
  $content=@(Read-BlobLines $doc)
  $long=@($content | Where-Object {$_.Length -gt 1400}).Count -gt 0
  if($long -ne ($key -cin $excluded)){throw 'exclusao inesperada'}
  if(!$long){$lines.Add($key,$content)}
}
foreach($q in $queries){
  $ref=@($holdout.references|Where-Object id -CEQ $q.id)
  $key=$q.repo+'/'+$q.path
  $span=($lines[$key][($q.start-1)..($q.end-1)] | ForEach-Object {$_.TrimEnd([char]13,[char]10)}) -join "`n"
  if($ref.Count -ne 1 -or $ref[0].commit -cne $holdout.snapshots[$q.repo] -or (Hash-Text $span) -cne $ref[0].span_sha256){throw 'referencia divergente'}
}
foreach($key in $denied){if(!$lines.Remove($key)){throw 'exclusao de politica divergente'}}
Expect ($lines.Count -eq 71 -and $queries.Count -eq 50) 'blobs_e_referencias'
$env:SPRING_DATASOURCE_URL='jdbc:postgresql://127.0.0.1:55439/ke_m11_pilot'
$env:SPRING_DATASOURCE_USERNAME='ke_writer'
$env:SPRING_DATASOURCE_PASSWORD=$writer
$manifest=Join-Path $dir 'manifest.json'
$grant=Join-Path $dir 'grants.json'
$scopes=[ordered]@{}
$tokens=@{}
$grants=@()
foreach($project in $holdout.snapshots.Keys){
  $repo='vinicius-ssantos/'+$project
  $commit=$holdout.snapshots[$project]
  $paths=@($inventory.documents|Where-Object {$_.repository -ceq $project -and $lines.ContainsKey($project+'/'+$_.path)}|ForEach-Object {$_.path})
  [IO.File]::WriteAllText($manifest,(@{repository=$repo;commitSha=$commit;paths=$paths}|ConvertTo-Json -Compress),$utf)
  $projectRoot=Join-Path (Split-Path $root) $project
  $proc=JavaProcess 'ingest' @('--spring.profiles.active=recuperacao-pgvector,ingestao-corpus',('--ke.v1.repo-root='+$projectRoot),('--ke.v1.manifest-file='+$manifest),('--ke.v1.allowed-repository='+$repo),('--ke.v1.allowed-commit='+$commit))
  Wait-Owned $proc 180
  $row=docker exec $name psql -U postgres -d ke_m11_pilot -At -F '|' -c "SELECT geracao,total_chunks FROM ke_snapshot_v1 WHERE repositorio='$repo' AND commit_sha='$commit';"
  if($LASTEXITCODE -ne 0 -or @($row).Count -ne 1 -or $row -notmatch '^([0-9a-f]{64})\|([1-9][0-9]*)$'){throw 'geracao invalida'}
  $generation=$Matches[1]
  $scopes[$project]=[ordered]@{repository=$repo;commitSha=$commit;generation=$generation;documents=$paths.Count;chunks=[int]$Matches[2]}
  $tokens[$project]=[guid]::NewGuid().ToString('N')+[guid]::NewGuid().ToString('N')
  $grants+=@{tokenSha256=(Hash-Text $tokens[$project]);identity='benchmark';repository=$repo;commitSha=$commit;generation=$generation;expiresAt=[DateTime]::UtcNow.AddMinutes(15).ToString('o');revoked=$false}
  Expect ($scopes[$project].chunks -ge $paths.Count) ('ingest_'+$project)
}
[IO.File]::WriteAllText($grant,(@{grants=$grants}|ConvertTo-Json -Depth 5 -Compress),$utf)
$env:SPRING_DATASOURCE_USERNAME='ke_reader'
$env:SPRING_DATASOURCE_PASSWORD=$reader
$api=JavaProcess 'api' @('--spring.profiles.active=recuperacao-pgvector,contexto-api','--server.port=18083',('--ke.v1.grants-file='+$grant))
$live=$null
for($i=0;$i -lt 40;$i++){
  if($api.HasExited){throw 'API encerrou'}
  ResourceCheck 4
  try{$live=Invoke-RestMethod -Uri 'http://127.0.0.1:18083/api/v1/health/live' -TimeoutSec 2;if($live.status -eq 'UP'){break}}catch{}
  Start-Sleep -Milliseconds 500
}
Expect ($live.status -eq 'UP') 'api_pronta'
$modes=@('lexical','vetorial','hibrida')
$phaseName='benchmark'
$results=@()
for($i=-1;$i -lt $queries.Count;$i++){
  $q=$queries[[math]::Max($i,0)]
  $scope=$scopes[$q.repo]
  $body=[ordered]@{repositorio=$scope.repository;commitSha=$scope.commitSha;geracao=$scope.generation;consulta=$q.query;limite=10;kRrf=60}
  $class=if($q.query -cmatch '\b[A-Z]{2,}\b|[_/]|[a-z][A-Z]'){'technical'}else{'natural'}
  $record=[ordered]@{id=$q.id;reference_eligible=(($q.repo+'/'+$q.path) -cnotin $denied);language=$q.language;class=$class}
  foreach($j in 0..2){
    $mode=$modes[($i+3+$j)%3]
    $body.modo=$mode
    $response=Http '/api/v1/contexto' ($body|ConvertTo-Json -Compress) $tokens[$q.repo]
    $record[$mode]=Get-ReferenceRank $q $response $scope $lines
  }
  if($i -ge 0){$results+=$record}
}
$summary=[ordered]@{}
foreach($mode in $modes){
  $summary[$mode]=[ordered]@{all=(Get-StrategySummary $results $mode)}
  foreach($group in @('technical','natural','pt-BR','en')){
    $subset=@($results|Where-Object {$_.class -eq $group -or $_.language -eq $group})
    $summary[$mode][$group]=Get-StrategySummary $subset $mode
  }
}
Expect ($results.Count -eq 50) 'ranking_e_blobs'
[ordered]@{status='EXECUTED';testedRevision=$sha;jar_sha256=(Get-FileHash -LiteralPath $jar).Hash.ToLowerInvariant()
  query_sha256=$holdout.query_sha256;model_digest=$digest;scopes=$scopes;excluded_long_line=$excluded;excluded_policy=$denied;summary=$summary;queries=$results
  tokens='UNKNOWN';samples=$samples.Count;ram_free_min_gib=($samples.ram_free_gib|Measure-Object -Minimum).Minimum
  vram_peak_mib=($samples.vram_used_mib|Measure-Object -Maximum).Maximum} | ConvertTo-Json -Depth 8 -Compress
