package com.bootcamp.report_service.exception.handler;

import com.bootcamp.report_service.dto.response.ErrorResponse;
import com.bootcamp.report_service.exception.custom.BusinessLogicException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.concurrent.TimeoutException;

class RemoteErrorMapperTest {

    @Test
    void map_whenClientErrorHasErrorBody_returnsBusinessLogicExceptionWithRemoteMessage() {
        WebClientResponseException notFound = responseError(404);
        notFound.setBodyDecodeFunction(type -> new ErrorResponse(404, "Credit not found", LocalDateTime.now()));

        RemoteErrorMapper.map(notFound)
                .test()
                .assertNoValues()
                .assertError(error -> error instanceof BusinessLogicException
                        && "Credit not found".equals(error.getMessage()));
    }

    @Test
    void map_whenClientErrorHasNoErrorBody_returnsBusinessLogicExceptionWithExceptionMessage() {
        WebClientResponseException badRequest = responseError(400);
        badRequest.setBodyDecodeFunction(type -> null);

        RemoteErrorMapper.map(badRequest)
                .test()
                .assertNoValues()
                .assertError(error -> error instanceof BusinessLogicException
                        && badRequest.getMessage().equals(error.getMessage()));
    }

    @Test
    void map_whenServerError_propagatesOriginalError() {
        WebClientResponseException serverError = responseError(503);

        RemoteErrorMapper.map(serverError)
                .test()
                .assertNoValues()
                .assertError(serverError);
    }

    @Test
    void map_whenErrorIsNotAnHttpResponseError_propagatesOriginalError() {
        TimeoutException timeout = new TimeoutException("Remote call timed out");

        RemoteErrorMapper.map(timeout)
                .test()
                .assertNoValues()
                .assertError(timeout);
    }

    private static WebClientResponseException responseError(int status) {
        return WebClientResponseException.create(
                HttpStatusCode.valueOf(status), "Remote error", new HttpHeaders(), new byte[0],
                StandardCharsets.UTF_8, null);
    }
}
