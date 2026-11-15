FROM eclipse-temurin:25-jdk
ENV TZ=America/Sao_Paulo
WORKDIR /projetoGC
COPY . .
RUN ./mvnw package -DskipTests
###################################
CMD ["java", "-Duser.timezone=America/Sao_Paulo", "-jar", "target/trabalhoGC.jar"]
###################################