package ru.service;

import net.sourceforge.tess4j.TesseractException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface OcrService {
    String performOcr(MultipartFile image) throws IOException, TesseractException;
}
