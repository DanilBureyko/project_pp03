package stackover.auth.service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import stackover.auth.service.dto.profile.ProfilePostDto;
import stackover.auth.service.dto.request.SignupRequestDto;
import stackover.auth.service.feign.ProfileServiceClient;

@Slf4j
@Service
public class ProfileCreationService {

    private final ProfileServiceClient profileServiceClient;

    public ProfileCreationService(ProfileServiceClient profileServiceClient) {
        this.profileServiceClient = profileServiceClient;
    }

    public void createProfileForAccount(SignupRequestDto dto, Long accountId) {
        ProfilePostDto profileDto = buildProfileDto(dto, accountId);

        profileServiceClient.createProfileByPostDto(profileDto);

        log.info("Профиль успешно создан для аккаунта ID: {}", accountId);
    }

    private ProfilePostDto buildProfileDto(SignupRequestDto dto, Long accountId) {
        return new ProfilePostDto(
                accountId,
                dto.email(),
                dto.fullName(),
                dto.city(),
                dto.persistDateTime(),
                dto.linkSite(),
                dto.linkGitHub(),
                dto.linkVk(),
                dto.about(),
                dto.imageLink(),
                dto.nickname()
        );
    }
}

