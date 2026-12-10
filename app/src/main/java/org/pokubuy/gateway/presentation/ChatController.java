package org.pokubuy.gateway.presentation;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.pokubuy.gateway.infrastructure.services.ChatServiceWebClient;
import org.pokubuy.gateway.infrastructure.services.dto.chat.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Locale;
import java.util.UUID;

import static org.pokubuy.gateway.presentation.utils.AuthUtils.extractUserId;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final ChatServiceWebClient webClient;

    @PostMapping("/support/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ChatTicket> openTicket(
        @AuthenticationPrincipal Jwt jwt,
        @Valid @RequestBody ChatOpenTicketRequest request
    ) {
        return webClient.openTicket(extractUserId(jwt), request);
    }

    @GetMapping("/support/tickets")
    public Flux<ChatTicket> tickets(
        @AuthenticationPrincipal Jwt jwt,
        @RequestParam(defaultValue = "50") int limit,
        @RequestParam(defaultValue = "0") int offset
    ) {
        return webClient.tickets(extractUserId(jwt), limit, offset);
    }

    @GetMapping("/support/tickets/{id}")
    public Mono<ChatTicket> ticket(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return webClient.ticket(extractUserId(jwt), id);
    }

    @GetMapping({"/chat/{channel:orders|tickets}/{id}/messages", "/{mode:admin}/chat/{channel:orders|tickets}/{id}/messages"})
    public Flux<ChatMessage> history(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable(required = false) @Nullable String mode,
        @PathVariable String channel,
        @PathVariable UUID id,
        @RequestParam(required = false) @Nullable Long after,
        @RequestParam(required = false) @Nullable Long before,
        @RequestParam(name = "q", required = false) @Nullable String query,
        @RequestParam(required = false) @Nullable Integer limit
    ) {
        return webClient.history(extractUserId(jwt), mode, channel(channel), id, after, before, query, limit);
    }

    @PostMapping({"/chat/{channel:orders|tickets}/{id}/messages", "/{mode:admin}/chat/{channel:orders|tickets}/{id}/messages"})
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ChatMessage> send(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable(required = false) @Nullable String mode,
        @PathVariable String channel,
        @PathVariable UUID id,
        @Valid @RequestBody ChatWriteMessageRequest request
    ) {
        return webClient.send(extractUserId(jwt), mode, channel(channel), id, request);
    }

    @GetMapping(
        value = {"/chat/{channel:orders|tickets}/{id}/events", "/{mode:admin}/chat/{channel:orders|tickets}/{id}/events"},
        produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<ServerSentEvent<ChatMessage>> stream(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable(required = false) @Nullable String mode,
        @PathVariable String channel,
        @PathVariable UUID id,
        @RequestParam(required = false) @Nullable Long after,
        @RequestHeader(name = "Last-Event-ID", required = false) @Nullable Long lastEventId
    ) {
        return webClient.stream(extractUserId(jwt), mode, channel(channel), id, after, lastEventId);
    }

    @PostMapping("/chat/orders/{id}/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ChatReport> report(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable UUID id,
        @Valid @RequestBody ChatReportRequest request
    ) {
        return webClient.report(extractUserId(jwt), id, request);
    }

    @GetMapping("/chat/blocks")
    public Flux<UUID> blocks(
        @AuthenticationPrincipal Jwt jwt,
        @RequestParam(required = false) @Nullable Integer limit,
        @RequestParam(required = false) @Nullable Integer offset
    ) {
        return webClient.blocks(extractUserId(jwt), limit, offset);
    }

    @PutMapping("/chat/blocks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> block(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return webClient.block(extractUserId(jwt), id);
    }

    @DeleteMapping("/chat/blocks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> unblock(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return webClient.unblock(extractUserId(jwt), id);
    }

    private static ChatChannel channel(String name) {
        return ChatChannel.valueOf(name.toUpperCase(Locale.ROOT));
    }
}
