package com.gtombul.youtubedownloader.service;

import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DownloadService {

    private static final Pattern PERCENT_PATTERN = Pattern.compile("\\[download\\]\\s+([0-9.]+)%");

    public void download(List<String> urls, boolean isAudioOnly) {
        System.out.println("İndirme işlemi başlatılıyor... Lütfen bekleyin.");

        // Hatalı linkleri tutacağımız liste
        List<String> failedUrls = new ArrayList<>();

        for (String url : urls) {
            if (url == null || url.trim().isEmpty()) continue;

            System.out.println("\nİşleniyor: " + url);
            try {
                ProcessBuilder processBuilder = new ProcessBuilder();

                if (isAudioOnly) {
                    processBuilder.command("yt-dlp", "-f", "bestaudio/best", "-x", "--audio-format", "mp3", "--audio-quality", "0", url);
                } else {
                    processBuilder.command("yt-dlp", "-f", "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best", "--merge-output-format", "mp4", url);
                }

                processBuilder.redirectErrorStream(true);
                Process process = processBuilder.start();

                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                boolean isDownloading = false;

                while ((line = reader.readLine()) != null) {
                    Matcher matcher = PERCENT_PATTERN.matcher(line);

                    if (matcher.find()) {
                        try {
                            float percent = Float.parseFloat(matcher.group(1));
                            printProgressBar(percent);
                            isDownloading = true;
                        } catch (NumberFormatException e) {
                            // Format hatasını atla
                        }
                    } else if (line.contains("[download] Destination:")) {
                        if (isDownloading) {
                            System.out.println();
                            isDownloading = false;
                        }
                        String fileName = line.substring(line.indexOf("Destination:") + 12).trim();
                        System.out.println("\n⬇️ İndirilen Parça: " + fileName);

                        // YENİ EKLENEN KISIM: Birleştirme başladığında kullanıcıyı bilgilendir
                    } else if (line.startsWith("[Merger]")) {
                        if (isDownloading) {
                            System.out.println();
                            isDownloading = false;
                        }
                        System.out.println("\n⏳ Görüntü ve ses birleştiriliyor... Lütfen bekleyin (Bu işlem videonun boyutuna göre biraz sürebilir).");

                    } else if (!line.startsWith("[download]")) {
                        if (isDownloading) {
                            System.out.println();
                            isDownloading = false;
                        }
                        // Gereksiz logları gizlemek istersen buradaki System.out.println(line); satırını silebilirsin
                        // Biz şimdilik temiz dursun diye sadece kritik logları gösteriyoruz.
                    }
                }

                int exitCode = process.waitFor();
                if (exitCode == 0) {
                    System.out.println("✅ Başarıyla indirildi: " + url);
                } else {
                    System.err.println("❌ İndirme başarısız oldu (Hata Kodu: " + exitCode + "): " + url);
                    failedUrls.add(url); // Hata alan linki listeye ekle
                }

            } catch (Exception e) {
                System.err.println("Beklenmeyen bir hata oluştu: " + e.getMessage());
                failedUrls.add(url); // Beklenmeyen bir hata olursa da listeye ekle
            }
        }
        System.out.println("\n🎉 Tüm işlemler tamamlandı!");

        // İşlem sonunda hatalı linkler varsa rapor oluştur
        if (!failedUrls.isEmpty()) {
            createErrorReport(failedUrls);
        }
    }

    private void printProgressBar(float percentage) {
        int totalBars = 40;
        int filledBars = (int) ((percentage / 100.0f) * totalBars);

        StringBuilder bar = new StringBuilder("\r\033[K[");
        for (int i = 0; i < totalBars; i++) {
            if (i < filledBars) {
                bar.append("█");
            } else {
                bar.append("-");
            }
        }
        bar.append(String.format("] %.1f%%", percentage));

        System.out.print(bar.toString());
        System.out.flush();
    }

    // Hata raporunu TXT olarak kaydeden metod
    private void createErrorReport(List<String> failedUrls) {
        try {
            Path reportPath = Paths.get("hatali_linkler.txt"); // /app/downloads dizinine yazar

            StringBuilder reportContent = new StringBuilder();
            reportContent.append("=== İNDİRİLEMEYEN LİNKLER RAPORU ===\n");
            reportContent.append("Aşağıdaki linkler yaş kısıtlaması, gizlilik ayarları veya silinmiş olma sebebiyle indirilemedi:\n\n");

            for (String url : failedUrls) {
                reportContent.append(url).append("\n");
            }

            Files.writeString(reportPath, reportContent.toString());
            System.out.println("\n⚠️ Bazı linkler indirilemedi. Rapor 'indirilenler/hatali_linkler.txt' dosyasına kaydedildi.");
        } catch (Exception e) {
            System.err.println("\nHata raporu oluşturulamadı: " + e.getMessage());
        }
    }
}