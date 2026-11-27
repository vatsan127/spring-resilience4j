package com.github.spring_resilience4j;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Slf4j
@SpringBootApplication
public class SpringResilience4jApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(SpringResilience4jApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        RestClient restClient = RestClient.builder().baseUrl("http://localhost:8080").build();
        try (ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();) {
            log.info("submitting 5 requests");
            for (int i = 0; i < 5; i++) {
                int requestId = i + 1;
                executorService.submit(() -> {
                    log.info("requestId={} calling /slow", requestId);
                    String response = restClient.get().uri("/slow/{requestId}", requestId).accept(MediaType.APPLICATION_JSON).retrieve().body(String.class);
                    log.info("requestId={} response={}", requestId, response);
                });
            }
        }


    }
}
