package com.bootcamp.report_service.exception.handler;

import com.bootcamp.report_service.dto.response.ErrorResponse;
import com.bootcamp.report_service.exception.custom.BusinessLogicException;
import io.reactivex.rxjava3.core.Single;
import org.springframework.web.reactive.function.client.WebClientResponseException;


public final class RemoteErrorMapper {

    private RemoteErrorMapper() {

    }

    public static<T> Single<T> map(Throwable error) {
        if (error instanceof WebClientResponseException ex && ex.getStatusCode().is4xxClientError()) {
            ErrorResponse remoteError = ex.getResponseBodyAs(ErrorResponse.class);
            String message = remoteError != null ? remoteError.message() : ex.getMessage();
            return Single.error(new BusinessLogicException(message));
        }
        return Single.error(error);
    }
}
