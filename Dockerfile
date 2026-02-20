# 1. Aşama: Derleme
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# 2. Aşama: Çalıştırma (Alpine tabanlı hafif imaj)
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# DNS hatalarını aşmak için yt-dlp'yi curl ile değil, Python pip üzerinden kuruyoruz
RUN apk add --no-cache ffmpeg python3 py3-pip nodejs && \
    pip3 install --no-cache-dir yt-dlp --break-system-packages

COPY --from=build /app/target/youtubedownloader-0.0.1-SNAPSHOT.jar /app/app.jar

WORKDIR /app/downloads

ENTRYPOINT ["java", "-jar", "/app/app.jar"]