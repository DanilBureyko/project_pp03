package stackover.auth.service.dto.profile;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "DTO для создания профиля в сервисе профилей")
public record ProfilePostDto(
        @Schema(description = "ID аккаунта", example = "1")
        Long accountId,
        @Schema(description = "Email", example = "user@example.com")
        String email,
        @Schema(description = "Полное имя", example = "Иван Иванов")
        String fullName,
        @Schema(description = "Город", example = "Moscow")
        String city,
        @Schema(description = "Дата регистрации", example = "2023-10-27T10:00:00")
        LocalDateTime persistDateTime,
        @Schema(description = "Ссылка на сайт", example = "mysite.com")
        String linkSite,
        @Schema(description = "Ссылка на GitHub", example = "github.com/user")
        String linkGitHub,
        @Schema(description = "Ссылка на VK", example = "vk.com/user")
        String linkVk,
        @Schema(description = "О себе", example = "Java Developer")
        String about,
        @Schema(description = "Ссылка на аватар", example = "img.com/avatar.jpg")
        String imageLink,
        @Schema(description = "Никнейм", example = "java_dev")
        String nickname
) {}
