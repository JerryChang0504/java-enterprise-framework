# ============ 階段 1：建置（有 Maven + JDK，體積大，只在 build 時用） ============
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# 先只複製 pom.xml 下載依賴：只要 pom.xml 沒變，這一層會被快取，之後 rebuild 快很多
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# 再複製原始碼並打包（測試已在開發時跑過，映像建置時跳過以加快速度）
COPY src ./src
RUN mvn -B -q -DskipTests package

# ============ 階段 2：執行（只有 JRE，體積小） ============
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# 以非 root 使用者執行，較安全
RUN addgroup -S app && adduser -S app -G app
USER app

# 只從階段 1 拿出打包好的 jar
COPY --from=build /build/target/app.jar app.jar

EXPOSE 8080
# -Dfile.encoding / -Dstdout.encoding：讓容器 log 裡的中文不會變成 ?
ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-jar", "app.jar"]
