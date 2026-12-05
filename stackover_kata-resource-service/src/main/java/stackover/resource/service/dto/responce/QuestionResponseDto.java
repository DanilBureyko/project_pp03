package stackover.resource.service.dto.responce;

import io.swagger.v3.oas.annotations.media.Schema;
import stackover.resource.service.entity.question.VoteTypeQuestion;

import java.time.LocalDateTime;
import java.util.List;
@Schema(description = "Полная информация о вопросе")
public record QuestionResponseDto(
        @Schema(description = "ID вопроса", example = "202")
        Long id,
        @Schema(description = "Заголовок вопроса")
        String title,
        @Schema(description = "ID автора", example = "1")
        Long authorId,
        @Schema(description = "Имя автора")
        String authorName,
        @Schema(description = "Почта пользователя")
        String email,
        @Schema(description = "Ссылка на изображение автора")
        String authorImage,
        @Schema(description = "Описание вопроса")
        String description,
        @Schema(description = "Количество просмотров")
        Long viewCount,
        @Schema(description = "Репутация автора")
        Long authorReputation,
        @Schema(description = "Количество ответов на вопрос")
        Long countAnswer,
        @Schema(description = "Рейтинг вопроса")
        Long countValuable,
        @Schema(description = "Дата создания вопроса")
        LocalDateTime persistDateTime,
        @Schema(description = "Дата последнего обновления")
        LocalDateTime lastUpdateDateTime,
        @Schema(description = "Количество голосов за вопрос")
        Long countVote,
        @Schema(description = "Голос авторизованного пользователя за вопрос")
        VoteTypeQuestion voteTypeQuestion,
        @Schema(description = "Список тегов вопроса")
        List<TagResponseDto> listTagDto
) {
    public QuestionResponseDto(
            Long id,
            String title,
            Long authorId,
            String authorName,
            String authorImage,
            String description,
            Long viewCount,
            Long authorReputation,
            Long countAnswer,
            Long countValuable,
            LocalDateTime persistDateTime,
            LocalDateTime lastUpdateDateTime,
            Long countVote,
            VoteTypeQuestion voteTypeQuestion
    ) {
        this(
                id,
                title,
                authorId,
                authorName,
                null,
                authorImage,
                description,
                viewCount,
                authorReputation,
                countAnswer,
                countValuable,
                persistDateTime,
                lastUpdateDateTime,
                countVote,
                voteTypeQuestion,
                List.of()
        );
    }
}