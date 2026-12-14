package com.bootcamp.report_service.client;

import com.bootcamp.report_service.dto.TransactionResponse;
import io.reactivex.rxjava3.core.Single;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.time.LocalDate;
import java.util.List;

@HttpExchange("/transactions")
public interface TransactionClient {

    @GetExchange("/products/{productId}/period")
    Single<List<TransactionResponse>> findByProductIdAndPeriod(@PathVariable String productId, @RequestParam LocalDate from, @RequestParam LocalDate to);

    @GetExchange("/products/{productId}/latest")
    Single<List<TransactionResponse>> findLatestByProductId(@PathVariable String productId);
}
