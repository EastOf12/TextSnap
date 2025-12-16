package ru;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class OcrApp {
    public static void main(String[] args) {
        log.info("OcrApp started");
        SpringApplication.run(OcrApp.class, args);
    }
}