package stackover.auth.service.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import stackover.auth.service.exception.AccountNotAvailableException;
import stackover.auth.service.model.Account;
import stackover.auth.service.model.RefreshToken;
import stackover.auth.service.repository.RefreshTokenRepository;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

@Slf4j
@Service
public class JwtTokenService {

    @Value("${jwt.secret-key}")
    private String jwtSecret;

    @Value("${jwt.access.expiration}")
    private long accessExpirationMs;

    @Value("${jwt.refresh.expiration}")
    private long refreshExpirationMs;

    private final RefreshTokenRepository refreshTokenRepository;

    public JwtTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    private Key getSigningKey() {
        if (jwtSecret == null || jwtSecret.isBlank()) {
            throw new IllegalStateException("JWT Secret Key is not configured! Check application.yml or ENV variables.");
        }
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(Account account) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + accessExpirationMs);

        return Jwts.builder()
                .setSubject(account.getEmail())
                .claim("role", account.getRole().getName())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    public String generateRefreshTokenString(Account account) {
        return Jwts.builder()
                .setSubject(account.getEmail())
                .claim("type", "refresh")
                .setIssuedAt(new Date())
                .signWith(getSigningKey())
                .compact();
    }

    public RefreshToken createAndSaveRefreshToken(Account account) {
        RefreshToken token = new RefreshToken();
        token.setAccount(account);
        token.setToken(generateRefreshTokenString(account));
        token.setExpiryDate(Instant.now().plus(refreshExpirationMs, ChronoUnit.MILLIS));

        RefreshToken saved = refreshTokenRepository.save(token);
        log.debug("Refresh Token создан и сохранен для аккаунта ID: {}", account.getId());
        return saved;
    }

    public RefreshToken updateRefreshToken(RefreshToken existingToken, Account account) {
        String newTokenString = generateRefreshTokenString(account);
        existingToken.setToken(newTokenString);
        existingToken.setExpiryDate(Instant.now().plus(refreshExpirationMs, ChronoUnit.MILLIS));
        return refreshTokenRepository.save(existingToken);
    }

    public RefreshToken getValidRefreshToken(String tokenString) {
        Optional<RefreshToken> optionalToken = refreshTokenRepository.findByToken(tokenString);

        if (optionalToken.isEmpty()) {
            log.warn("Refresh Token не найден в БД: {}", tokenString);
            throw new AccountNotAvailableException("Недействительный refresh token");
        }

        RefreshToken tokenEntity = optionalToken.get();

        if (tokenEntity.getExpiryDate().isBefore(Instant.now())) {
            log.warn("Refresh Token истек для аккаунта ID: {}", tokenEntity.getAccount().getId());
            refreshTokenRepository.delete(tokenEntity);
            throw new AccountNotAvailableException("Refresh token истек");
        }

        if (tokenEntity.getAccount() == null) {
            throw new AccountNotAvailableException("Аккаунт не найден");
        }

        return tokenEntity;
    }
}
