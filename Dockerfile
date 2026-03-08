FROM maven:3.9.6-eclipse-temurin-17

WORKDIR /app

COPY pom.xml ./
COPY .mvn .mvn
COPY mvnw mvnw
COPY mvnw.cmd mvnw.cmd
RUN chmod +x mvnw
RUN ./mvnw -q -DskipTests dependency:go-offline

COPY src src

EXPOSE 8081

CMD ["./mvnw", "spring-boot:run"]
