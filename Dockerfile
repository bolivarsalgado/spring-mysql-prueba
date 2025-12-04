# ============================
# 1) Etapa de build (Maven + JDK 21)
# ============================
FROM maven:3.9-eclipse-temurin-21 AS build

# Carpeta de trabajo dentro del contenedor
WORKDIR /app

# Copiamos solo el pom primero para cachear dependencias
COPY pom.xml .

# Descargamos dependencias para que los siguientes builds sean más rápidos
RUN mvn -q -DskipTests dependency:go-offline

# Ahora sí copiamos el código fuente
COPY src ./src

# Construimos el JAR de Spring Boot
RUN mvn clean package -DskipTests

# ============================
# 2) Etapa de runtime (solo JRE 21)
# ============================
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copiamos el JAR generado en la etapa anterior
COPY --from=build /app/target/*.jar app.jar

# Puerto interno de la app (ajusta si usas otro)
EXPOSE 7070

# Variables opcionales
ENV JAVA_OPTS=""
ENV SPRING_PROFILES_ACTIVE=prod

# Comando de arranque
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
