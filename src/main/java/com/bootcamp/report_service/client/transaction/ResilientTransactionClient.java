package com.bootcamp.report_service.client.transaction;

import com.bootcamp.report_service.dto.response.TransactionResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@CircuitBreaker(name = "transaction-service")
@TimeLimiter(name = "transaction-service")
public class ResilientTransactionClient {

    private final TransactionClient transactionClient;

    public Single<List<TransactionResponse>> findByProductIdAndPeriod(String productId, LocalDate from, LocalDate to) {
        return transactionClient.findByProductIdAndPeriod(productId, from, to);
    }

    public Single<List<TransactionResponse>> findLatestByProductId(String productId) {
        return transactionClient.findLatestByProductId(productId);
    }
}
