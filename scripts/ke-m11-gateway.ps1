# Fase 2 da integração: instância própria do Gateway, só em loopback, com o KE como único upstream.
# Carregado por ke-m11-pilot.ps1; usa $dir, $token, $grant, $g, $plano, $GatewayDir.
$phaseName='gateway'
$gwPython=Join-Path $GatewayDir '.venv\Scripts\python.exe'
if(!(Test-Path $gwPython)){throw 'Execute uv sync no Gateway primeiro'}
if(Get-NetTCPConnection -LocalPort 18090 -State Listen -ErrorAction SilentlyContinue){throw 'porta do Gateway isolado ocupada'}
$gwToken=[guid]::NewGuid().ToString('N')+[guid]::NewGuid().ToString('N')
$adminToken=[guid]::NewGuid().ToString('N')+[guid]::NewGuid().ToString('N')
Get-ChildItem Env: | Where-Object{$_.Name -match '^(GATEWAY_|REDIS_URL$|APP_ENV$|PORT$)'} | ForEach-Object{Remove-Item ('Env:'+$_.Name)}
function Start-Gateway([string]$fase,[string]$protecao){
  $env:GATEWAY_ENVIRONMENT='local';$env:GATEWAY_HOST='127.0.0.1';$env:GATEWAY_PORT='18090'
  $env:GATEWAY_PUBLIC_BEARER_TOKEN=$gwToken;$env:GATEWAY_OAUTH_DEFAULT_SCOPES='gateway:read ke:read'
  $env:GATEWAY_ADMIN_ENABLED='true';$env:GATEWAY_ADMIN_TOKEN=$adminToken
  $env:GATEWAY_DYNAMIC_UPSTREAMS_ENABLED='true';$env:GATEWAY_ALLOW_PRIVATE_UPSTREAM_URLS='true'
  $env:GATEWAY_CONTENT_TRUST_ENFORCEMENT=$protecao
  $script:gw=Start-Process -WindowStyle Hidden -FilePath $gwPython -ArgumentList '-c','"from central_mcp_gateway.main import main; main()"' -WorkingDirectory $GatewayDir -PassThru -RedirectStandardOutput (Join-Path $dir ($fase+'.out')) -RedirectStandardError (Join-Path $dir ($fase+'.err'))
  for($i=0;$i -lt 60;$i++){
    if($script:gw.HasExited){throw 'Gateway isolado encerrou'}
    if(Get-NetTCPConnection -LocalPort 18090 -State Listen -ErrorAction SilentlyContinue){break}
    Start-Sleep -Milliseconds 500
  }
  $reg=@{id='ke';url='http://127.0.0.1:18083/mcp';headers=@{Authorization='Bearer '+$token}}|ConvertTo-Json -Compress
  $r=Invoke-RestMethod -Method Post -Uri 'http://127.0.0.1:18090/admin/upstreams' -Headers @{Authorization='Bearer '+$adminToken} -ContentType 'application/json' -Body $reg -TimeoutSec 20
  if($r.probe_status -ne 'ok'){throw 'sondagem do KE falhou'}
}
$script:esperasLimite=0
# Respeita o limite padrão do Gateway; a espera não entra no tempo medido.
function Invoke-Ke($argumentos,[string]$credencial){
  for($tentativa=0;$tentativa -lt 8;$tentativa++){
    $r=Invoke-KeUmaVez $argumentos $credencial
    if($r.code -ne 429){return $r}
    $script:esperasLimite++
    Start-Sleep -Seconds ([math]::Min([math]::Max($r.espera,10),65))
  }
  return $r
}
function Invoke-KeUmaVez($argumentos,[string]$credencial){
  $rpc=@{jsonrpc='2.0';id=1;method='tools/call';params=@{name='gateway.invoke_discovered_tool';arguments=@{upstream='ke';tool_name='get_task_context';arguments=$argumentos}}}|ConvertTo-Json -Depth 6 -Compress
  $sw=[Diagnostics.Stopwatch]::StartNew()
  try{
    $r=Invoke-WebRequest -UseBasicParsing -Method Post -Uri 'http://127.0.0.1:18090/mcp' -Headers @{Authorization='Bearer '+$credencial;Accept='application/json, text/event-stream'} -ContentType 'application/json' -Body ([Text.Encoding]::UTF8.GetBytes($rpc)) -TimeoutSec 30
    $texto=[Text.Encoding]::UTF8.GetString($r.RawContentStream.ToArray())
    return [pscustomobject]@{code=[int]$r.StatusCode;texto=$texto;data=($texto|ConvertFrom-Json);ms=[math]::Round($sw.Elapsed.TotalMilliseconds,2);bytes=$r.RawContentStream.Length}
  }catch{
    if($_.Exception.Response){$espera=0;[void][int]::TryParse([string]$_.Exception.Response.Headers['Retry-After'],[ref]$espera);return [pscustomobject]@{code=[int]$_.Exception.Response.StatusCode;texto='';data=$null;ms=0;bytes=0;espera=$espera}}
    throw
  }
}
$exemplo=@{tipo=$plano.tarefas[0].tipo;objetivo=$plano.tarefas[0].objetivo}
# Com a proteção padrão, o Gateway deve recusar a tool não confiável no caminho dinâmico.
Start-Gateway 'gw-on' 'true'
$r=Invoke-Ke $exemplo $gwToken
Expect ($r.data.error.data.code -eq 'DYNAMIC_TOOL_BLOCKED') 'gateway_protecao_bloqueia_nao_confiavel'
Stop-Gateway
# Somente nesta instância descartável: desligar a proteção para exercitar o transporte.
Start-Gateway 'gw-off' 'false'
$metrics.gateway=@(foreach($t in $plano.tarefas){
  $args6=@{tarefaRef=$t.ref;tipo=$t.tipo;objetivo=$t.objetivo}
  $amostras=@();$r=$null
  foreach($n in 1..5){
    $r=Invoke-Ke $args6 $gwToken
    if($r.code -ne 200 -or $r.data.error -or $r.data.result.isError){
      # Só códigos e status; nunca o conteúdo.
      $st='';if($r.data.result.content){$st=($r.data.result.content[0].text|ConvertFrom-Json).status}
      Write-Host ('falha gateway '+$t.ref+' chamada='+$n+' http='+$r.code+' erro='+$r.data.error.data.code+' isError='+$r.data.result.isError+' status='+$st+' ms='+$r.ms)
      throw ('gateway sem resposta '+$t.ref)
    }
    $amostras+=$r.ms
  }
  $pacote=$r.data.result.content[0].text|ConvertFrom-Json
  foreach($c in $pacote.evidencias){if((Hash-Text $c.conteudo) -ne $c.conteudoHash -or $pacote.commitSha -ne $SnapshotSha){throw 'evidencia divergente via gateway'}}
  $caminhos=@($pacote.evidencias|ForEach-Object{$_.caminho}|Select-Object -Unique)
  [ordered]@{ref=$t.ref;status=$pacote.status;acertos=@($t.esperados|Where-Object{$caminhos -contains $_}).Count;trechos=@($pacote.evidencias).Count;bytes=$r.bytes;amostras_ms=$amostras}
})
$checks.gateway_tarefas='PASS'
$metrics.gateway_esperas_limite=$script:esperasLimite
$r=Invoke-Ke $exemplo ([guid]::NewGuid().ToString('N'))
Expect ($r.code -eq 401) 'gateway_nega_credencial'
function Set-Revogado([bool]$valor){$g.revoked=$valor;[IO.File]::WriteAllText($grant,(@{grants=@($g)}|ConvertTo-Json -Depth 5 -Compress),$utf)}
Set-Revogado $true
$r=Invoke-Ke $exemplo $gwToken
Expect (($r.data.error -or $r.data.result.isError) -and $r.texto -notmatch 'conteudoHash') 'gateway_revogacao_sem_conteudo'
Set-Revogado $false
Invoke-RestMethod -Method Delete -Uri 'http://127.0.0.1:18090/admin/upstreams/ke' -Headers @{Authorization='Bearer '+$adminToken} -TimeoutSec 10 | Out-Null
$r=Invoke-Ke $exemplo $gwToken
# A descoberta pode lembrar a tool; o que importa é ela não executar nem devolver conteúdo.
Expect (@('DYNAMIC_TOOL_BLOCKED','DYNAMIC_TOOL_NOT_FOUND') -contains $r.data.error.data.code -and $r.texto -notmatch 'conteudoHash') 'gateway_rollback_remove_tool'
Stop-Gateway
if($AvaliarAgente){
  Start-Gateway 'gw-off' 'false'
  . (Join-Path $PSScriptRoot 'ke-m11-agente.ps1')
  Stop-Gateway
}
