package stackover.resource.service.service.dto.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import stackover.resource.service.entity.user.User;
import stackover.resource.service.exception.AccountExistException;
import stackover.resource.service.repository.dto.UserDtoRepository;
import stackover.resource.service.service.dto.UserService;

import java.util.Optional;

@Slf4j
@Service("userService")
public class UserServiceImpl implements UserService {

    private final UserDtoRepository userDtoRepository;

    public UserServiceImpl(UserDtoRepository userDtoRepository) {
        this.userDtoRepository = userDtoRepository;
    }

    public User getUserEntityById(Long userId) {
        log.debug("Запрос сущности пользователя ID: {} из БД", userId);
        Optional<User> opt = userDtoRepository.findById(userId);

        if (opt.isEmpty()) {
            log.warn("Пользователь {} не найден в локальной БД", userId);
            throw new AccountExistException("Пользователь с ID " + userId + " не найден в базе данных");
        }
        return opt.get();
    }
}
