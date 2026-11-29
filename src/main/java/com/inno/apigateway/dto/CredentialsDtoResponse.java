package com.inno.apigateway.dto;

import java.util.UUID;

public record CredentialsDtoResponse(
        UUID userId,
        String serviceAccessToken
) {}
