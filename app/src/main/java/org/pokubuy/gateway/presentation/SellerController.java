package org.pokubuy.gateway.presentation;

import lombok.RequiredArgsConstructor;
import org.pokubuy.gateway.infrastructure.services.BackendWebClient;
import org.pokubuy.gateway.presentation.responses.GetSellerNameResponse;
import org.pokubuy.userservice.api.services.UserService;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

import static org.pokubuy.gateway.presentation.utils.AuthUtils.extractUserId;

@RestController
@RequestMapping("/sellers")
@RequiredArgsConstructor
public class SellerController {

    private final UserService userService;
    private final BackendWebClient webClient;

    @GetMapping("/{sellerId}/name")
    public Mono<GetSellerNameResponse> getSellerUsername(@PathVariable UUID sellerId) {
        return userService.getUser(sellerId)
            .map(seller -> new GetSellerNameResponse(sellerId, seller.username()));
    }

    @GetMapping("/me/balance")
    public Mono<ResponseEntity<JsonNode>> balance(@AuthenticationPrincipal Jwt jwt, ServerHttpRequest request) {
        UUID sellerId = extractUserId(jwt);
        return webClient.request(HttpMethod.GET, "/seller/" + sellerId + "/balance",
            request.getURI().getRawQuery(), sellerId, null, null);
    }
}
