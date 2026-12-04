FROM eclipse-temurin:17-jdk-focal AS build
WORKDIR /app

# Copiar solo los necesarios para el build (wrapper maven)
COPY .mvn/ .mvn/
COPY mvnw .
COPY pom.xml .
RUN ./mvnw -B dependency:go-offline

# Copiar el source y compilar
COPY src ./src
RUN ./mvnw -B clean package -DskipTests

# Etapa de runtime (más liviana)
FROM eclipse-temurin:17-jre-focal
WORKDIR /app

# Copiar el jar generado (ajusta el nombre si tu pom.xml tiene otro artifactId)
ARG JAR_FILE=target/demo-0.0.1-SNAPSHOT.jar
COPY --from=build ${JAR_FILE} app.jar

# Variables por defecto (sobreescribibles con -e o docker-compose env_file)
ENV SPRING_PROFILES_ACTIVE=postgres
ENV JAVA_OPTS=""

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]