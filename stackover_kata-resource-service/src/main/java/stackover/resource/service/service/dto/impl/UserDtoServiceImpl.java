package stackover.resource.service.service.dto.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import stackover.resource.service.dto.request.ProfileUserDto;
import stackover.resource.service.dto.responce.UserResponseDto;
import stackover.resource.service.entity.user.User;
import stackover.resource.service.exception.AccountExistException;
import stackover.resource.service.feign.AuthServiceClient;
import stackover.resource.service.feign.ProfileServiceClient;
import stackover.resource.service.repository.dto.UserDtoRepository;
import stackover.resource.service.service.dto.UserDtoService;
import stackover.resource.service.service.dto.UserService;

import java.util.Optional;


@Slf4j
@Service
public class UserDtoServiceImpl implements UserDtoService {

    private final UserService userService;
    private final ProfileServiceClient profileServiceClient;
    private final AuthServiceClient authServiceClient;
    private final UserDtoRepository userDtoRepository;

    public UserDtoServiceImpl(UserService userService,
                              ProfileServiceClient profileServiceClient,
                              AuthServiceClient authServiceClient, UserDtoRepository userDtoRepository) {
        this.userService = userService;
        this.profileServiceClient = profileServiceClient;
        this.authServiceClient = authServiceClient;
        this.userDtoRepository = userDtoRepository;
    }

    public UserResponseDto getUserDtoByUserId(Long userId) {
        log.info("Начало формирования DTO для пользователя ID: {}", userId);

        try {
            Boolean exists = authServiceClient.isAccountExist(userId);
            if (Boolean.FALSE.equals(exists)) {
                throw new AccountExistException("Пользователь не найден в системе авторизации");
            }

        } catch (AccountExistException e) {
            log.error("Проверка Auth не пройдена. Доступ запрещен.", e);
            throw e;
        } catch (Exception e) {
            log.error("Ошибка связи с Auth-сервисом. Доступ запрещен для безопасности.", e);
            throw new AccountExistException("Сервис авторизации недоступен");
        }

        User user = userService.getUserEntityById(userId);
        Optional<UserResponseDto> localData = userDtoRepository.getUserDtoByUserId(userId);

        if (localData.isEmpty()) {
            log.warn("Пользователь с ID {} не найден в локальной базе данных.", userId);
            throw new AccountExistException("Пользователь с ID " + userId + " не найден");
        }

        UserResponseDto partialDto = localData.get();
        log.debug("Локальные данные получены. Reputation={}, Votes={}",
                partialDto.reputation(), partialDto.votes());

        String email = null;

        try {
            ProfileUserDto profileData = profileServiceClient.getUserProfile(userId);

            if (profileData != null && profileData.email() != null) {
                email = profileData.email();
                log.debug("Email получен из profile-service: {}", email);
            } else {
                log.warn("Profile-сервис вернул объект, но поле email пустое для пользователя {}.", userId);
            }
        } catch (AccountExistException e) {
            log.error("Не удалось получить профиль пользователя {} из profile-service. " +
                    "Причина: {}. Продолжаем работу без email.", userId, e.getMessage(), e);
            email = null;
        } catch (Exception e) {
            log.error("Неожиданная ошибка при вызове profile-service для пользователя {}. " +
                    "Email будет null. Подробности: {}", userId, e.getMessage(), e);
            email = null;
        }

        UserResponseDto fullDto = new UserResponseDto(
                user.getId(),
                email,
                user.getFullName(),
                user.getImageLink(),
                user.getCity(),
                partialDto.reputation(),
                user.getPersistDateTime(),
                partialDto.votes(),
                partialDto.listTop3TagDto()

        );

        log.info("Полный DTO для пользователя {} успешно сформирован. Email={}", userId, email != null ? "присутствует" : "отсутствует");
        return fullDto;
    }
}
