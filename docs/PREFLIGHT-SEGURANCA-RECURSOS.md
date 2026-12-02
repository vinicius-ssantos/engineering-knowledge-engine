# Preflight de segurança e recursos — KE-M0

Data: 02/12/2026. Base integrada: d9232a57f02c38090bd40b212922e3cb074045b1.

## Procedência e classificação

Inventário offline de 75 documentos nos quatro snapshots fixados, com SHA-256 do blob, caminho, linhas, bytes e estado declarado. Scan Gitleaks aprovado antes da classificação. 36 ADRs declaradas aceitas, 12 propostas/experimentais, uma substituída, 18 especificações de snapshot e oito contratos não qualificados. A ADR 0011 do Gateway está substituída; o resultado histórico não deve ser tratado como política atual. Nenhum documento recebe autoridade normativa automaticamente. Classificação heurística do cabeçalho: não verifica vigência, cadeia de supersessão completa nem identidade do autor.

## Testes negativos

17 testes Python aprovados (8 novos): classificação ambígua/desconhecida, ausência de autoridade de conteúdo, manifesto inválido, SHA divergente, symlink/arquivo fora do escopo, scan recusado, modelo concorrente e contexto divergente. Testes sintéticos de preflight, não testes de isolamento de uma API multi-tenant. Não há autorização operacional, política de revogação ou serviço persistente implementados.

## Pressão de memória real

Antes do experimento instrumentado: 5,83 GiB livres de RAM, 1.362 MiB de GPU ocupados. A execução terminou com código 1 em 26,32 s: o guard detectou RAM livre abaixo de 4 GiB durante as consultas e abortou. Após a interrupção: 4,02 GiB livres, GPU ocupada 3.531 MiB, modelo com 2.127.382.445 bytes de VRAM reportada. O modelo usa expiração de 30 s. Não foi forçado descarregamento, nem reduzido o limite. Nenhum serviço foi encerrado. Primeira versão da sonda não persistiu amostras em caso de falha; não é possível determinar pico ou atribuir toda variação de RAM ao RAG. A sonda revisada preserva amostras mesmo em falha, e exige 8 GiB livres para iniciar nova medição integral. Sem repetição nesta rodada por pressão de RAM. Impacto no CI não medido; orçamento incremental de 4 GiB não qualificado.

## Revisão por IA e decisão

CLI Codex, Claude e Ollama estão disponíveis. Não enviar corpus a modelos externos sem autorização de egress; não carregar modelo generativo adicional sob pressão. Revisão semântica independente ainda não executada. Nenhum gate humano adicionado. KE-M0 permanece NÃO QUALIFICADO: revisão independente, medição controlada de RAM/CI e decisão automatizável ainda pendentes. Baseline remoto já documentado como bloqueado. Preservar thresholds e limites; não substituir ausência de evidência por PASS.