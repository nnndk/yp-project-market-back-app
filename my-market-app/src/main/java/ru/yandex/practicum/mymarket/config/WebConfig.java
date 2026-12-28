package ru.yandex.practicum.mymarket.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import ru.yandex.practicum.mymarket.service.storage.FileStorageService;
import ru.yandex.practicum.mymarket.service.storage.LocalFileStorageService;

import java.nio.file.Paths;

@Configuration
public class WebConfig  implements WebMvcConfigurer {

    @Value("${app.storage.local.root}")
    private String storageRoot;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/item-img/**")
                .addResourceLocations("file:" + Paths.get(storageRoot)
                        .toAbsolutePath().normalize() + "/item-img/");
    }

    @Bean
    public FileStorageService itemImageFileStorageService(
            @Value("${app.storage.local.bucket.item-image}") String bucketDirName
    ) {
        return new LocalFileStorageService(storageRoot, bucketDirName);
    }
}