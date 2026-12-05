package stackover.auth.service.rest.out;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import stackover.auth.service.dto.profile.ProfilePostDto;
import stackover.auth.service.dto.request.LoginRequestDto;
import stackover.auth.service.dto.request.SignupRequestDto;
import stackover.auth.service.dto.response.AuthResponseDto;
import stackover.auth.service.dto.token.RefreshTokenResponseDto;
import stackover.auth.service.feign.ProfileServiceClient;
import stackover.auth.service.service.AuthService;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final AuthService authService;
    private final ProfileServiceClient profileServiceClient;

    public AuthRestController(AuthService authService, ProfileServiceClient profileServiceClient) {
        this.authService = authService;
        this.profileServiceClient = profileServiceClient;
    }

    @PostMapping("/signup")
    public ResponseEntity<Void> signup(@RequestBody SignupRequestDto request) {
        log.info("Начало регистрации пользователя с email: {}", request.email());

        Long accountId = authService.saveAccount(request);

        ProfilePostDto profileDto = new ProfilePostDto(
                accountId,
                request.email(),
                request.fullName(),
                request.city(),
                request.persistDateTime(),
                request.linkSite(),
                request.linkGitHub(),
                request.linkVk(),
                request.about(),
                request.imageLink(),
                request.nickname()
        );

        profileServiceClient.createProfileByPostDto(profileDto);

        log.info("Пользователь с email: {} успешно зарегистрирован и профиль создан", request.email());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@RequestBody LoginRequestDto request) {
        log.info("Попытка входа пользователя: {}", request.email());
        AuthResponseDto response = authService.authenticate(request);
        log.info("Успешный вход пользователя: {}. Выдан токен.", request.email());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshTokenResponseDto> refresh(@RequestBody String token) {
        log.info("Запрос на обновление токена");
        RefreshTokenResponseDto response = authService.refreshToken(token);
        log.info("Токен успешно обновлен");
        return ResponseEntity.ok(response);
    }
}
