package ru;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
@Slf4j
public class TessDataInitializer {

    private Path tessDataDir;

    @PostConstruct
    public void init() {
        try {
            tessDataDir = Files.createTempDirectory("tessdata");
            tessDataDir.toFile().deleteOnExit();

            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:tessdata/*.traineddata");

            if (resources.length == 0) {
                throw new IllegalStateException("Не найдены .traineddata файлы в classpath:tessdata/");
            }

            for (Resource resource : resources) {
                String filename = resource.getFilename();
                if (filename != null) {
                    Path targetFile = tessDataDir.resolve(filename);
                    try (InputStream is = resource.getInputStream();
                         OutputStream os = Files.newOutputStream(targetFile)) {
                        is.transferTo(os);
                    }
                    targetFile.toFile().deleteOnExit();
                    log.info("Распакован: {}", targetFile);
                }
            }
            log.info("TessData инициализирован в: {}", tessDataDir);
        } catch (Exception e) {
            log.error("Ошибка инициализации TessData", e);
            throw new RuntimeException("Не удалось инициализировать TessData", e);
        }
    }

    public String getTessDataPath() {
        return tessDataDir.toAbsolutePath().toString();
    }
}