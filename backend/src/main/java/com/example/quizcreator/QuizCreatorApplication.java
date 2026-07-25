package com.example.quizcreator;

import com.example.quizcreator.config.GeminiConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableConfigurationProperties(GeminiConfig.class)
@EnableRetry
public class QuizCreatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuizCreatorApplication.class, args);
    }
}
