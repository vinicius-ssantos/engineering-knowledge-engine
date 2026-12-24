# Fase 3: o mesmo agente responde perguntas pré-registradas, com e sem a tool do KE.
# Carregado por ke-m11-gateway.ps1; usa $dir, $gwToken, $fase3, $SnapshotSha, $root.
$phaseName='agente'
if(!(Get-Command claude -ErrorAction SilentlyContinue)){throw 'Claude Code ausente'}
$saida=Join-Path $env:TEMP 'ke-fase3-resultados.jsonl'
if(Test-Path -LiteralPath $saida){Remove-Item -LiteralPath $saida}
$copia=Join-Path $env:TEMP ('ke-agente-'+[guid]::NewGuid().ToString('N'))
git clone -q --no-local $root $copia
if($LASTEXITCODE -ne 0){throw 'copia do repositorio falhou'}
git -C $copia checkout -q $SnapshotSha
# O agente não pode ver o gabarito nem o histórico.
Remove-Item -LiteralPath (Join-Path $copia 'benchmark'),(Join-Path $copia '.git') -Recurse -Force
$mcp=Join-Path $dir 'mcp.json'
[IO.File]::WriteAllText($mcp,(@{mcpServers=@{gw=@{type='http';url='http://127.0.0.1:18090/mcp';headers=@{Authorization='Bearer '+$gwToken}}}}|ConvertTo-Json -Depth 6 -Compress),$utf)
$OutputEncoding=$utf;[Console]::OutputEncoding=$utf
$base='Responda em português, de forma curta, com base no código do repositório no diretório atual. Cite os nomes exatos de classes, métodos e constantes. Pergunta: '
$dica="`n`nHá uma ferramenta de contexto. Antes de procurar nos arquivos, chame mcp__gw__gateway_invoke_discovered_tool com upstream='ke', tool_name='get_task_context' e arguments contendo tipo (BUG, FEATURE, REVIEW, IMPACTO ou TESTE) e objetivo (a pergunta)."
function Invoke-Agente($pergunta,[bool]$comTool){
  $prompt=$base+$pergunta.pergunta
  $permitidas='Read,Grep,Glob'
  $extra=@('--strict-mcp-config')
  if($comTool){$prompt+=$dica;$permitidas+=',mcp__gw__gateway_invoke_discovered_tool';$extra+=@('--mcp-config',$mcp)}
  Push-Location $copia
  try{$linhas=$prompt | & claude -p --model $fase3.modelo --output-format stream-json --verbose --setting-sources project --tools 'Read,Grep,Glob' --allowedTools $permitidas @extra}
  finally{Pop-Location}
  $eventos=@($linhas|ForEach-Object{try{$_|ConvertFrom-Json}catch{}})
  $fim=@($eventos|Where-Object{$_.type -eq 'result'})[-1]
  if(!$fim -or $fim.is_error){throw ('agente falhou em '+$pergunta.ref+': '+$fim.subtype+' '+$fim.result)}
  $usos=@($eventos|Where-Object{$_.type -eq 'assistant'}|ForEach-Object{$_.message.content}|Where-Object{$_.type -eq 'tool_use'})
  $u=$fim.usage
  $acertos=@($pergunta.exigido|Where-Object{$fim.result -match $_}).Count
  $contaminado=[bool](@($usos|ForEach-Object{$_.input|ConvertTo-Json -Compress -Depth 5}|Where-Object{$_ -match 'benchmark|tarefas-fase3|ke-f3'}).Count)
  [ordered]@{ref=$pergunta.ref;contaminado=$contaminado;comTool=$comTool;acertos=$acertos;exigidos=@($pergunta.exigido).Count
    chamadas=$usos.Count;chamadas_ke=@($usos|Where-Object{$_.name -like 'mcp__*'}).Count
    tokens_entrada=[long]$u.input_tokens+[long]$u.cache_read_input_tokens+[long]$u.cache_creation_input_tokens
    tokens_saida=[long]$u.output_tokens;turnos=$fim.num_turns;ms=$fim.duration_ms;custo_usd=$fim.total_cost_usd
    negadas=@($fim.permission_denials).Count;modelos=@($fim.modelUsage.PSObject.Properties.Name);resposta=$fim.result}
}
try{
  $n=0
  foreach($rep in 1..$fase3.repeticoes){
    foreach($q in $fase3.perguntas){
      # Alterna a ordem das condições para não favorecer nenhuma pelo cache.
      $ordem=@($false,$true);if($n % 2){$ordem=@($true,$false)};$n++
      foreach($c in $ordem){
        $r=Invoke-Agente $q $c;$r.rep=$rep
        [IO.File]::AppendAllText($saida,(($r|ConvertTo-Json -Depth 5 -Compress)+"`n"),$utf)
        Write-Output ('AGENTE '+$q.ref+' rep='+$rep+' tool='+$c+' acerto='+$r.acertos+'/'+$r.exigidos+' chamadas='+$r.chamadas+' ke='+$r.chamadas_ke+' tokens='+$r.tokens_entrada+' ms='+$r.ms)
      }
    }
  }
  $checks.agente_executado='PASS'
}finally{
  Remove-Item -LiteralPath $mcp -Force -ErrorAction SilentlyContinue
  if((Split-Path $copia -Leaf) -match '^ke-agente-[a-f0-9]{32}$'){Remove-Item -LiteralPath $copia -Recurse -Force -ErrorAction SilentlyContinue}
}
