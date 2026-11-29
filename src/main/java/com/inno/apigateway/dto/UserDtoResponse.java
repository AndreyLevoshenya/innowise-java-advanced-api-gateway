package com.inno.apigateway.dto;

import java.time.LocalDate;
import java.util.UUID;

public record UserDtoResponse(
        UUID id,
        String name,
        String surname,
        LocalDate birthDate,
        String email,
        Boolean active
) {}