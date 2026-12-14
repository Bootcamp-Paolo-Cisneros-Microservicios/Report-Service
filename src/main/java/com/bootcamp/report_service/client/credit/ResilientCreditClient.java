package com.bootcamp.report_service.client.credit;

import com.bootcamp.report_service.dto.response.CreditResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import io.reactivex.rxjava3.core.Single;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
@CircuitBreaker(name = "credit-service")
@TimeLimiter(name = "credit-service")
public class ResilientCreditClient {

    private final CreditClient creditClient;

    public Single<CreditResponse> findById(String id) {
        return creditClient.findById(id);
    }
}
