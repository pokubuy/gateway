package org.pokubuy.gateway.infrastructure.services;

import jakarta.annotation.Nullable;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.pokubuy.gateway.infrastructure.exceptions.HttpWebClientException;
import org.pokubuy.gateway.infrastructure.services.dto.chat.*;
import org.pokubuy.gateway.infrastructure.services.utils.HttpWebClientUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public final class ChatServiceWebClient {

    private final static String SERVICE_NAME = "pokubuy-backend/chat-service";

    private final WebClient webClient;
    @Value("${clients.backend.url}")
    private String baseUrl;

    @PostConstruct
    public void init() {
        this.baseUrl = this.baseUrl + "/api/v1";
    }

    public Mono<ChatTicket> openTicket(UUID actorId, ChatOpenTicketRequest request) {
        return webClient.post()
            .uri(baseUrl + "/support/tickets")
            .header(ChatActor.HEADER, actorId.toString())
            .bodyValue(request)
            .retrieve()
            .bodyToMono(ChatTicket.class)
            .onErrorMap(this::mapException);
    }

    public Flux<ChatTicket> tickets(UUID actorId, int limit, int offset) {
        URI uri = UriComponentsBuilder.fromUriString(baseUrl)
            .pathSegment("support", "tickets")
            .queryParam("limit", limit)
            .queryParam("offset", offset)
            .build()
            .encode()
            .toUri();

        return webClient.get()
            .uri(uri)
            .header(ChatActor.HEADER, actorId.toString())
            .retrieve()
            .bodyToFlux(ChatTicket.class)
            .onErrorMap(this::mapException);
    }

    public Mono<ChatTicket> ticket(UUID actorId, UUID id) {
        return webClient.get()
            .uri(baseUrl + "/support/tickets/{id}", id)
            .header(ChatActor.HEADER, actorId.toString())
            .retrieve()
            .bodyToMono(ChatTicket.class)
            .onErrorMap(this::mapException);
    }

    public Flux<ChatMessage> history(
        UUID actorId,
        @Nullable String mode,
        ChatChannel channel,
        UUID id,
        @Nullable Long after,
        @Nullable Long before,
        @Nullable String query,
        @Nullable Integer limit
    ) {
        var builder = UriComponentsBuilder.fromUriString(baseUrl);
        if (mode != null) {
            builder = builder.pathSegment(mode);
        }
        URI uri = builder
            .pathSegment("chat", channel.name().toLowerCase(Locale.ROOT), id.toString(), "messages")
            .queryParamIfPresent("after", Optional.ofNullable(after))
            .queryParamIfPresent("before", Optional.ofNullable(before))
            .queryParamIfPresent("q", Optional.ofNullable(query))
            .queryParamIfPresent("limit", Optional.ofNullable(limit))
            .build()
            .encode()
            .toUri();

        return webClient.get()
            .uri(uri)
            .header(ChatActor.HEADER, actorId.toString())
            .retrieve()
            .bodyToFlux(ChatMessage.class)
            .onErrorMap(this::mapException);
    }

    public Mono<ChatMessage> send(
        UUID actorId,
        @Nullable String mode,
        ChatChannel channel,
        UUID id,
        ChatWriteMessageRequest request
    ) {
        return webClient.post()
            .uri(baseUrl + ((mode != null) ? '/' + mode : "") + "/chat/{channel}/{id}/messages",
                channel.name().toLowerCase(Locale.ROOT), id
            )
            .header(ChatActor.HEADER, actorId.toString())
            .bodyValue(request)
            .retrieve()
            .bodyToMono(ChatMessage.class)
            .onErrorMap(this::mapException);
    }

    public Flux<ServerSentEvent<ChatMessage>> stream(
        UUID actorId,
        @Nullable String mode,
        ChatChannel channel,
        UUID id,
        @Nullable Long after,
        @Nullable Long lastEventId
    ) {
        var builder = UriComponentsBuilder.fromUriString(baseUrl);
        if (mode != null) {
            builder = builder.pathSegment(mode);
        }
        URI uri = builder.pathSegment("chat", channel.name().toLowerCase(Locale.ROOT), id.toString(), "events")
            .queryParamIfPresent("after", Optional.ofNullable(after))
            .build()
            .encode()
            .toUri();

        return webClient.get()
            .uri(uri)
            .header(ChatActor.HEADER, actorId.toString())
            .accept(MediaType.TEXT_EVENT_STREAM)
            .headers(headers -> {
                if (lastEventId != null) {
                    headers.set("Last-Event-ID", lastEventId.toString());
                }
            })
            .retrieve()
            .bodyToFlux(new ParameterizedTypeReference<ServerSentEvent<ChatMessage>>() {})
            .onErrorMap(this::mapException);
    }

    public Mono<ChatReport> report(UUID actorId, UUID id, ChatReportRequest request) {
        return webClient.post()
            .uri(baseUrl + "/chat/orders/{id}/reports", id)
            .header(ChatActor.HEADER, actorId.toString())
            .bodyValue(request)
            .retrieve()
            .bodyToMono(ChatReport.class)
            .onErrorMap(this::mapException);
    }

    public Flux<UUID> blocks(
        UUID actorId,
        @Nullable Integer limit,
        @Nullable Integer offset
    ) {
        URI uri = UriComponentsBuilder.fromUriString(baseUrl)
            .pathSegment("chat", "blocks")
            .queryParamIfPresent("limit", Optional.ofNullable(limit))
            .queryParamIfPresent("offset", Optional.ofNullable(offset))
            .build()
            .encode()
            .toUri();

        return webClient.get()
            .uri(uri)
            .header(ChatActor.HEADER, actorId.toString())
            .retrieve()
            .bodyToFlux(UUID.class)
            .onErrorMap(this::mapException);
    }

    public Mono<Void> block(UUID actorId, UUID id) {
        return webClient.put()
            .uri(baseUrl + "/chat/blocks/{id}", id)
            .header(ChatActor.HEADER, actorId.toString())
            .retrieve()
            .toBodilessEntity()
            .onErrorMap(this::mapException)
            .then();
    }

    public Mono<Void> unblock(UUID actorId, UUID id) {
        return webClient.delete()
            .uri(baseUrl + "/chat/blocks/{id}", id)
            .header(ChatActor.HEADER, actorId.toString())
            .retrieve()
            .toBodilessEntity()
            .onErrorMap(this::mapException)
            .then();
    }

    private HttpWebClientException mapException(Throwable ex) {
        return HttpWebClientUtils.mapException(SERVICE_NAME, ex);
    }
}
