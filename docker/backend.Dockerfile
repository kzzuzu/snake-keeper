# 多階段建構 - 建構階段
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# 複製 pom.xml 並下載依賴（利用 Docker cache）
COPY backend/pom.xml .
RUN mvn dependency:go-offline

# 複製原始碼並編譯
COPY backend/src ./src
RUN mvn clean package -DskipTests

# 執行階段 - 使用較小的 JRE image
FROM eclipse-temurin:21-jre
WORKDIR /app

# 建立 logs 目錄
RUN mkdir -p /app/logs

# 從建構階段複製編譯好的 JAR
COPY --from=build /app/target/*.jar app.jar

# 暴露 port（Spring Boot 預設 8080）
EXPOSE 8080

# 啟動應用程式
ENTRYPOINT ["java", "-jar", "app.jar"]