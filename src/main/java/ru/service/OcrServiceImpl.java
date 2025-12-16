package ru.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.ITessAPI;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.TessDataInitializer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class OcrServiceImpl implements OcrService {

    private final TessDataInitializer tessDataInitializer;

    @Value("${ocr.language:eng+rus}")
    private String defaultLanguage;

    @Value("#{'${ocr.supported-extensions:.jpg,.jpeg,.png,.bmp,.tiff,.tif}'.split(',')}")
    private Set<String> supportedExtensions;

    @Value("${ocr.max-file-size:10485760}") // 10 МБ
    private long maxFileSize;

    @Override
    public String performOcr(MultipartFile image) throws IOException, TesseractException {
        validateFile(image);
        Path tempFile = Files.createTempFile("ocr_", ".png"); // всегда PNG после обработки

        try (InputStream is = image.getInputStream()) {
            BufferedImage originalImage = ImageIO.read(is);
            if (originalImage == null) {
                throw new IllegalArgumentException("Невозможно прочитать изображение");
            }

            // Предобработка: бинаризация
            BufferedImage binaryImage = preprocessImage(originalImage);

            // Сохраняем как PNG (лучше для OCR)
            ImageIO.write(binaryImage, "png", tempFile.toFile());

            // Запуск Tesseract
            ITesseract tesseract = new Tesseract();
            tesseract.setDatapath(tessDataInitializer.getTessDataPath());
            tesseract.setLanguage(defaultLanguage);
            tesseract.setPageSegMode(ITessAPI.TessPageSegMode.PSM_SINGLE_BLOCK);

            log.info("Запуск OCR (PSM=6) для языка: {}", defaultLanguage);
            return tesseract.doOCR(tempFile.toFile());
        } finally {
            try {
                Files.deleteIfExists(tempFile);
            } catch (IOException ex) {
                log.warn("Не удалось удалить временный файл: {}", tempFile, ex);
            }
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Изображение не загружено");
        }
        if (file.getSize() > maxFileSize) {
            long maxSizeMb = maxFileSize / (1024 * 1024);
            throw new IllegalArgumentException(
                    "Размер файла превышает допустимый лимит: " + maxSizeMb + " МБ"
            );
        }

        String name = file.getOriginalFilename();
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Невозможно определить формат: имя файла не указано");
        }

        int dotIndex = name.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == name.length() - 1) {
            throw new IllegalArgumentException("Неподдерживаемый формат файла: отсутствует расширение");
        }

        String ext = name.substring(dotIndex).toLowerCase();
        if (!supportedExtensions.contains(ext)) {
            String supported = String.join(", ", supportedExtensions);
            throw new IllegalArgumentException(
                    "Неподдерживаемый формат файла: " + ext + ". Поддерживаются: " + supported
            );
        }
    }

    /**
     * Простая предобработка изображения для улучшения точности OCR:
     * - Преобразование в чёрно-белый режим (бинаризация)
     */
    private BufferedImage preprocessImage(BufferedImage original) {
        // Создаём ч/б изображение (1 бит на пиксель)
        BufferedImage binary = new BufferedImage(
                original.getWidth(),
                original.getHeight(),
                BufferedImage.TYPE_BYTE_BINARY
        );
        binary.getGraphics().drawImage(original, 0, 0, null);
        return binary;
    }
}