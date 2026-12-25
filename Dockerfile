# O JAR vem do `mvnw verify` do mesmo commit (job `imagem`); aqui só entra o runtime.
FROM eclipse-temurin:21-jre-noble@sha256:24993b031606539deb2743c4623a63285995177fcabbf8f99378a241dddab5f7
# `git` lê os blobs do commit durante a ingestão.
RUN apt-get update && apt-get upgrade -y --no-install-recommends \
    && apt-get install -y --no-install-recommends git && rm -rf /var/lib/apt/lists/* \
    && rm -f /usr/bin/pebble
COPY target/engineering-knowledge-engine-0.0.1-SNAPSHOT.jar /app/ke.jar
USER 10001
ENTRYPOINT ["java", "-jar", "/app/ke.jar"]
