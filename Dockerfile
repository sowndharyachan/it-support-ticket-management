FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:17-jre

WORKDIR /app

RUN apt-get update \
    && apt-get upgrade -y \
    && apt-get clean \
    && rm -rf /var/lib/apt/lists/*

RUN rm -f /usr/bin/pebble

RUN useradd -r -u 10001 appuser

COPY --from=build /app/target/ticket-management-1.0.0.jar app.jar

USER 10001

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app/app.jar"]