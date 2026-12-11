# Roadmap

- KE-M0: fundação, snapshots fixados, protocolo de benchmark, ameaças e recursos.
- KE-M1: baseline lexical e protótipo Spring AI/Ollama.
- KE-M2: indexação incremental versionada, RRF híbrido, procedência e invalidação.
- KE-M3: API de contexto limitada, autorização e testes negativos.
- KE-M4: integração opt-in com Repo Research e fallback, sem nova superfície MCP pública.
- KE-M5: qualificação e decisão GO/NO-GO automatizável.
- KE-M6: ingestão opcional de código, issues e PRs após qualificação.
- [KE-M7](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/8): avaliação experimental de Spring AI e Spring AI Agent, qualidade da recuperação, inferência local, economia, segurança e interoperabilidade; [inventário e protocolo](avaliacoes/KE-M7-spring-ai.md), épico #26. Não implica adoção.
- [KE-M8](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/9): integridade da qualificação e evolução contínua de versões (#80, #81, #87); pré-condição para adoção de capacidades KE-M7, pode ocorrer em paralelo com pesquisa.
- [KE-M9](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/10): ingestão reiniciável e eventos transacionais (#82, #83, #86), após segurança e integridade de snapshots.
- [KE-M10](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/11): arquitetura modular e análise semântica tipada (#84, #85, #88, #89, #90), experimentos independentes e integrados ao AST/GraphRAG.

[Quinta rodada de evolução contínua](avaliacoes/KE-evolucao-continuada-2026-12-10.md). [Sexta rodada: inteligência temporal e produtividade](avaliacoes/KE-inteligencia-temporal-produtividade.md). [Sétima rodada: recuperação especializada de código](avaliacoes/KE-recuperacao-especializada-codigo.md). [Oitava rodada: otimização econômica e ranking aprendido](avaliacoes/KE-otimizacao-economica-ranking.md). As milestones KE-M7–KE-M10 foram criadas nativamente no GitHub em 10/12/2026, via GitHub CLI da conta proprietária, com autorização explícita. Os documentos das rodadas anteriores registram o estado histórico em que ainda não existiam. A organização do backlog não implica adoção de tecnologias nem qualificação produtiva.

Todos os milestones começam não qualificados. Evidências devem estar ligadas à revisão exata. Não há gate humano obrigatório.


## Programa de entrega e maturidade 9,5/10

- [KE-M11](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/12): fundação operacional e primeiro consumidor (#91–#96), P0.
- [KE-M12](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/13): Engineering Context Compiler (#97–#102), P0; funcionalidade primordial.
- [KE-M13](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/14): Continuous Knowledge Sync (#103–#107).
- [KE-M14](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/15): Engineering Knowledge Graph e inteligência estrutural (#108–#112).
- [KE-M15](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/16): Impact Analysis e inteligência de testes (#113–#116).
- [KE-M16](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/17): Engineering Experience Memory (#117–#121).
- [KE-M17](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/18): eficiência, adoção e qualificação estratégica (#122–#126), épico [#127](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/127).

[Plano de produto, dependências, métricas e gate de maturidade](estrategia/KE-maturidade-9-5.md). São 36 entregas técnicas e um épico, todos em milestones nativas, além das 63 avaliações de KE-M7–KE-M10. Começar KE-M11/12 sem esperar toda pesquisa: evidências pertinentes e alternativas simples qualificadas bastam. KE-M13 e KE-M16 podem iniciar em paralelo após suas dependências. A nota 9,5 é alvo qualitativo condicionado a evidência real, não promessa ou autorização de produção.

## Ordem executável e changes OpenSpec

Consultar [roadmap de implementação](estrategia/ROADMAP-IMPLEMENTACAO.md) e [manifesto de dependências](estrategia/implementation-order.json). O plano original tinha 21 changes (8 de pesquisa e 13 de entrega) e 99 issues técnicas; a extensão M18 acrescenta uma change e cinco issues. O manifesto mantém também as changes arquivadas para rastreabilidade. Começar contrato de produto, protocolo e correção da recuperação/autorização; avançar Context Compiler antes de otimizações. Todas as decisões e revisões são executáveis por IA autorizada, sem gate humano obrigatório. As pesquisas opcionais não bloqueiam globalmente o produto.

## Extensão opcional — KE-M18

- [KE-M18 — Agent-Assisted Knowledge Intelligence](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/19): #130–#134; contrato e adaptadores Codex/Claude no runtime existente, escalonamento econômico, investigação e validação de evidências. [Proposta detalhada](estrategia/KE-M18-agent-assisted-knowledge.md). Não bloqueia KE-M11–KE-M17. Fechamento após Context Compiler e artefatos pertinentes qualificados; sem SDK de agente acoplado ao núcleo Java.


## Rastreabilidade Spring AI V2
[Especificacao V2](especificacoes/KE-especificacao-Spring-AI-v2.md), [matriz de rastreabilidade](especificacoes/RASTREABILIDADE-KE-V2.md) e [manifesto de requisitos](especificacoes/ke-v2-map.json). Os 50 IDs V2 refinam as 104 issues tecnicas existentes; nenhum backlog concorrente. A KE-M11 continua prioridade. O AO e candidato ao runtime de agentes da KE-M18, sem dependencia para o MVP.
