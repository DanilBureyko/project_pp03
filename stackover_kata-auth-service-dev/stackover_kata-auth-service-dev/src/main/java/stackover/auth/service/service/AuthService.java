package stackover.auth.service.service;

import stackover.auth.service.dto.request.LoginRequestDto;
import stackover.auth.service.dto.request.SignupRequestDto;
import stackover.auth.service.dto.response.AuthResponseDto;
import stackover.auth.service.dto.token.RefreshTokenResponseDto;

public interface AuthService {
    Long saveAccount(SignupRequestDto request);

    AuthResponseDto authenticate(LoginRequestDto request);

    RefreshTokenResponseDto refreshToken(String token);
}
