package com.bootcamp.report_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        String id,
        String productId,
        String type,
        BigDecimal amount,
        BigDecimal commission,
        String relatedAccountNumber,
        LocalDateTime localDateTime
) {
}
