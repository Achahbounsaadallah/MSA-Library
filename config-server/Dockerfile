# --- Etape 1 : Build (JDK 17 + Maven) ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Mise en cache des dependances Maven
COPY pom.xml .
RUN mvn -B -q dependency:go-offline || true

# Compilation du JAR executable
COPY src ./src
RUN mvn -B package -DskipTests

# --- Etape 2 : Runtime leger (JRE 17 Alpine) ---
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8888
ENTRYPOINT ["java", "-jar", "app.jar"]
