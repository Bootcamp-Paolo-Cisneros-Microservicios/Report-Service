package com.bootcamp.report_service.client.transaction;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionClientTest {

    @Test
    void findByProductIdAndPeriod_sendsDatesInIsoFormat() {
        AtomicReference<URI> sentUri = new AtomicReference<>();
        WebClient webClient = WebClient.builder()
                .baseUrl("http://transaction-service")
                .exchangeFunction(request -> {
                    sentUri.set(request.url());
                    return Mono.just(ClientResponse.create(HttpStatus.OK)
                            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                            .body("[]")
                            .build());
                })
                .build();
        TransactionClient client = HttpServiceProxyFactory.builderFor(WebClientAdapter.create(webClient))
                .build()
                .createClient(TransactionClient.class);

        client.findByProductIdAndPeriod("product-1", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31))
                .test()
                .awaitDone(5, TimeUnit.SECONDS)
                .assertComplete();

        assertThat(sentUri.get().getPath()).isEqualTo("/transactions/product/product-1/period");
        assertThat(sentUri.get().getQuery()).isEqualTo("from=2026-12-01&to=2026-12-31");
    }
}
