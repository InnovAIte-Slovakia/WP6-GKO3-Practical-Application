# Generated/modified by AI opencode, used model google/gemini-4-neon
#
# Runtime image only. The bootJar is built outside the image and copied in here —
# Gradle does not run inside the image.
#
# Building locally therefore requires the jar first:
#   ./gradlew :bl-gko:bootJar && docker build -t gko-svc .
#   ./gradlew :bl-sla:bootJar && docker build --build-arg JAR_FILE=slav3/bl/build/libs/sla-0.0.1-SNAPSHOT.jar -t sla-svc .
FROM eclipse-temurin:25

# Agent download is its own layer so it stays cached across builds; the
# download is integrity-pinned by sha256.
RUN mkdir -p /opt/gko \
 && apt-get update \
 && apt-get install -y --no-install-recommends curl ca-certificates \
 && curl -fsSL -o /opt/gko/opentelemetry-javaagent-2.29.0.jar \
      https://repo1.maven.org/maven2/io/opentelemetry/javaagent/opentelemetry-javaagent/2.29.0/opentelemetry-javaagent-2.29.0.jar \
 && echo "546531ca690a8603d2923b6db26bbda35c6409327b1e610430ae33c2f8f68050  /opt/gko/opentelemetry-javaagent-2.29.0.jar" | sha256sum -c - \
 && rm -rf /var/lib/apt/lists/*

# Last layer on purpose: this is the only instruction whose input changes
# per build, everything above stays a cache hit across gko3-svc and sla3-svc.
ARG JAR_FILE=gkov3/bl/build/libs/gko-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} /opt/gko/app.jar

CMD ["sh", "-c", "java $JAVA_OPTS -javaagent:/opt/gko/opentelemetry-javaagent-2.29.0.jar -jar /opt/gko/app.jar"]
