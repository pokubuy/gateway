package org.pokubuy.gateway.infrastructure.exceptions;

public record BackendErrorResponse(
    String detail,
    int status,
    String title,
    String type
) {}
