# Partie B : service Spring Boot.
# Étape 1 : compiler le jar exécutable avec Maven (image officielle Maven + JDK 17).
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /projet
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

# Étape 2 : un simple JRE 17 suffit pour lancer le jar (il contient son propre Tomcat).
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /projet/target/reservasalles-stats-1.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
