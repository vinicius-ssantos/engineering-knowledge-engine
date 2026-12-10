# ADR 0004 — Contrato de produto e política de qualificação M11

Estado: decisão de projeto aceita pela execução autônoma para especificação; implementação e integração permanecem não qualificadas.

## Contexto
A recuperação existente não comprova identidade autenticada ou seleção de SHA e devolve primeiro trecho do caminho. M5 e runner Java usam limiares diferentes. O produto precisa de contrato testável e evidência atual antes de crescer.

## Decisão
Adotar o contrato docs/CONTRATO-PRODUTO-KE-V1.md e política benchmark/politica-ke-m11.json. M11 entrega recuperação por trecho e revisão, escopo confiável e consumidor real isolado; M12 compila contexto orientado a tarefa. Preservar Gateway, AES/Runtime e Git Authority como autoridades respectivas. Credencial de serviço vinculada a escopo no piloto, sem confiar em JSON e sem exposição pública; validar transporte/atestação real antes de integração. Não adotar agentes, outro banco ou framework adicional por necessidade de planejamento. Java 21/Spring Boot/Spring AI e PostgreSQL existentes como baseline.

## Alternativas
Manter contrato legado: rejeitado para uso real, por não verificar origem da identidade/revisão. Adotar novo orquestrador/GraphRAG agora: adiado, sem benefício medido e não necessário à M11. Reutilizar limiares antigos: rejeitado para gate atual; preservar históricos e escolher combinação mais exigente antes do ensaio. Credencial piloto não substitui autoridade do Gateway.

## Consequências e rollback
Mudanças em API/consumidor devem ser versionadas e opt-in; modo legado não contorna autorização. Falhas devolvem estado explícito sem conteúdo. Implementar testes e evidências em #92–#96, não presumir que decisão de design equivale a GO produtivo. Rollback desativa KE e mantém fonte primária autorizada; não restaura acesso inseguro. Revisões futuras por IA autorizada, com evidência SHA e critérios técnicos, sem gate humano.
