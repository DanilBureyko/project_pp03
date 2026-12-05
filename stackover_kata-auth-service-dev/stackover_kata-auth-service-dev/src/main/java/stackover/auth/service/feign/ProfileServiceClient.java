package stackover.auth.service.feign;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import stackover.auth.service.dto.profile.ProfilePostDto;
import stackover.auth.service.exception.AccountExistException;

@FeignClient(name = "STACKOVER-PROFILE-SERVICE", fallbackFactory = ProfileServiceClient.ProfilesClientFallbackFactory.class)
public interface ProfileServiceClient {

    @PostMapping("/api/profiles")
    void createProfileByPostDto(@RequestBody ProfilePostDto dto);

    @Component
    class ProfilesClientFallbackFactory implements FallbackFactory<FallbackWithFactory> {
        @Override
        public FallbackWithFactory create(Throwable cause) {
            return new FallbackWithFactory(cause.getMessage());
        }
    }

    record FallbackWithFactory(String reason) implements ProfileServiceClient {

        @Override
        public void createProfileByPostDto(ProfilePostDto dto) {
            throw new AccountExistException("Не удалось создать профиль во внешнем сервисе: " + reason);
        }
    }
}
