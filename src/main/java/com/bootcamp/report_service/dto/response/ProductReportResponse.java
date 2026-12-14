package com.bootcamp.report_service.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record ProductReportResponse(
        String productId,
        LocalDate from,
        LocalDate to,
        int totalTransactions,
        Map<String, Long> transactionsByType,
        Map<String, BigDecimal> amountByType,
        BigDecimal totalComissions,
        List<TransactionResponse> transactions
) {
}
