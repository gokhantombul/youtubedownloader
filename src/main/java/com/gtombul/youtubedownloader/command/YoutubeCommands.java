package com.gtombul.youtubedownloader.command;

import com.gtombul.youtubedownloader.service.DownloadService;
import org.jline.terminal.Terminal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.jline.tui.component.SingleItemSelector;
import org.springframework.shell.jline.tui.component.StringInput;
import org.springframework.shell.jline.tui.component.support.SelectorItem;
import org.springframework.shell.jline.tui.style.TemplateExecutor;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class YoutubeCommands {

    private final DownloadService downloadService;
    private final Terminal terminal;
    private final ResourceLoader resourceLoader;
    private final TemplateExecutor templateExecutor; // Eksik olan parça buydu

    @Autowired
    public YoutubeCommands(DownloadService downloadService,
                           Terminal terminal,
                           ResourceLoader resourceLoader,
                           TemplateExecutor templateExecutor) {
        this.downloadService = downloadService;
        this.terminal = terminal;
        this.resourceLoader = resourceLoader;
        this.templateExecutor = templateExecutor;
    }

    @Command(name = "indir", description = "YouTube İndirme Sihirbazını başlatır.")
    public void startWizard() {
        System.out.println("\n=== YouTube Kaliteli İndirme Aracına Hoş Geldiniz ===");

        // 1. FORMAT SEÇİMİ
        List<SelectorItem<String>> items = Arrays.asList(
                SelectorItem.of("Video [MP4]", "1"),
                SelectorItem.of("Sadece Müzik [MP3]", "2")
        );

        SingleItemSelector<String, SelectorItem<String>> selector = new SingleItemSelector<>(terminal, items, "Nasıl indireyim? (Yön tuşlarıyla seçin)", null);
        selector.setResourceLoader(resourceLoader);
        selector.setTemplateExecutor(templateExecutor); // Motoru buraya bağladık

        SingleItemSelector.SingleItemSelectorContext<String, SelectorItem<String>> selectorContext = selector.run(SingleItemSelector.SingleItemSelectorContext.empty());
        Optional<String> formatResult = selectorContext.getResultItem().map(SelectorItem::getItem);

        if (formatResult.isEmpty()) {
            System.out.println("Seçim yapılmadı. İşlem iptal edildi.");
            return;
        }

        // 2. LİNK GİRİŞİ
        StringInput input = new StringInput(terminal, "Linkleri girin (Boş bırakırsanız 'links.txt' okunur): ", "links.txt");
        input.setResourceLoader(resourceLoader);
        input.setTemplateExecutor(templateExecutor); // Motoru buraya da bağladık

        StringInput.StringInputContext inputContext = input.run(StringInput.StringInputContext.empty());
        String linksInput = inputContext.getResultValue();

        // 3. DOSYA VEYA LİNK İŞLEME MANTIĞI
        String rawLinks = (linksInput == null || linksInput.trim().isEmpty()) ? "links.txt" : linksInput.trim();

        if (rawLinks.toLowerCase().endsWith(".txt")) {
            try {
                // Docker yolu (/app/proje_koku) veya yerel dizin
                Path filePath = Paths.get("/app/proje_koku", rawLinks);
                if (!Files.exists(filePath)) {
                    filePath = Paths.get(rawLinks);
                }

                if (Files.exists(filePath)) {
                    System.out.println("📄 Dosya okunuyor: " + filePath.toAbsolutePath());
                    rawLinks = Files.readString(filePath);
                } else {
                    System.out.println("❌ Hata: '" + rawLinks + "' dosyası bulunamadı!");
                    return;
                }
            } catch (Exception e) {
                System.err.println("❌ Dosya okuma hatası: " + e.getMessage());
                return;
            }
        }

        // 4. İNDİRME İŞLEMİ
        boolean isAudioOnly = "2".equals(formatResult.get());
        List<String> urls = Arrays.stream(rawLinks.split("[,\\s\n\r]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty() && s.startsWith("http"))
                .collect(Collectors.toList());

        if (urls.isEmpty()) {
            System.out.println("⚠️ İndirilecek geçerli link bulunamadı.");
            return;
        }

        System.out.println("\n🚀 " + urls.size() + " adet link algılandı. İşlem başlıyor...\n");
        downloadService.download(urls, isAudioOnly);
    }
}