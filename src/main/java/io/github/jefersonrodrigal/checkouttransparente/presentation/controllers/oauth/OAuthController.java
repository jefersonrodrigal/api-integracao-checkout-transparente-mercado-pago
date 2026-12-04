package io.github.jefersonrodrigal.checkouttransparente.presentation.controllers.oauth;

import io.github.jefersonrodrigal.checkouttransparente.presentation.docs.ApiTags;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.auth.CreateOrRefreshTokenUseCase;
import io.github.jefersonrodrigal.checkouttransparente.presentation.mappers.OAuthDtoMapper;
import io.github.jefersonrodrigal.checkouttransparente.presentation.request.CreateAndRefreshTokenRequestDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.CreateAndRefreshTokenResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = ApiTags.AUTH)
@RestController
@RequestMapping("/api/v1")
public class OAuthController {

    private final CreateOrRefreshTokenUseCase createOrRefreshToken;

    public OAuthController(CreateOrRefreshTokenUseCase createOrRefreshToken) {
        this.createOrRefreshToken = createOrRefreshToken;
    }

    @Operation(summary = "Criar ou renovar Access Token",

            description = "Repassa ao POST /oauth/token do Mercado Pago. client_id, client_secret e grant_type vêm sempre no corpo. Use authorization_code (com code e redirect_uri) para criar o token, ou refresh_token para renovar.")

    @PostMapping("/auth")
    public ResponseEntity<CreateAndRefreshTokenResponseDTO> createToken(@RequestBody CreateAndRefreshTokenRequestDTO request) {
        var token = createOrRefreshToken.execute(OAuthDtoMapper.toCommand(request));
        return ResponseEntity.ok(OAuthDtoMapper.toResponse(token));
    }
}
