package com.bootcamp.report_service.config;

import com.bootcamp.report_service.client.credit.CreditClient;
import com.bootcamp.report_service.client.transaction.TransactionClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.HttpServiceGroup;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration
@ImportHttpServices(
        group = "transaction-service",
        types = TransactionClient.class,
        clientType = HttpServiceGroup.ClientType.WEB_CLIENT
)
@ImportHttpServices(
        group = "credit-service",
        types = CreditClient.class,
        clientType = HttpServiceGroup.ClientType.WEB_CLIENT
)
public class HttpClientConfig {
}
