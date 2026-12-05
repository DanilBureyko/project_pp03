package stackover.auth.service.dto.token;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO для ответа при обновлении токена")
public record RefreshTokenResponseDto(
        @Schema(description = "Новый Access Token", example = "eyJhbGciOiJIUzI1NiIs...")
        String accessToken,
        @Schema(description = "Refresh Token", example = "some_refresh_token_string")
        String refreshToken,
        @Schema(description = "Флаг блокировки аккаунта", example = "false")
        boolean blocked
) {}
