package com.bootcamp.report_service.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        String id,
        String productId,
        String transactionType,
        BigDecimal amount,
        BigDecimal commission,
        String relatedAccountNumber,
        LocalDateTime localDateTime
) {
}
