package com.inno.apigateway.dto;

public record CredentialsDtoRequest(
        String username,
        String password,
        String subject
) {}
