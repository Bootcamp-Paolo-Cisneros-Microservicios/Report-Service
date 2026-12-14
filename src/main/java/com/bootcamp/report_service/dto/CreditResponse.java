package com.bootcamp.report_service.dto;

import com.bootcamp.report_service.model.CreditType;

public record CreditResponse(String id, CreditType creditType) {
}
