package com.bootcamp.report_service.service.impl;

import com.bootcamp.report_service.client.credit.ResilientCreditClient;
import com.bootcamp.report_service.client.transaction.ResilientTransactionClient;
import com.bootcamp.report_service.dto.response.CardMovementsResponse;
import com.bootcamp.report_service.dto.response.CreditResponse;
import com.bootcamp.report_service.dto.response.ProductReportResponse;
import com.bootcamp.report_service.dto.response.TransactionResponse;
import com.bootcamp.report_service.exception.custom.BusinessLogicException;
import com.bootcamp.report_service.dto.response.ErrorResponse;
import com.bootcamp.report_service.model.enums.CreditType;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.functions.Predicate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    private static final String PRODUCT_ID = "acc-1";
    private static final String CARD_ID = "card-1";
    private static final LocalDate FROM = LocalDate.of(2026, 11, 1);
    private static final LocalDate TO = LocalDate.of(2026, 11, 30);
    private static final LocalDateTime MOMENT = LocalDateTime.of(2026, 11, 15, 10, 30);

    @Mock
    private ResilientCreditClient resilientCreditClient;

    @Mock
    private ResilientTransactionClient resilientTransactionClient;

    @InjectMocks
    private ReportServiceImpl reportService;

    @Test
    void generateProductReport_groupsTransactionsByTypeAndAddsUpAmountsAndCommissions() {
        List<TransactionResponse> transactions = List.of(
                transaction("tx-1", "DEPOSIT", "100.00", "0.00"),
                transaction("tx-2", "DEPOSIT", "50.00", "1.50"),
                transaction("tx-3", "WITHDRAWAL", "30.00", null));
        when(resilientTransactionClient.findByProductIdAndPeriod(PRODUCT_ID, FROM, TO))
                .thenReturn(Single.just(transactions));

        reportService.generateProductReport(PRODUCT_ID, FROM, TO)
                .test()
                .assertNoErrors()
                .assertComplete()
                .assertValue(new ProductReportResponse(
                        PRODUCT_ID,
                        FROM,
                        TO,
                        3,
                        Map.of("DEPOSIT", 2L, "WITHDRAWAL", 1L),
                        Map.of("DEPOSIT", new BigDecimal("150.00"), "WITHDRAWAL", new BigDecimal("30.00")),
                        new BigDecimal("1.50"),
                        transactions));
    }

    @Test
    void generateProductReport_forSingleDayWithoutTransactions_returnsEmptyReport() {
        when(resilientTransactionClient.findByProductIdAndPeriod(PRODUCT_ID, FROM, FROM))
                .thenReturn(Single.just(List.of()));

        reportService.generateProductReport(PRODUCT_ID, FROM, FROM)
                .test()
                .assertNoErrors()
                .assertComplete()
                .assertValue(new ProductReportResponse(
                        PRODUCT_ID, FROM, FROM, 0, Map.of(), Map.of(), BigDecimal.ZERO, List.of()));
    }

    @Test
    void generateProductReport_whenFromIsAfterTo_failsWithBusinessLogicException() {
        reportService.generateProductReport(PRODUCT_ID, TO, FROM)
                .test()
                .assertError(businessError("'from' date must be before or equal to 'to' date"));

        verifyNoInteractions(resilientTransactionClient, resilientCreditClient);
    }

    @Test
    void generateProductReport_whenTransactionServiceRejectsRequest_failsWithRemoteErrorMessage() {
        when(resilientTransactionClient.findByProductIdAndPeriod(PRODUCT_ID, FROM, TO))
                .thenReturn(Single.error(remoteError(400, "Invalid period")));

        reportService.generateProductReport(PRODUCT_ID, FROM, TO)
                .test()
                .assertError(businessError("Invalid period"));
    }

    @Test
    void generateProductReport_whenTransactionServiceFails_propagatesOriginalError() {
        WebClientResponseException serverError = remoteError(503, "Service unavailable");
        when(resilientTransactionClient.findByProductIdAndPeriod(PRODUCT_ID, FROM, TO))
                .thenReturn(Single.error(serverError));

        reportService.generateProductReport(PRODUCT_ID, FROM, TO)
                .test()
                .assertError(serverError);
    }

    @Test
    void getLastCreditCardMovements_forCreditCard_returnsItsLatestMovements() {
        List<TransactionResponse> movements = List.of(
                transaction("tx-2", "CARD_CHARGE", "80.00", "0.00"),
                transaction("tx-1", "CREDIT_PAYMENT", "50.00", "0.00"));
        when(resilientCreditClient.findById(CARD_ID))
                .thenReturn(Single.just(new CreditResponse(CARD_ID, CreditType.CREDIT_CARD)));
        when(resilientTransactionClient.findLatestByProductId(CARD_ID)).thenReturn(Single.just(movements));

        reportService.getLastCreditCardMovements(CARD_ID)
                .test()
                .assertNoErrors()
                .assertComplete()
                .assertValue(new CardMovementsResponse(CARD_ID, CreditType.CREDIT_CARD, movements));
    }

    @Test
    void getLastCreditCardMovements_whenProductIsNotACreditCard_failsWithBusinessLogicException() {
        when(resilientCreditClient.findById(CARD_ID))
                .thenReturn(Single.just(new CreditResponse(CARD_ID, CreditType.LOAN)));

        reportService.getLastCreditCardMovements(CARD_ID)
                .test()
                .assertError(businessError("Product is not a credit card"));

        verifyNoInteractions(resilientTransactionClient);
    }

    @Test
    void getLastCreditCardMovements_whenCreditDoesNotExist_failsWithBusinessLogicException() {
        when(resilientCreditClient.findById(CARD_ID))
                .thenReturn(Single.error(remoteError(404, "Credit not found")));

        reportService.getLastCreditCardMovements(CARD_ID)
                .test()
                .assertError(businessError("Credit not found"));

        verifyNoInteractions(resilientTransactionClient);
    }

    @Test
    void getLastCreditCardMovements_whenTransactionServiceFails_propagatesOriginalError() {
        RuntimeException failure = new RuntimeException("Transaction service unavailable");
        when(resilientCreditClient.findById(CARD_ID))
                .thenReturn(Single.just(new CreditResponse(CARD_ID, CreditType.CREDIT_CARD)));
        when(resilientTransactionClient.findLatestByProductId(CARD_ID)).thenReturn(Single.error(failure));

        reportService.getLastCreditCardMovements(CARD_ID)
                .test()
                .assertError(failure);
    }

    private static TransactionResponse transaction(String id, String type, String amount, String commission) {
        return new TransactionResponse(id, PRODUCT_ID, type, new BigDecimal(amount),
                commission == null ? null : new BigDecimal(commission), null, MOMENT);
    }

    private static Predicate<Throwable> businessError(String message) {
        return error -> error instanceof BusinessLogicException && message.equals(error.getMessage());
    }

    private static WebClientResponseException remoteError(int status, String remoteMessage) {
        WebClientResponseException exception = WebClientResponseException.create(
                HttpStatusCode.valueOf(status), "Remote error", new HttpHeaders(), new byte[0],
                StandardCharsets.UTF_8, null);
        exception.setBodyDecodeFunction(type -> new ErrorResponse(status, remoteMessage, LocalDateTime.now()));
        return exception;
    }
}
