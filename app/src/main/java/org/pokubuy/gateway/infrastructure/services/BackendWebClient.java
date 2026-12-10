package org.pokubuy.gateway.infrastructure.services;

import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.pokubuy.gateway.infrastructure.services.dto.chat.ChatActor;
import org.pokubuy.gateway.infrastructure.services.utils.HttpWebClientUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;

import java.net.URI;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public final class BackendWebClient {

    private static final String SERVICE_NAME = "pokubuy-backend";

    private final WebClient webClient;
    @Value("${clients.backend.url}")
    private String baseUrl;

    public Mono<ResponseEntity<JsonNode>> request(
        HttpMethod method,
        String path,
        @Nullable String query,
        UUID actorId,
        @Nullable String idempotencyKey,
        @Nullable JsonNode body
    ) {
        var uri = URI.create(baseUrl + "/api/v1" + path + (query == null ? "" : "?" + query));
        var request = webClient.method(method)
            .uri(uri)
            .header(ChatActor.HEADER, actorId.toString());
        if (idempotencyKey != null) {
            request.header("Idempotency-Key", idempotencyKey);
        }
        return (body == null ? request : request.bodyValue(body))
            .retrieve()
            .toEntity(JsonNode.class)
            .map(response -> ResponseEntity.status(response.getStatusCode()).body(response.getBody()))
            .onErrorMap(ex -> HttpWebClientUtils.mapException(SERVICE_NAME, ex));
    }
}
