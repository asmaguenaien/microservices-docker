# ---------- Étape 1 : compilation (Maven + JDK 21) ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# On copie d'abord le pom seul : les dépendances restent en cache tant que le pom ne change pas
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------- Étape 2 : image finale légère (JRE seulement) ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/app.jar app.jar
# Port par défaut ; docker-compose peut le remplacer (SERVER_PORT) pour une autre instance
ENV SERVER_PORT=8088
EXPOSE 8088
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
