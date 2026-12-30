package com.gametop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Titik masuk aplikasi GameTop.
 * Arsitektur: Model - View (Thymeleaf) - Controller, ditambah lapisan Service dan DAO (JDBC murni).
 */
@SpringBootApplication
public class GameTopApplication {
    public static void main(String[] args) {
        SpringApplication.run(GameTopApplication.class, args);
    }
}
