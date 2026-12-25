# engineering-knowledge-engine

## O que é
Motor Java 21 (Spring AI) que recupera trechos de repositórios num commit fixo e responde com arquivo e linhas. É uma v1 experimental; a decisão de adoção continua ADIAR.
Fontes: `README.md`, `docs/FECHAMENTO-V1.md`.

## Onde roda
K3s da VPS, namespace `knowledge`, Deployment `ke-context` com os contêineres `ollama` e `ke`. A API só escuta em loopback dentro do pod, sem Service nem Ingress; o acesso é por port-forward, pelo script de consulta.
Fontes: `k8s/bootstrap/vps-ke/workloads.yaml` e `scripts/consultar-vps-ke.sh` no `personal-platform-infra`.

## Dependências
PostgreSQL com pgvector da plataforma (namespace `data`, banco `ke`, papéis `ke_writer` e `ke_reader`) e Ollama 0.30.10 com o modelo `qwen3-embedding:0.6b` fixado por digest.
Fontes: `k8s/bootstrap/vps-ke/` no `personal-platform-infra`.

## Implantação e versões
O job `imagem` do CI gera a imagem, publicada num pacote privado do GHCR e importada no containerd da VPS. A indexação de um commit é feita por `scripts/ingest-vps-ke.sh`.
Fontes: `Dockerfile`, `.github/workflows/fundacao.yml`.

## Backup
O banco `ke` entra no backup lógico do PostgreSQL, que cobre todos os bancos. A restauração desse banco não foi testada. O índice também pode ser refeito reindexando.
Fontes: `openspec/changes/vps-ke-context-service/evidencia.md` no `personal-platform-infra`.

## Acesso e segurança
Cada repositório indexado tem a própria credencial Bearer, válida por 30 dias; sem ela a resposta é 403. A saída de rede do pod é limitada ao PostgreSQL e ao DNS.
Fontes: `k8s/bootstrap/vps-ke/controls.yaml` no `personal-platform-infra`.

## Limites e recursos
Contêiner `ke`: até 1 CPU e 768Mi de memória. Contêiner `ollama`: até 3 CPU e 2Gi. Cada indexação aceita até 100 arquivos, 512 KiB, 512 trechos e linhas de até 1400 caracteres.
Fontes: `k8s/bootstrap/vps-ke/workloads.yaml` no `personal-platform-infra`, `src/main/java/br/com/vinicius/knowledge/IngestaoSnapshotKe.java`.

## Quando falha
O pod volta pronto após reinício. Credencial expirada exige reindexar. Mudança nas concessões exige reiniciar o Deployment. Durante uma indexação o serviço fica fora do ar.
Fontes: `openspec/changes/vps-ke-context-service/evidencia.md` no `personal-platform-infra`.
