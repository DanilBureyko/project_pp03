package stackover.resource.service.dto.responce;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "DTO для представления данных пользователя в ответе API")
public record UserResponseDto(
        @Schema(description = "id пользователя", example = "101")
        Long id,
        @Schema(description = "почта пользователя", example = "user@example.com")
        String email,
        @Schema(description = "имя пользователя", example = "Иван Иванов")
        String fullName,
        @Schema(description = "ссылка на изображение пользователя", example = "https://example.com/img.jpg")
        String linkImage,
        @Schema(description = "город пользователя", example = "Москва")
        String city,
        @Schema(description = "репутация пользователя", example = "1500")
        Long reputation,
        @Schema(description = "дата регистрации пользователя", example = "2025-10-05T14:30:00")
        LocalDateTime registrationDate,
        @Schema(description = "количество голосов пользователя", example = "42")
        Long votes,
        // TODO: Исправить после реализации listTop3TagDto
        @Schema(description = "список топ-3 тэгов пользователя (в разработке)", example = "null")
        List<TagResponseDto> listTop3TagDto
) {
        public UserResponseDto(Long id, String fullName, String linkImage, String city,
                               Long reputation, LocalDateTime registrationDate, Long votes) {
                this(id, null, fullName, linkImage, city, reputation, registrationDate, votes, null);
        }
}
