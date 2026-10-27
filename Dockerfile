# ==========================================
# Etapa 1: build con Maven + JDK 21
# ==========================================
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Copiamos primero el pom para aprovechar la caché de dependencias
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Copiamos el código y empaquetamos (sin tests para acelerar el build)
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ==========================================
# Etapa 2: runtime ligero con JRE 21
# ==========================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Usuario no root por seguridad
RUN addgroup -S app && adduser -S app -G app
USER app

COPY --from=build /workspace/target/*.jar app.jar

# Railway inyecta PORT; en local usamos 8080 por defecto
ENV PORT=8080
EXPOSE 8080

# Opciones de la JVM (se pueden sobreescribir desde compose o Railway)
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -Dserver.port=${PORT} -jar /app/app.jar"]
