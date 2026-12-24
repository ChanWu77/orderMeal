# 後端多階段建置 : 第一階段用 Maven 編譯，第二階段只放 JRE + jar
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B -DskipTests clean package

COPY src./src
RUN mvn-q-B-DskipTests clean package

FROM eclipse-temurin:17-jre
WORKDIR/app
COPY--from=build/app/target/*.jar app.jar
EXPOSE 8080
ENV SPRING_PROPFILES_ACTIVE=docker
ENTRYPOINT["java","-jar","app.jar"]