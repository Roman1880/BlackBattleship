# syntax=docker/dockerfile:1

# ---------------------------------------------------------------------------
# 1. Build — compila e empacota a aplicação com Maven dentro da imagem
# ---------------------------------------------------------------------------
FROM eclipse-temurin:23-jdk-alpine AS build

WORKDIR /build

RUN apk add --no-cache maven

# Copiar primeiro só o pom.xml: enquanto as dependências não mudarem, esta
# camada (e a descarga do ~/.m2) fica em cache entre builds.
COPY pom.xml ./
RUN mvn -B -ntp dependency:go-offline

COPY src ./src

# Os testes Selenium precisam de um browser e da aplicação alvo a correr;
# são executados na pipeline do GitHub Actions (job "build-test"), não aqui.
RUN mvn -B -ntp clean package -DskipTests \
 && mv target/BlackBattleship-1.0-SNAPSHOT.jar /build/app.jar

# ---------------------------------------------------------------------------
# 2. Runtime — só o JRE e o jar, sem Maven nem código-fonte
# ---------------------------------------------------------------------------
FROM eclipse-temurin:23-jre-alpine

RUN addgroup -S app && adduser -S -G app app

WORKDIR /app

ENV SERVER_PORT=8080

COPY --from=build --chown=app:app /build/app.jar app.jar

USER app

EXPOSE 8080

# O busybox do Alpine traz wget; /health é servido pelo próprio processo.
HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
    CMD wget -q -O /dev/null "http://127.0.0.1:${SERVER_PORT}/health" || exit 1

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-Dfile.encoding=UTF-8", "-jar", "app.jar"]
