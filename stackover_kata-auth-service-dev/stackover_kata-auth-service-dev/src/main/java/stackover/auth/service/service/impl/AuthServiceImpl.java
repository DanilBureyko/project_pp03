package stackover.auth.service.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import stackover.auth.service.dto.request.LoginRequestDto;
import stackover.auth.service.dto.request.SignupRequestDto;
import stackover.auth.service.dto.response.AuthResponseDto;
import stackover.auth.service.dto.token.RefreshTokenResponseDto;
import stackover.auth.service.exception.AccountNotAvailableException;
import stackover.auth.service.exception.AccountExistException;
import stackover.auth.service.model.Account;
import stackover.auth.service.model.RefreshToken;
import stackover.auth.service.model.Role;
import stackover.auth.service.repository.RoleRepository;
import stackover.auth.service.service.AccountService;
import stackover.auth.service.service.AuthService;
import stackover.auth.service.service.JwtTokenService;
import stackover.auth.service.service.ProfileCreationService;
import stackover.auth.service.util.enums.ResponseMessages;
import stackover.auth.service.util.enums.RoleNameEnum;

import java.util.Optional;

@Slf4j
@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    @Value("${jwt.access.expiration}")
    private long accessExpirationMs;

    private final AccountService accountService;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final ProfileCreationService profileCreationService;

    public AuthServiceImpl(AccountService accountService,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenService jwtTokenService,
                           ProfileCreationService profileCreationService) {
        this.accountService = accountService;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.profileCreationService = profileCreationService;
    }

    @Override
    @Transactional
    public Long saveAccount(SignupRequestDto dto) {
        log.info("Начало регистрации для email: {}", dto.email());

        if (accountService.existsByEmail(dto.email())) {
            log.warn("Попытка регистрации с занятым email: {}", dto.email());
            throw new AccountExistException(ResponseMessages.SIGNUP_EXIST_MESSAGE.getMessage());
        }

        RoleNameEnum requestedRoleEnum;
        if (dto.roleName() == null || dto.roleName().isBlank()) {
            requestedRoleEnum = RoleNameEnum.USER;
        } else {
            try {
                requestedRoleEnum = RoleNameEnum.valueOf(dto.roleName().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Некорректная роль: '" + dto.roleName() + "'. Доступные значения: " +
                                java.util.Arrays.toString(RoleNameEnum.values())
                );
            }
        }
        Role role = roleRepository.findByName(requestedRoleEnum)
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setName(requestedRoleEnum);
                    return roleRepository.save(newRole);
                });

        Account newAccount = new Account();
        newAccount.setEmail(dto.email());
        newAccount.setPassword(passwordEncoder.encode(dto.password()));
        newAccount.setRole(role);
        newAccount.setEnabled(true);

        Account savedAccount = accountService.saveAccount(newAccount);
        log.debug("Аккаунт сохранен с ID: {}", savedAccount.getId());

        jwtTokenService.createAndSaveRefreshToken(savedAccount);

        profileCreationService.createProfileForAccount(dto, savedAccount.getId());

        log.info("Пользователь {} успешно зарегистрирован", dto.email());
        return savedAccount.getId();
    }

    @Override
    public AuthResponseDto authenticate(LoginRequestDto dto) {
        log.info("Попытка входа для email: {}", dto.email());

        Optional<Account> optionalAccount = accountService.findByEmail(dto.email());

        if (optionalAccount.isEmpty()) {
            log.warn("Пользователь не найден: {}", dto.email());
            throw new AccountNotAvailableException(ResponseMessages.LOGIN_FAILED_MESSAGE.getMessage());
        }

        Account account = optionalAccount.get();

        if (!passwordEncoder.matches(dto.password(), account.getPassword())) {
            log.warn("Неверный пароль для: {}", dto.email());
            throw new AccountNotAvailableException(ResponseMessages.LOGIN_FAILED_MESSAGE.getMessage());
        }

        if (!account.getEnabled()) {
            log.warn("Попытка входа заблокированного пользователя: {}", dto.email());
            throw new AccountNotAvailableException("Аккаунт заблокирован");
        }

        String accessToken = jwtTokenService.generateAccessToken(account);
        jwtTokenService.createAndSaveRefreshToken(account);

        log.info("Успешный вход для: {}", dto.email());
        return new AuthResponseDto(
                account.getId(),
                account.getEmail(),
                accessToken,
                accessExpirationMs / 1000
        );
    }

    @Override
    public RefreshTokenResponseDto refreshToken(String refreshTokenString) {
        log.info("Запрос на обновление токена");

        RefreshToken validToken = jwtTokenService.getValidRefreshToken(refreshTokenString);

        Account account = validToken.getAccount();
        if (account == null) {
            throw new AccountNotAvailableException("Аккаунт не найден");
        }

        String newAccessToken = jwtTokenService.generateAccessToken(account);

        RefreshToken updatedToken = jwtTokenService.updateRefreshToken(validToken, account);

        log.info("Токен успешно обновлен для аккаунта ID: {}", account.getId());
        return new RefreshTokenResponseDto(newAccessToken, updatedToken.getToken(), false);
    }
}
