package stackover.resource.service.dto.responce;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "DTO для представления тега пользователя")
public record TagResponseDto(
        @Schema(description = "id тэга", example = "1",accessMode = Schema.AccessMode.READ_ONLY)
        Long id,

        @NotBlank(message = "Название тега не должно быть пустым")
        @Schema(description = "название тэга", example = "java", requiredMode = Schema.RequiredMode.REQUIRED )
        String name,

        @Schema(description = "описание тэга", example = "Язык программирования Java", accessMode = Schema.AccessMode.READ_ONLY)
        String description
) {}
