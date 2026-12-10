package org.pokubuy.gateway.infrastructure.exceptions;

import lombok.Getter;
import org.jspecify.annotations.Nullable;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.WebClientResponseException;

public final class HttpWebClientException extends RuntimeException {

    @Getter
    private final String serviceName;

    @Getter
    private final @Nullable HttpStatusCode statusCode;

    @Getter
    private final @Nullable String detail;

    public HttpWebClientException(String serviceName, Throwable cause) {
        super(cause);
        this.serviceName = serviceName;
        if (cause instanceof WebClientResponseException ex) {
            statusCode = ex.getStatusCode();
            detail = responseDetail(ex);
        } else {
            statusCode = null;
            detail = null;
        }
    }

    private static @Nullable String responseDetail(WebClientResponseException ex) {
        try {
            var response = ex.getResponseBodyAs(BackendErrorResponse.class);
            return response == null ? null : response.detail();
        } catch (IllegalStateException | DecodingException ignored) {
            return null;
        }
    }
}
