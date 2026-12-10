package org.pokubuy.gateway.presentation;

import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.pokubuy.gateway.infrastructure.services.BackendWebClient;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;

import static org.pokubuy.gateway.presentation.utils.AuthUtils.extractUserId;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final BackendWebClient webClient;

    @GetMapping({
        "/categories", "/listings", "/orders", "/payments", "/tickets", "/audit",
        "/tickets/{id:[0-9a-fA-F-]+}/report", "/sellers/{id:[0-9a-fA-F-]+}/balance"
    })
    public Mono<ResponseEntity<JsonNode>> get(@AuthenticationPrincipal Jwt jwt, ServerHttpRequest request) {
        return forward(jwt, request, null, null);
    }

    @PostMapping(
        {"/categories", "/listings/{id:[0-9a-fA-F-]+}/moderation", "/tickets", "/sellers/{id:[0-9a-fA-F-]+}/balance"}
    )
    public Mono<ResponseEntity<JsonNode>> create(
        @AuthenticationPrincipal Jwt jwt,
        ServerHttpRequest request,
        @RequestHeader(name = "Idempotency-Key", required = false) @Nullable String idempotencyKey,
        @RequestBody JsonNode body
    ) {
        return forward(jwt, request, idempotencyKey, body);
    }

    @PutMapping({"/categories/{id:[0-9a-fA-F-]+}", "/tickets/{id:[0-9a-fA-F-]+}/status"})
    public Mono<ResponseEntity<JsonNode>> update(
        @AuthenticationPrincipal Jwt jwt,
        ServerHttpRequest request,
        @RequestBody JsonNode body
    ) {
        return forward(jwt, request, null, body);
    }

    @PostMapping("/orders/{id:[0-9a-fA-F-]+}/refund")
    public Mono<ResponseEntity<JsonNode>> refund(@AuthenticationPrincipal Jwt jwt, ServerHttpRequest request) {
        return forward(jwt, request, null, null);
    }

    private Mono<ResponseEntity<JsonNode>> forward(
        Jwt jwt,
        ServerHttpRequest request,
        @Nullable String idempotencyKey,
        @Nullable JsonNode body
    ) {
        return webClient.request(request.getMethod(), request.getURI().getRawPath(),
            request.getURI().getRawQuery(), extractUserId(jwt), idempotencyKey, body);
    }
}
