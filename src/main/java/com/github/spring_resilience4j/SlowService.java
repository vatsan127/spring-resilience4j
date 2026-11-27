package com.github.spring_resilience4j;

import org.springframework.stereotype.Service;

@Service
public class SlowService {

    public String slowCall() throws InterruptedException {
        Thread.sleep(2000);
        return "done by " + Thread.currentThread().getName();
    }
}
