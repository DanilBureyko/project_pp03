package stackover.resource.service.rest.out;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import stackover.resource.service.dto.responce.AnswerResponseDto;
import stackover.resource.service.dto.AnswerDtoService;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/user/question/{questionId}/answer")
@RequiredArgsConstructor
@Tag(name = "Answer API", description = "API для работы с ответами на вопросы")
public class ResourceAnswerController {

    private final AnswerDtoService answerDtoService;

    @Operation(
            summary = "Получить список ответов по ID вопроса",
            description = "Возвращает список DTO ответов для указанного вопроса. " +
                    "Проверка аккаунта и обогащение данных выполняются в сервисном слое."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список ответов успешно получен"),
            @ApiResponse(responseCode = "204", description = "Ответы не найдены"),
            @ApiResponse(responseCode = "400", description = "Некорректный accountId"),
            @ApiResponse(responseCode = "404", description = "Вопрос или аккаунт не найден"),
            @ApiResponse(responseCode = "503", description = "Зависимый сервис недоступен"),
    })
    @GetMapping
    public ResponseEntity<List<AnswerResponseDto>> getAllAnswers(
            @PathVariable @Parameter(description = "ID вопроса", example = "1") Long questionId,
            @RequestParam @Positive @Parameter(description = "ID аккаунта", example = "1") Long accountId
    ) {

        return answerDtoService.getAnswersByQuestionId(questionId, accountId)
                .map(answers -> {
                    log.info("Успешно получено {} ответов для вопроса id={}", answers.size(), questionId);
                    return ResponseEntity.ok(answers);
                })
                .orElseGet(() -> {
                    log.info("Ответы для вопроса id={} не найдены", questionId);
                    return ResponseEntity.noContent().build();
                });
    }
}