package stackover.auth.service.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO для ответа после успешной аутентификации")
public record AuthResponseDto(
        @Schema(description = "ID аккаунта", example = "1")
        Long accountId,
        @Schema(description = "Email пользователя", example = "user@example.com")
        String email,
        @Schema(description = "JWT Access Token", example = "eyJhbGciOiJIUzI1NiIs...")
        String accessToken,
        @Schema(description = "Время жизни токена в секундах", example = "3600")
        Long expiresIn
) {}
