package com.bootcamp.report_service.service.interfaces;

import com.bootcamp.report_service.dto.response.CardMovementsResponse;
import com.bootcamp.report_service.dto.response.ProductReportResponse;
import io.reactivex.rxjava3.core.Single;

import java.time.LocalDate;

public interface ReportService {
    Single<ProductReportResponse> generateProductReport(String productId, LocalDate from, LocalDate to);

    Single<CardMovementsResponse> getLastCreditCardMovements(String creditCardId);
}
