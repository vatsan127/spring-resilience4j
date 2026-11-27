package com.github.spring_resilience4j;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class DemoController {

    private final SlowService slowService;
    private final Bulkhead bulkhead;

    public DemoController(SlowService slowService, BulkheadRegistry bulkheadRegistry) {
        this.slowService = slowService;
        this.bulkhead = bulkheadRegistry.bulkhead("slow");
    }

    @GetMapping("/slow/{requestId}")
    public String slow(@PathVariable String requestId) throws Throwable {
        log.info("requestId={} request received, available permits={}", requestId, bulkhead.getMetrics().getAvailableConcurrentCalls());
        try {
            String result = bulkhead.executeCheckedSupplier(slowService::slowCall);
            log.info("requestId={} request completed, result={}", requestId, result);
            return result;
        } catch (BulkheadFullException ex) {
            log.warn("requestId={} request rejected, bulkhead full", requestId);
            return "THROTTLED";
        }
    }
}
