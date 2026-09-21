FROM eclipse-temurin:25-jdk
WORKDIR /projetoGC
COPY . .
RUN ./mvnw package -DskipTests
###################################
CMD ["java", "-jar", "target/trabalhoGC.jar"]
###################################