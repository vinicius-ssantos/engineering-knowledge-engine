# Benchmark preliminar

50 consultas de desenvolvimento rotuladas por arquivo, derivadas dos títulos e responsabilidades documentais observados. Não constituem holdout independente, nem rótulos exaustivos ou por linha. Busca global nos quatro snapshots, sem indexação persistente ou embeddings; somente metadados e ranks são emitidos. BM25 k1=1,2, b=0,75; normalização Unicode sem tradução. Execute `py -3 scripts/baseline_lexical.py` após preparar os snapshots privados descritos em docs/PILOTO.md. Não utilizar os resultados para aprovar KE-M5.
