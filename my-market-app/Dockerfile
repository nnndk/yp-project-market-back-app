FROM amazoncorretto:21-alpine-jdk AS build
WORKDIR /app

COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY src ./src
RUN ./mvnw clean package -DskipTests -B

FROM amazoncorretto:21-alpine-jdk
ENV SPRING_PROFILES_ACTIVE=docker
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar
COPY --from=build /app/target/classes/storage/ /app/storage/

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]