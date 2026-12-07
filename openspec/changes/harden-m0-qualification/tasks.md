## Implementação
- [x] Validar hash do holdout e exigir status/revisor/autor distintos na revisão independente.
- [x] Vincular revisão, recursos e CI ao HEAD avaliado.
- [x] Rejeitar medições compartilhadas/observacionais como qualificação controlada.
- [x] Exigir métricas do benchmark vinculadas ao SHA e ao hash do holdout, separadas da decisão histórica; testar limites e vínculos inválidos.
- [ ] Verificar os demais critérios do benchmark e a proveniência do relatório antes de permitir GO; métricas declaradas são evidência parcial.
- [x] Cobrir ausência de revisão/CI, recursos observacionais e estado NO_GO em testes.
- [x] Atualizar documentação, validar OpenSpec em modo estrito e executar `mvnw verify`.
- [ ] Implementar verificação reproduzível da proveniência dos relatórios e identidade independente; até então o gate permanece NO_GO.
- [ ] Validar o fluxo completo de evidências externas e atualizar a documentação operacional.
