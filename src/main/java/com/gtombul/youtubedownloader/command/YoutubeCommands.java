package com.gtombul.youtubedownloader.command;

import com.gtombul.youtubedownloader.service.DownloadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.jline.tui.component.flow.ComponentFlow;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class YoutubeCommands {

    private final DownloadService downloadService;
    private final ComponentFlow.Builder componentFlowBuilder;

    @Autowired
    public YoutubeCommands(DownloadService downloadService, ComponentFlow.Builder componentFlowBuilder) {
        this.downloadService = downloadService;
        this.componentFlowBuilder = componentFlowBuilder;
    }

    @Command(name = "indir", description = "YouTube İndirme Sihirbazını başlatır.")
    public void startWizard() {
        System.out.println("=== YouTube Kaliteli İndirme Aracına Hoş Geldiniz ===");

        ComponentFlow flow = componentFlowBuilder.clone().reset()
                .withSingleItemSelector("format")
                .name("Nasıl indireyim? (Yön tuşlarıyla seçip Enter'a basın)")
                .selectItem("Video [MP4]", "1")
                .selectItem("Sadece Müzik [MP3]", "2")
                .and()
                .withStringInput("links")
                .name("İndirmek istediğiniz linkleri girin (Virgül, boşluk veya alt alta kopyalayıp yapıştırabilirsiniz):")
                .and()
                .build();

        ComponentFlow.ComponentFlowResult result = flow.run();
        String formatResponse = result.getContext().get("format");
        String linksInput = result.getContext().get("links");

        if (linksInput == null || linksInput.trim().isEmpty()) {
            System.out.println("Hiç link girmediniz. İşlem iptal edildi.");
            return;
        }

        boolean isAudioOnly = "2".equals(formatResponse);

        List<String> urls = Arrays.stream(linksInput.split("[,\\s\n\r]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty() && s.startsWith("http")) // Ekstra güvenlik: Sadece http ile başlayanları al
                .collect(Collectors.toList());

        System.out.println("\n" + urls.size() + " adet link algılandı. İşleme başlanıyor...\n");
        downloadService.download(urls, isAudioOnly);
    }

}