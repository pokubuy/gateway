package org.pokubuy.gateway.infrastructure.services;

import jakarta.annotation.Nullable;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.pokubuy.gateway.infrastructure.exceptions.HttpWebClientException;
import org.pokubuy.gateway.infrastructure.services.dto.common.PagedResponse;
import org.pokubuy.gateway.infrastructure.services.dto.orders.OrderResponse;
import org.pokubuy.gateway.infrastructure.services.utils.HttpWebClientUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public final class SellerOrderServiceWebClient {

    private final static String SERVICE_NAME = "pokubuy-backend/order-service";

    private final WebClient webClient;
    @Value("${clients.backend.url}")
    private String baseUrl;

    @PostConstruct
    public void init() {
        this.baseUrl = this.baseUrl + "/api/v1/seller/{sellerId}/orders";
    }

    public Mono<OrderResponse> accept(UUID sellerId, UUID orderId) {
        return webClient.post()
            .uri(baseUrl + "/{orderId}/accept", sellerId, orderId)
            .retrieve()
            .bodyToMono(OrderResponse.class)
            .onErrorMap(this::mapException);
    }

    public Mono<OrderResponse> dispute(UUID sellerId, UUID orderId) {
        return webClient.post()
            .uri(baseUrl + "/{orderId}/dispute", sellerId, orderId)
            .retrieve()
            .bodyToMono(OrderResponse.class)
            .onErrorMap(this::mapException);
    }

    public Mono<OrderResponse> complete(UUID sellerId, UUID orderId) {
        return webClient.post()
            .uri(baseUrl + "/{orderId}/complete", sellerId, orderId)
            .retrieve()
            .bodyToMono(OrderResponse.class)
            .onErrorMap(this::mapException);
    }

    public Mono<PagedResponse<OrderResponse>> getSellerOrders(
        UUID sellerId,
        @Nullable Integer page,
        @Nullable Integer size,
        @Nullable String sort
    ) {
        URI uri = UriComponentsBuilder.fromUriString(this.baseUrl)
            .queryParamIfPresent("page", Optional.ofNullable(page))
            .queryParamIfPresent("size", Optional.ofNullable(size))
            .queryParamIfPresent("sort", Optional.ofNullable(sort))
            .buildAndExpand(sellerId)
            .encode()
            .toUri();

        return webClient.get()
            .uri(uri)
            .retrieve()
            .bodyToMono(new ParameterizedTypeReference<PagedResponse<OrderResponse>>() {})
            .onErrorMap(this::mapException);
    }

    private HttpWebClientException mapException(Throwable ex) {
        return HttpWebClientUtils.mapException(SERVICE_NAME, ex);
    }
}
