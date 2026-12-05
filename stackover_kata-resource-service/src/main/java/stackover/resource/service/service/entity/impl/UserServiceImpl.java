
package stackover.resource.service.service.entity.impl;

import org.springframework.stereotype.Service;
import stackover.resource.service.entity.user.User;
import stackover.resource.service.exception.AccountExistException;
import stackover.resource.service.repository.entity.UserRepository;
import stackover.resource.service.service.entity.UserService;

@Service
public class UserServiceImpl extends AbstractServiceImpl<User, Long>
        implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        super(userRepository);
        this.userRepository = userRepository;
    }

    @Override
    public User getUserByAccountId(Long accountId) {
        return userRepository.findByAccountId(accountId)
                .orElseThrow(() -> new AccountExistException(
                        "User not found for accountId: " + accountId));
    }
}
