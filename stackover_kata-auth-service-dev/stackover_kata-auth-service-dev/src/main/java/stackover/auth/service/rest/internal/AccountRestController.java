package stackover.auth.service.rest.internal;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import stackover.auth.service.dto.account.AccountResponseDto;
import stackover.auth.service.service.AccountService;
import stackover.auth.service.util.enums.RoleNameEnum;

@Slf4j
@RestController
@RequestMapping("/api/internal/account")
public class AccountRestController {

    private final AccountService accountService;

    public AccountRestController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponseDto> getAccountById(@PathVariable Long id) {
        log.info("Запрос данных аккаунта ID: {} для внутренней проверки", id);
        AccountResponseDto dto = accountService.getAccountById(id);
        log.info("Данные аккаунта ID: {} успешно получены", id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{id}/exists")
    public ResponseEntity<Boolean> checkExistByIdAndRole(
            @PathVariable Long id,
            @RequestParam RoleNameEnum role) {
        log.info("Проверка существования аккаунта ID: {} с ролью: {}", id, role);
        boolean exists = accountService.checkExistByIdAndRole(id, role);
        log.info("Результат проверки для ID: {} и роли {}: {}", id, role, exists);
        return ResponseEntity.ok(exists);
    }
}
