FROM eclipse-temurin:17-jdk-focal AS build
WORKDIR /app

# Copiar solo los necesarios para el build (wrapper maven)
COPY .mvn/ .mvn/
COPY mvnw .
COPY pom.xml .
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

# Copiar el source y compilar
COPY src ./src
RUN ./mvnw -B clean package -DskipTests

# Etapa de runtime (más liviana)
FROM eclipse-temurin:17-jre-focal
WORKDIR /app

# Copiar el jar generado
COPY --from=build /app/target/*.jar app.jar

# Variables por defecto (sobreescribibles desde Render)
ENV SPRING_PROFILES_ACTIVE=postgres
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -Xss512k"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
