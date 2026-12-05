package stackover.auth.service.service;

import stackover.auth.service.dto.account.AccountResponseDto;
import stackover.auth.service.model.Account;
import stackover.auth.service.util.enums.RoleNameEnum;

import java.util.Optional;

public interface AccountService {
    AccountResponseDto getAccountById(Long id);

    boolean checkExistByIdAndRole(Long id, RoleNameEnum requiredRole);

    boolean existsByEmail(String email);

    Account saveAccount(Account account);

    Optional<Account> findByEmail(String email);
}
