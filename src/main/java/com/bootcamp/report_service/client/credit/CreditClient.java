package com.bootcamp.report_service.client.credit;

import com.bootcamp.report_service.dto.response.CreditResponse;
import io.reactivex.rxjava3.core.Single;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange("/credits")
public interface CreditClient {

    @GetExchange("/{id}")
    Single<CreditResponse> findById(@PathVariable String id);
}
