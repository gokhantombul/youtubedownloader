# 1. Aşama: Maven ve Java 25 ile derleme
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# 2. Aşama: Java 25 JRE Çalıştırma Ortamı
FROM eclipse-temurin:25-jre-jammy
WORKDIR /app

# Gerekli araçların kurulumu (nodejs eklendi)
RUN apt-get update && \
    apt-get install -y ffmpeg curl python3 nodejs && \
    rm -rf /var/lib/apt/lists/*

# yt-dlp kurulumu
RUN curl -L https://github.com/yt-dlp/yt-dlp/releases/latest/download/yt-dlp -o /usr/local/bin/yt-dlp && \
    chmod a+rx /usr/local/bin/yt-dlp

# HATANIN ÇÖZÜLDÜĞÜ SATIR: pom.xml'e uygun doğru JAR ismi kopyalanıyor
COPY --from=build /app/target/youtubedownloader-0.0.1-SNAPSHOT.jar /app/app.jar

WORKDIR /app/downloads

ENTRYPOINT ["java", "-jar", "/app/app.jar"]