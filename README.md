# 🚀 YouTube Quality Downloader CLI (Spring Boot & Shell)

An interactive, fully Dockerized command-line (CLI) YouTube downloader built with Java 25 and modern Spring Shell 4 architecture. It leverages the power of `yt-dlp` and `FFmpeg` under the hood to download and merge videos and music in the **highest possible quality**.

No need to install Java, FFmpeg, or Python on your host machine; it works entirely "plug-and-play" thanks to Docker.

## ✨ Features

- **🎛️ Interactive Menu:** A sleek CLI menu powered by Spring Shell ComponentFlow, navigable with arrow keys.
- **🔥 Maximum Quality:** Downloads the best video (MP4) and best audio (M4A) streams separately and merges them losslessly via FFmpeg. Alternatively, downloads audio files as highest-quality MP3s.
- **📦 Batch Downloading:** Seamlessly processes hundreds of links separated by commas, spaces, or newlines.
- **📊 Dynamic Progress Bar:** A clean, single-line progress bar that updates in real-time without cluttering your terminal.
- **⚠️ Smart Error Reporting:** Automatically detects links that fail due to age restrictions or deletion, and generates a `hatali_linkler.txt` error report at the end of the process.
- **🐳 Fully Isolated:** The multi-stage Docker build includes its own Java 25, Node.js, Python, yt-dlp, and FFmpeg environment.

## 🛠️ Installation & Usage

### Prerequisites
- You only need **Docker** and **Docker Compose** installed on your system. Nothing else!

### Running the Application

1. Clone the repository and navigate to the project directory:
   ```bash
   git clone [https://github.com/gokhantombul/youtubedownloader.git](https://github.com/gokhantombul/youtubedownloader.git)
   cd youtubedownloader

2. (First time only) Build the Docker image from scratch:
   ```bash
   docker compose build --no-cache

3. Run the interactive CLI:
   ```bash
   docker compose run --rm youtubedownloader

Note: All downloaded media files and error reports will be automatically saved in the indirilenler (downloads) folder in the project root.

<hr>

# 🚀 YouTube Quality Downloader CLI (Spring Boot & Shell)

Java 25 ve modern Spring Shell 4 mimarisi kullanılarak geliştirilmiş, etkileşimli ve tamamen Dockerize edilmiş bir komut satırı (CLI) YouTube indirme aracıdır. Arka planda `yt-dlp` ve `FFmpeg`'in gücünü kullanarak videoları ve müzikleri **en yüksek kalitede** indirip birleştirir.

Bilgisayarınıza Java, FFmpeg veya Python kurmanıza gerek yoktur; Docker sayesinde tamamen "tak-çalıştır" mantığıyla çalışır.

## ✨ Özellikler

- **🎛️ Etkileşimli Menü:** Spring Shell ComponentFlow sayesinde yön tuşlarıyla çalışan şık CLI menüsü.
- **🔥 Maksimum Kalite:** Videoları en iyi görüntü (MP4) ve en iyi ses (M4A) formatında ayrı ayrı indirip kalite kaybı olmadan FFmpeg ile birleştirir. Ses dosyalarını en yüksek kalitede MP3 olarak indirir.
- **📦 Toplu İndirme:** Virgül, boşluk veya alt alta kopyalanmış yüzlerce linki aynı anda işleyebilir.
- **📊 Dinamik Progress Bar:** İndirme sürecini saniye saniye takip edebileceğiniz, terminali kirletmeyen tek satırlık şık bir ilerleme çubuğu.
- **⚠️ Akıllı Hata Raporlama:** Yaş kısıtlaması veya silinmiş olma gibi sebeplerle indirilemeyen linkleri tespit eder ve işlem sonunda `hatali_linkler.txt` olarak raporlar.
- **🐳 Tamamen İzole:** Multi-stage Docker build sayesinde kendi içinde Java 25, Node.js, Python, yt-dlp ve FFmpeg barındırır.

## 🛠️ Kurulum ve Kullanım

### Ön Koşullar
- Bilgisayarınızda **Docker** ve **Docker Compose** kurulu olmalıdır. Başka hiçbir araca ihtiyacınız yok!

### Çalıştırma Adımları
1. Projeyi bilgisayarınıza klonlayın ve proje klasörüne girin:
   ```bash
   git clone [https://github.com/gokhantombul/youtubedownloader.git](https://github.com/gokhantombul/youtubedownloader.git)
   cd youtubedownloader

2. (İlk kullanıma özel) Docker imajını sıfırdan inşa edin:
   ```bash
   docker compose build --no-cache

3. Uygulamayı ve etkileşimli menüyü başlatın:
   ```bash
   docker compose run --rm youtubedownloader

Not: İndirilen tüm medya dosyaları ve hata raporları projenin ana dizinindeki indirilenler klasörüne otomatik olarak kaydedilecektir.
