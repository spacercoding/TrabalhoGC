FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY pom.xml mvnw ./
COPY .mvn .mvn
COPY src src
RUN ./mvnw package -DskipTests

# Imagem final pequena: contém apenas o JRE e o arquivo executável.
FROM eclipse-temurin:25-jre
ENV TZ=America/Sao_Paulo
ENV PORT=8080
ENV LOG_LEVEL=INFO
WORKDIR /app
COPY --from=build /app/target/trabalhoGC.jar app.jar
EXPOSE 8080
CMD ["java", "-Duser.timezone=America/Sao_Paulo", "-jar", "app.jar"]