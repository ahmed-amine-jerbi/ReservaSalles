# Partie A : application web sur Tomcat 10.1.
# Étape 1 : compiler le WAR avec Maven (image officielle Maven + JDK 17).
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /projet
# Le pom seul d'abord : Docker garde les dépendances en cache tant que le pom ne change pas.
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

# Étape 2 : l'image finale ne contient que Tomcat et le WAR (pas Maven ni les sources).
FROM tomcat:10.1-jdk17
COPY --from=build /projet/target/reservasalles.war /usr/local/tomcat/webapps/reservasalles.war
EXPOSE 8080
