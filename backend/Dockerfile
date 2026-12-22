# Etapa 1: compila el JAR con Maven (sin correr pruebas; esas corren con mvn verify)
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# Etapa 2: imagen liviana solo con el JRE
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system reverso
COPY --from=build /app/target/reverso-backend-*.jar app.jar
USER reverso
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
