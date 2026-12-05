package stackover.resource.service.dto.request;

import stackover.resource.service.entity.user.RoleNameEnum;

import java.time.LocalDateTime;

public record ProfileUserDto(
        Long profileId,
        Long accountId,
        String email,
        String fullName,
        String city,
        LocalDateTime persistDateTime,
        String linkSite,
        String linkGitHub,
        String linkVk,
        String about,
        String imageLink,
        String nickname,
        RoleNameEnum role,
        Boolean enabled
) {
}