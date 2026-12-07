# Autorização e confiança no servidor

## Problema

O cliente controla identidade, escopo e classificação normativa na requisição. Um token compartilhado não associa identidade a permissões, permitindo alegações de escopo e a omissão do filtro de injeção.

## Mudança

O servidor deve obter identidade e escopo de um provedor autenticado e determinar a classificação das fontes por política confiável. Na ausência ou falha do provedor, negar sem executar a recuperação. Os campos enviados pelo cliente não conferem autoridade. Não introduzir revisão humana obrigatória ou ampliar permissões externas.
