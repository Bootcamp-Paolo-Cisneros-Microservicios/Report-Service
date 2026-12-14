package com.bootcamp.report_service.dto.response;

import com.bootcamp.report_service.model.enums.CreditType;

public record CreditResponse(String id, CreditType creditType) {
}
