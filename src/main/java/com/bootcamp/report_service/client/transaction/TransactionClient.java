package com.bootcamp.report_service.client.transaction;

import com.bootcamp.report_service.dto.response.TransactionResponse;
import io.reactivex.rxjava3.core.Single;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.time.LocalDate;
import java.util.List;

@HttpExchange("/transactions")
public interface TransactionClient {

    @GetExchange("/product/{productId}/period")
    Single<List<TransactionResponse>> findByProductIdAndPeriod(
            @PathVariable String productId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to);

    @GetExchange("/product/{productId}/latest")
    Single<List<TransactionResponse>> findLatestByProductId(@PathVariable String productId);
}
