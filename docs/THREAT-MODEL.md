# Modelo de ameaças

Ativos: código privado, metadados, embeddings, identidade e evidências. Ameaças: vazamento entre tenants, conteúdo revogado/obsoleto, segredos, instruções maliciosas, exaustão de recursos e egress indevido. Controles: allowlist explícita, snapshots imutáveis, rejeição de symlinks e arquivos não versionados, scan de segredos antes de embeddings, escopo deny-by-default antes da busca e entrega, testes de exclusão/invalidação, limites de resultados/chunks, auditoria sem conteúdo sensível e recuperação tratada como dado não confiável. Falhar fechado diante de autorização/atualidade desconhecidas. Nunca conceder permissões com base em RAG. Produção desabilitada até testes negativos e qualificação automatizada.
# Limitação da leitura de arquivos

O runner resolve o caminho real antes de ler e recusa links que escapem do repositório declarado. Essa conferência não é atômica com a leitura: uma alteração concorrente nos diretórios pode invalidar a verificação. Executar ingestão somente sobre snapshots imutáveis ou diretórios sem escritores concorrentes até que a abertura segura seja implementada e validada.
