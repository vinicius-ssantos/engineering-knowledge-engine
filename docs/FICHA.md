# engineering-knowledge-engine

## O que é
Motor Java (Spring AI) que recupera trechos de um repositório num commit fixo e responde com arquivo e linhas; não escreve respostas. É uma v1 experimental e a decisão de adoção continua ADIAR.
Fontes: `README.md`, `docs/FECHAMENTO-V1.md`.

## Onde roda
É uma aplicação Java com API só em loopback. O repositório traz o `Dockerfile` e o piloto local; a implantação numa VPS é definida por quem opera (na plataforma pessoal, no `personal-platform-infra`, ficha do infra, seção do KE).
Fontes: `Dockerfile`, `docs/OPERACAO-KE-M11.md`.

## Dependências
PostgreSQL com pgvector e Ollama em loopback com o modelo de embeddings `qwen3-embedding:0.6b`, com o digest exigido pelo código.
Fontes: `README.md`, `src/main/resources/application.properties`.

## Implantação e versões
O job `imagem` do CI constrói a imagem, recusa vulnerabilidade crítica com correção e, na `main`, publica no GHCR com o SHA do commit.
Fontes: `.github/workflows/fundacao.yml`, `Dockerfile`.

## Backup
O KE não faz backup próprio. O índice fica no PostgreSQL e pode ser refeito indexando o mesmo commit; o backup do banco é responsabilidade de quem opera.
Fontes: `docs/OPERACAO-KE-M11.md`, `src/main/resources/db`.

## Acesso e segurança
Cada consulta exige uma concessão Bearer presa a um repositório, commit e geração, com validade e revogação; sem ela a resposta é 403. Requisições ao adaptador MCP com `Origin` são recusadas. O filtro de segredos é por padrões e não prova ausência de segredos.
Fontes: `README.md`, `docs/AUTORIZACAO-KE-M11.md`, `docs/FECHAMENTO-V1.md`.

## Limites e recursos
Cada indexação aceita até 100 arquivos, 512 KiB, 512 trechos, 64 KiB por arquivo e linhas de até 1400 caracteres, um repositório por concessão. Arquivos `.ps1`, `.sql` e `.properties` não entram.
Na VPS (sem GPU), uma rajada de consultas híbridas sustentou cerca de 5 por segundo; mais paralelismo só aumenta a espera.
Fontes: `docs/FECHAMENTO-V1.md`, `src/main/java/br/com/vinicius/knowledge/IngestaoSnapshotKe.java`, `src/main/java/br/com/vinicius/knowledge/LeitorGitKe.java`.

## Quando falha
Um arquivo recusado (linha longa demais, segredo detectado ou tamanho) derruba a indexação inteira: corrija a lista e rode de novo. Concessão expirada ou revogada devolve 403. Rodar de novo o mesmo commit com os mesmos arquivos reaproveita o que já foi indexado.
Fontes: `docs/OPERACAO-KE-M11.md`, `src/main/java/br/com/vinicius/knowledge/IngestaoSnapshotKe.java`.
