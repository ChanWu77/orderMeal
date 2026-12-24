# 1. Build 階段（依你的 pom.xml Java 8 設定選用對應 Maven + JDK 8 映像檔）
FROM maven:3.8.8-eclipse-temurin-8 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -q -B dependency:go-offline

COPY src ./src
RUN mvn -q -B -DskipTests clean package

# 2. Run 階段
FROM eclipse-temurin:8-jre
WORKDIR /app
COPY --from=build /app/target/app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

