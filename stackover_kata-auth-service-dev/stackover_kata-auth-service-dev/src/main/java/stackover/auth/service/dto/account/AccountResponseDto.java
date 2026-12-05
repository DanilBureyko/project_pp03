package stackover.auth.service.dto.account;

import io.swagger.v3.oas.annotations.media.Schema;
import stackover.auth.service.util.enums.RoleNameEnum;

import javax.validation.constraints.NotEmpty;

@Schema(description = "DTO для ответа с данными аккаунта (внутренний обмен)")
public record AccountResponseDto(
        @Schema(description = "ID аккаунта", example = "1")
        Long id,

        @Schema(description = "Email пользователя", example = "user@example.com")
        @NotEmpty
        String email,

        @Schema(description = "Роль пользователя", example = "USER")
        @NotEmpty
        RoleNameEnum role,

        @Schema(description = "Статус активности аккаунта", example = "true")
        boolean enabled
) {}
