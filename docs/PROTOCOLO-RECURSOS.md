# Protocolo de recursos e impacto no CI

## Pré-verificação
O script histórico `scripts/medir_recursos.py` não existe no HEAD atual. A pré-verificação automatizada precisa ser reimplementada e validada antes de executar este protocolo; a disponibilidade pontual de memória não substitui essa verificação. O procedimento exigido coleta cinco amostras de RAM/VRAM, disco livre, estado do Ollama por GET loopback e digest do modelo. Deve exigir 8 GiB livres em todas as amostras e 15 GiB de disco, sem iniciar serviço, download ou inferência. Prontidão de pré-verificação não equivale a qualificação.

## Medição
Executar sem a flag somente em ambiente apto. Interromper exclusivamente o subprocesso próprio caso RAM livre fique abaixo de 4 GiB, falhe a amostragem ou exceda 180 s. Preservar amostras e motivo. Nenhum processo de terceiros deve ser encerrado. Expiração do modelo permanece 30 s. Comparar queda de RAM disponível e VRAM com baseline; host compartilhado não prova causalidade nem pico exato. Persistir relatórios sem conteúdo do corpus. Não substituir evidência de aborto anterior por sucesso.

## Impacto nos runners
Antes de qualificar, selecionar um workload representativo já aprovado do runner local, fixar commit, comando, versão JDK, dependências, estado de caches e configuração do runner. Executar ao menos cinco pares baseline/concorrência, alternando ordem e evitando outros jobs não controlados. Medir tempos de execução, não fila; registrar falhas, timeout, amostras de RAM e GPU. Não iniciar concorrência quando preflight falhar ou disputar capacidade com pipeline em execução. Comparar medianas pareadas: 100*(mediana dos quocientes duração concorrente/base - 1). Meta proposta <=5%, sem regressão de sucesso. Relatar dispersão e insuficiência de amostra. CI hospedado pelo GitHub não mede interferência no runner local. Esta etapa ainda não foi executada.

Relatórios de preflight e medições observacionais não habilitam GO sozinhos. Revisão semântica independente e vínculo verificável das evidências continuam necessários. Nenhuma aprovação humana obrigatória.
