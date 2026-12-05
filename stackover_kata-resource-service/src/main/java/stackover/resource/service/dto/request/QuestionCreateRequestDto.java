package stackover.resource.service.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import stackover.resource.service.dto.responce.TagResponseDto;

import java.util.List;

public record QuestionCreateRequestDto(
        @Schema(description = "Заголовок вопроса", example = "Как работает Spring Boot?")
        @NotBlank(message = "Заголовок вопроса не должен быть пустым")
        String title,

        @Schema(
                description = "Описание вопроса",
                example = "Хочу разобраться в принципах работы Spring Boot."
        )
        @NotBlank(message = "Описание вопроса не должно быть пустым")
        String description,

        @Schema(description = "Список тегов вопроса")
        @NotEmpty(message = "Необходимо указать хотя бы один тег")
        List<@Valid TagResponseDto> tags
) {
}
