package stackover.resource.service.feign;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import stackover.resource.service.dto.request.ProfileUserDto;
import stackover.resource.service.exception.AccountExistException;

@FeignClient(
        value = "stackover-profile-service",
        fallbackFactory = ProfileServiceClient.ProfileServiceFallbackFactory.class
)
public interface ProfileServiceClient {

    @GetMapping("/api/inner/profile")
    ProfileUserDto getUserProfile(@RequestParam Long accountId);

    @Component
    class ProfileServiceFallbackFactory implements FallbackFactory<FallbackWithFactory> {
        @Override
        public FallbackWithFactory create(Throwable cause) {
            return new FallbackWithFactory(cause.getMessage());
        }
    }

    record FallbackWithFactory(String reason) implements ProfileServiceClient {
        @Override
        public ProfileUserDto getUserProfile(@RequestParam Long accountId) {
            String responseMessage = """
                    Profile data for user with id %s not found. Reason: %s
                    """.formatted(accountId, reason);
            throw new AccountExistException(responseMessage);
        }
    }
}