package com.bootcamp.report_service.service;

import com.bootcamp.report_service.client.ResilientCreditClient;
import com.bootcamp.report_service.client.ResilientTransactionClient;
import com.bootcamp.report_service.dto.CardMovementsResponse;
import com.bootcamp.report_service.dto.ProductReportResponse;
import com.bootcamp.report_service.dto.TransactionResponse;
import com.bootcamp.report_service.exception.BusinessLogicException;
import com.bootcamp.report_service.exception.RemoteErrorMapper;
import com.bootcamp.report_service.model.CreditType;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ResilientCreditClient resilientCreditClient;
    private final ResilientTransactionClient resilientTransactionClient;

    @Override
    public Single<ProductReportResponse> generateProductReport(String productId, LocalDate from, LocalDate to){
        log.info("Generating report for product {} from {} to {}", productId, from, to);
        if (from.isAfter(to)) {
            return Single.error(new BusinessLogicException("'from' date must be before or equal to 'to' date"));
        }
        return resilientTransactionClient.findByProductIdAndPeriod(productId, from, to)
                .onErrorResumeNext(RemoteErrorMapper::map)
                .map(transactions -> buildProductReport(productId, from, to, transactions));
    }

    @Override
    public Single<CardMovementsResponse> getLastCreditCardMovements(String creditCardId){
        log.info("Getting las 10 movements of credit card {}", creditCardId);
        return resilientCreditClient.findById(creditCardId)
                .onErrorResumeNext(RemoteErrorMapper::map)
                .flatMap(credit -> credit.creditType() != CreditType.CREDIT_CARD
                    ? Single.<List<TransactionResponse>> error(new BusinessLogicException("Product is not a credit card"))
                        : resilientTransactionClient.findLatestByProductId(creditCardId)
                                .onErrorResumeNext(RemoteErrorMapper::map))
                .map(movements -> new CardMovementsResponse(creditCardId, CreditType.CREDIT_CARD, movements));
    }

    private ProductReportResponse buildProductReport(String productId, LocalDate from, LocalDate to, List<TransactionResponse> transactions) {
        Map<String, Long> transactionsByType = transactions.stream()
                .collect(Collectors.groupingBy(TransactionResponse::type, Collectors.counting()));

        Map<String, BigDecimal> amountByType = transactions.stream()
                .collect(Collectors.groupingBy(TransactionResponse::type, Collectors.reducing(BigDecimal.ZERO, TransactionResponse::amount, BigDecimal::add)));

        BigDecimal totalCommissions = transactions.stream()
                .map(TransactionResponse::commission)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ProductReportResponse(productId, from, to, transactions.size(), transactionsByType, amountByType, totalCommissions, transactions);
    }




}
