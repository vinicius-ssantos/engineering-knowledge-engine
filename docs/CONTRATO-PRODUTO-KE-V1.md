# Contrato de produto KE v1 — KE-M11 / #91

Estado: contrato normativo de engenharia, qualificação de implementação pendente. Base analisada: 122b0b6e89acbcf1d06d571b7bd242089e4c7a4b. Requisitos: OpenSpec define-product-contract; decisão ADR 0004. A abertura desta especificação não comprova operação, integração ou produtividade.

## 1. Resultado e fronteiras

O KE prepara conhecimento técnico verificável para agentes, não executa tarefas nem concede autoridade. Git fornece revisão e bytes de origem; Gateway fornece identidade e autorização; AES fornece orçamento e política operacional; Runtime/Workspace executam; Git Authority decide qualificação de integração. O KE somente lê fontes autorizadas e retorna evidências limitadas. Em M11, recuperação por consulta e primeiro consumidor; prepare_task_context é M12, não é endpoint existente.

## 2. Identidade, revisão, geração e autorização

- Repositório canônico owner/repo, normalizado para minúsculas e validado (segmentos ASCII de nome GitHub, sem '..', espaços, barras invertidas ou URI). Revisão Git SHA-1 hexadecimal de 40 caracteres, exata e obrigatória; não aceitar branch/tag como revisão sem resolução confiável anterior. Caminho Git relativo, sem '..', '.', '\\', NUL, prefixo absoluto ou escapes; rejeitar symlink, gitlink, binários, segredos detectados e fontes não qualificadas.
- Identidade da fonte: repo, commitSha, geração imutável, caminho, linhas inicial/final (1-based, inclusive), SHA-256 dos bytes UTF-8 exatos do trecho, digest do modelo, versão da transformação. Geração é manifesto fechado de entradas e identidade, publicado somente se completo; se faltar origem, bloquear. No M11 pode haver uma geração fixada por escopo; M13 amplia para sync contínuo. Não misturar revisões, gerações ou modelos.
- Identidade e autorização vêm de contexto autenticado e política do servidor/autoridade externa, nunca de campos JSON ou instruções recuperadas. Verificar repo+SHA+geração+expiração/revogação antes de consultar e antes de devolver; em falha negar conteúdo, inclusive cache e fallback. Nenhum campo normativo fornecido pelo cliente concede autoridade.
- Piloto isolado admite credencial de serviço curta e mapeada no servidor a um sujeito/repo/SHA/geração autorizado, com expiração e revogação; não é substituto do OAuth Gateway nem prova de integração externa. Em operação integrada, contrato de transporte e atestação da identidade do Gateway/consumidor devem ser verificados antes de ativar. Sem credencial/política válida, deny-by-default. Não persistir credenciais, logs ou tokens no Git.

## 3. Contrato HTTP interno (candidato normativo v1)

POST /api/v1/contexto, somente perfil opt-in, bind loopback no piloto. Cabeçalho Authorization (credencial do transporte autorizado); corpo JSON: repositorio, commitSha, geracao, consulta, modo (lexical|vetorial|hibrida), limite opcional 1–10, kRrf opcional 1–1000. Não aceitar identidade, escopo ou reposNormativos como autoridade no corpo; endpoint legado não entrega dados sem a mesma fronteira. Consulta UTF-8 não vazia, máximo 4096 bytes; validar antes de inferência. Resposta: versao=1, correlacao, status, repositorio, commitSha, geracao, modo, modeloDigest, consultaHash, chunks ordenados (identidade fonte, conteudo, score finito, confiabilidade=nao_confiavel), totalResultados, truncado. Cada resposta contém apenas o escopo autorizado. Conteúdo redigido não pode ser apresentado como evidência original; rejeitar trecho com segredo detectado. Sem classificação normativa por modelo. Envelope UTF-8 serializado máximo 50.000 bytes, inclusive metadados e escapes; não truncar trecho no meio silenciosamente. Sem exibir consulta, credenciais ou detalhes de exceção.

| Estado | HTTP | Regra |
|---|---:|---|
| OK | 200 | Escopo e geração válidos; resultados verificáveis |
| INSUFFICIENT_EVIDENCE | 200 | Nenhuma evidência suficiente; não inventar |
| INVALID_REQUEST | 400 | Campos/limites inválidos |
| DENIED | 403 | Identidade/escopo/revogação indeterminados, sem conteúdo |
| STALE | 409 | Geração autorizada indisponível ou não íntegra, sem conteúdo |
| UNAVAILABLE | 503 | Banco/modelo/serviço indisponível, sem conteúdo |

Modo lexical não chama modelo; híbrido RRF por identidade de trecho e desempate determinístico, não por caminho; vetorial ordena por similaridade com digest fixo. Não fazer fallback silencioso entre modos. Consumidor pode recorrer à busca primária independente, já autorizada, e sinalizar degradação; DENIED nunca permite recuperar o mesmo conteúdo por uma rota alternativa.

## 4. Política pré-registrada M11

Fonte normativa de limiares para esta fase: benchmark/politica-ke-m11.json. M5 histórico: recall 0,85 e p95 2000 ms; runner Java legado: 0,80 e 500 ms. Para M11 adotamos 0,85 e 500 ms (mais estritos de cada política, sem alterar histórico), medidos separadamente por estratégia no Java. Não usar p95 único para estratégias distintas. Meta M17 de recall 0,90 é posterior. M6 GO histórico condicionado a artefatos Python/opt-in; não comprova estado atual. #80 deve implementar gate que lê política versionada e evidência SHA em vez de aceitar JSON legado. Ajustar limiares somente antes de holdout novo, por ADR com justificativa. Teste unitário/mock não é produtividade real.

Preflight de inferência: cinco amostras RAM livre ≥8 GiB, disco ≥15 GiB, modelo local digest esperado, recursos sem disputa; limite de execução 180 s por ensaio, interromper somente subprocesso próprio se RAM <4 GiB ou amostra falhar, conforme protocolo existente. Sem download/modelo pago/egress não autorizado. O modelo de dados e política são agnósticos de framework.

## 5. Evidência e aceite

Manifesto: schemaVersion, revisionSha, policySha256, sourceManifestSha256, corpusSha256, querySetSha256, modeloDigest, transformVersion, estratégia, versão JDK/DB/runtime, ambiente, comandos, datas, métricas finitas, amostras e estados PASS/FAIL/BLOCKED/NOT_TESTED, referências com hash, decisão por requisito. Medir p95 quente de consulta ponta a ponta, sem misturar cold/warm, p50/p95 por estratégia, recall por trecho e MRR; reportar n e incerteza. Qualidade/segurança e autorização são gates não compensáveis. Critérios, resultados e comparações separados; nunca transformar estado desconhecido em GO. #87 pré-registra ensaio downstream; #96 exige consumidor real, #125 amplia. Dados de issues/PRs ou pessoais não qualificáveis são excluídos, sem criar gate humano para liberação.

| Capacidade | Requisito OpenSpec | Verificação prevista | Issue |
|---|---|---|---|
| Contrato e fronteiras | KE-C01 | revisão automatizada do contrato, política e matriz | #91 |
| Identidade e revisão | KE-C02 | SQL real: dois SHAs, mesmo caminho, chunk relevante não inicial, hash/digest | #92 #93 |
| Autorização e isolamento | KE-C03 | HTTP/serviço: identidade forjada, escopo/revogação, conteúdo/cache, egress | #93 |
| Estados e limites HTTP | KE-C04 | contrato HTTP: inválido, deny, stale, falha, limite serializado | #92 #93 #95 |
| Qualificação baseada em evidências | KE-C05 | teste política/manifesto, fixture adversarial, reprodução real | #96 #80 |
| Operação reversível | KE-C06 | smoke local, readiness, restore, fallback opt-in, consumidor real | #94 #95 #96 |

As verificações #92–#96 são planejadas, não executadas pela change #91.

## 6. Rollback

Flag off/desativar perfil de API; consumidor retorna a fonte primária autorizada com status explícito, sem reativar endpoint inseguro. Preservar snapshots e manifesto, usar DB isolado e migrações reversíveis, restaurar geração anterior somente se ainda autorizada e íntegra. Reverter commit via PR qualificada, nunca alterar histórico ou liberar fonte revogada. Em caso de falha técnica, bloquear escopo atingido e avançar trabalho independente. Revisão, decisões, alterações de ADR/OpenSpec, testes e merge por IA autorizada; nenhuma aprovação humana obrigatória.
