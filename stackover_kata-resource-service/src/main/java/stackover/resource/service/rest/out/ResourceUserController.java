package stackover.resource.service.rest.out;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import stackover.resource.service.dto.responce.UserResponseDto;
import stackover.resource.service.service.dto.UserDtoService;

@Controller
@RequestMapping("/api/user")
@Tag(name = "User Resource", description = "API для получения данных пользователя. " +
        "Reputation и Votes агрегируются из внутренних таблиц. " +
        "Email запрашивается у сервиса 'auth-service'.")
@Slf4j
public class ResourceUserController {

    private final UserDtoService userDtoService;

    public ResourceUserController(UserDtoService userDtoService) {
        this.userDtoService = userDtoService;
    }

    @GetMapping("/{userId}")
    @Operation(
            summary = "Получить данные пользователя по ID",
            description = "Возвращает профиль пользователя. Если пользователь не найден в локальной БД, " +
                    "сервис выбрасывает AccountExistException, который конвертируется в HTTP 404.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Успешный ответ с данными пользователя."),
                    @ApiResponse(responseCode = "404", description = "Пользователь не найден (AccountExistException).")
            }
    )
    public ResponseEntity<UserResponseDto> getUserDtoByUserId(
            @Parameter(description = "ID пользователя", required = true, example = "101")
            @PathVariable Long userId
    ) {
        log.info("HTTP GET запрос на /api/user/{}", userId);

        UserResponseDto userDto = userDtoService.getUserDtoByUserId(userId);

        return ResponseEntity.ok(userDto);
    }
}

