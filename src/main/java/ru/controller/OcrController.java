package ru.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.service.OcrService;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ocr")
@Slf4j
public class OcrController {

    private final OcrService ocrService;

    @PostMapping("/extract-text")
    public ResponseEntity<String> extractText(@RequestParam("image") MultipartFile image) {
        try {
            String result = ocrService.performOcr(image);
            log.info("OCR успешно завершён, возвращён текст длиной {} символов", result.length());
            return ResponseEntity.ok(result.trim());
        } catch (IllegalArgumentException e) {
            log.warn("Ошибка валидации: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IOException e) {
            log.error("Ошибка ввода-вывода", e);
            return ResponseEntity.status(500).body("Ошибка ввода-вывода: " + e.getMessage());
        } catch (TesseractException e) {
            log.error("Ошибка OCR", e);
            return ResponseEntity.status(500).body("Ошибка OCR: " + e.getMessage());
        }
    }
}
