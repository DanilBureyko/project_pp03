package stackover.auth.service.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;

@Schema(description = "DTO для запроса на вход (Login)")
public record LoginRequestDto(
        @Schema(description = "Email пользователя", example = "user@example.com")
        @Email
        @NotEmpty
        String email,
        @Schema(description = "Пароль пользователя", example = "secret123")
        @NotEmpty
        String password
) {}
