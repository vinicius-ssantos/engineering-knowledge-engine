## Implementação
- [x] Implementar política local de um principal com token, identidade e escopo configurados no servidor; ausência de configuração nega acesso.
- [x] Determinar classificação de confiança por política do servidor.
- [x] Impedir que alegações do corpo ampliem escopo ou confiança; rejeitar resultados de outro repositório.
- [x] Testar autorização negada, configuração ausente, promoção indevida de fonte e transporte HTTP em banco isolado.
- [x] Validar OpenSpec e suíte offline; documentar configuração e limitação de principal único.
- [ ] Executar revisão automatizada de segurança e gates no SHA final antes de qualificar adoção.
- [x] Aplicar o limite ao JSON serializado completo, incluindo metadados e escapes; testar conteúdo multibyte e metadados grandes.
- [x] Remover campos não confiáveis e mensagens de exceção em texto dos logs de auditoria; testar conteúdo sensível e quebra de linha.
