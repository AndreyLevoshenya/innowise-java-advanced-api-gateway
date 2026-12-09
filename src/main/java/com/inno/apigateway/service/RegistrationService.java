package com.inno.apigateway.service;

import com.inno.apigateway.dto.CreateUserDtoRequest;
import com.inno.apigateway.dto.CredentialsDtoRequest;
import com.inno.apigateway.dto.CredentialsDtoResponse;
import com.inno.apigateway.dto.RegisterDtoRequest;
import com.inno.apigateway.dto.UserDtoResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class RegistrationService {

    private final WebClient authServiceClient;
    private final WebClient userServiceClient;

    public RegistrationService(
            WebClient authServiceClient,
            WebClient userServiceClient
    ) {
        this.authServiceClient = authServiceClient;
        this.userServiceClient = userServiceClient;
    }

    public Mono<UserDtoResponse> register(RegisterDtoRequest request) {

        CredentialsDtoRequest credentialsRequest =
                new CredentialsDtoRequest(
                        request.username(),
                        request.password(),
                        "api-gateway"
                );

        return authServiceClient.post()
                .uri("/internal/credentials")
                .bodyValue(credentialsRequest)
                .retrieve()
                .bodyToMono(CredentialsDtoResponse.class)

                .flatMap(credentials -> {

                    CreateUserDtoRequest userRequest =
                            new CreateUserDtoRequest(
                                    credentials.userId(),
                                    request.name(),
                                    request.surname(),
                                    request.birthDate(),
                                    request.email(),
                                    request.active()
                            );

                    return userServiceClient.post()
                            .uri("/internal/users")
                            .headers(headers -> headers.setBearerAuth(
                                    credentials.serviceAccessToken()
                            ))
                            .bodyValue(userRequest)
                            .retrieve()
                            .bodyToMono(UserDtoResponse.class)

                            .onErrorResume(userError ->
                                    rollbackCredentials(credentials)
                                            .then(Mono.error(userError))
                            );
                });
    }

    private Mono<Void> rollbackCredentials(
            CredentialsDtoResponse credentials
    ) {
        return authServiceClient.delete()
                .uri("/internal/credentials/{userId}",
                        credentials.userId())
                .headers(headers -> headers.setBearerAuth(
                        credentials.serviceAccessToken()
                ))
                .retrieve()
                .bodyToMono(Void.class);
    }
}