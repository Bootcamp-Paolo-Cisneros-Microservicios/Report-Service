package com.bootcamp.report_service.controller;

import com.bootcamp.report_service.dto.CardMovementsResponse;
import com.bootcamp.report_service.dto.ProductReportResponse;
import com.bootcamp.report_service.service.ReportService;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/products/{productId}")
    public Single<ProductReportResponse> generateProductReport(
            @PathVariable String productId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return reportService.generateProductReport(productId, from, to);
    }

    @GetMapping("/credits-cards/{creditCardId}/last-movements")
    public Single<CardMovementsResponse> getLastCreditCardMovements(@PathVariable String creditCardId) {
        return reportService.getLastCreditCardMovements(creditCardId);
    }

}
