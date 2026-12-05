package stackover.resource.service.rest.out;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import stackover.resource.service.dto.request.QuestionCreateRequestDto;
import stackover.resource.service.dto.responce.QuestionResponseDto;
import stackover.resource.service.service.auth.CurrentUserService;
import stackover.resource.service.service.dto.QuestionDtoService;


@Slf4j
@RestController
@RequestMapping("/api/user/question")
public class ResourceQuestionController {
    private final QuestionDtoService questionDtoService;
    private final CurrentUserService currentUserService;

    public ResourceQuestionController(
            QuestionDtoService questionDtoService,
            CurrentUserService currentUserService
    ) {
        this.questionDtoService = questionDtoService;
        this.currentUserService = currentUserService;
    }

    @Operation(
            summary = "Добавление нового вопроса",
            description = "Создание нового вопроса пользователем"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Вопрос успешно создан"),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса"),
            @ApiResponse(responseCode = "404", description = "Аккаунт не найден")
    })
    @PostMapping
    public ResponseEntity<QuestionResponseDto> addNewQuestion(
            @Valid @RequestBody QuestionCreateRequestDto questionCreateRequestDto
    ) {
        Long accountId = currentUserService.getCurrentUserId();

        return ResponseEntity.ok(
                questionDtoService.addNewQuestion(accountId, questionCreateRequestDto)
        );
    }

    @PostMapping("/create")
    public ResponseEntity<QuestionResponseDto> addNewQuestionWithTag(
            @RequestParam @Positive Long accountId,
            @Valid @RequestBody QuestionCreateRequestDto request
    ) {
        return ResponseEntity.ok(
                questionDtoService.addNewQuestionWithoutRole(accountId, request)
        );
    }

    @GetMapping("/{questionId}")
    @Operation(
            summary = "Получение вопроса по ID",
            description = "Возвращает полную информацию о вопросе и голос пользователя"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Вопрос успешно получен"),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры"),
            @ApiResponse(responseCode = "404", description = "Вопрос не найден")
    })
    public ResponseEntity<QuestionResponseDto> getQuestionById(
            @Parameter(description = "ID вопроса", required = true)
            @PathVariable @Positive Long questionId,

            @Parameter(description = "ID аккаунта", required = true)
            @RequestParam @Positive Long accountId
    ) {
        return ResponseEntity.ok(
                questionDtoService.getQuestionDtoById(questionId, accountId)
        );
    }

}
