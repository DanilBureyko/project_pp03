package stackover.auth.service.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import stackover.auth.service.dto.account.AccountResponseDto;
import stackover.auth.service.exception.AccountExistException;
import stackover.auth.service.model.Account;
import stackover.auth.service.repository.AccountRepository;
import stackover.auth.service.service.AccountService;
import stackover.auth.service.util.enums.RoleNameEnum;

import java.util.Optional;

@Slf4j
@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public AccountResponseDto getAccountById(Long id) {
        log.debug("Поиск аккаунта с ID: {}", id);
        Optional<Account> optionalAccount = accountRepository.findById(id);

        if (optionalAccount.isEmpty()) {
            log.warn("Аккаунт с ID {} не найден в БД", id);
            throw new AccountExistException("Аккаунт с ID " + id + " не найден в базе данных");
        }

        Account account = optionalAccount.get();
        return new AccountResponseDto(
                account.getId(),
                account.getEmail(),
                account.getRole().getName(),
                account.getEnabled()
        );
    }

    @Override
    public boolean checkExistByIdAndRole(Long id, RoleNameEnum requiredRole) {
        log.debug("Проверка существования аккаунта ID: {} и роли: {}", id, requiredRole);
        Optional<Account> optionalAccount = accountRepository.findById(id);

        if (optionalAccount.isEmpty()) {
            return false;
        }

        Account account = optionalAccount.get();
        if (account.getRole() == null) {
            return false;
        }

        return account.getRole().getName().equals(requiredRole.name());
    }

    @Override
    public boolean existsByEmail(String email) {
        return accountRepository.existsByEmail(email);
    }

    @Override
    public Account saveAccount(Account account) {
        log.info("Сохранение нового аккаунта для email: {}", account.getEmail());
        return accountRepository.save(account);
    }

    @Override
    public Optional<Account> findByEmail(String email) {
        log.debug("Поиск аккаунта по email: {}", email);
        return accountRepository.findByEmail(email);
    }
}
