package stackover.resource.service.dto.responce;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import stackover.resource.service.entity.question.answer.VoteTypeAnswer;

import java.time.LocalDateTime;

@Schema(description = "DTO для представления ответа на вопрос в API")
public record AnswerResponseDto(
        @Schema(description = "ID ответа")
        Long id,

        @Schema(description = "ID пользователя")
        Long userId,

        @Schema(description = "Почта пользователя")
        String email,

        @Schema(description = "ID вопроса")
        Long questionId,

        @NotEmpty @NotBlank @NotNull @Schema(description = "Текст ответа")
        String body,

        @NotNull @Schema(description = "Дата создания")
        LocalDateTime persistDate,

        @Schema(description = "Полезность ответа")
        Boolean isHelpful,

        @Schema(description = "Дата принятия ответа")
        LocalDateTime dateAccept,

        @Schema(description = "Рейтинг ответа")
        Long countValuable,

        @Schema(description = "Репутация автора")
        Long countUserReputation,

        @Schema(description = "Ссылка на аватар")
        String image,

        @Schema(description = "Никнейм")
        String nickname,

        @Schema(description = "Количество голосов")
        Long countVote,

        @Schema(description = "Тип голоса текущего пользователя")
        VoteTypeAnswer voteTypeAnswer
) {
    public AnswerResponseDto(
            Long id,
            Long userId,
            Long questionId,
            String body,
            LocalDateTime persistDate,
            Boolean isHelpful,
            LocalDateTime dateAccept,
            Long countValuable,
            Long countUserReputation,
            String image,
            String nickname,
            Long countVote,
            VoteTypeAnswer voteTypeAnswer
    ) {
        this(id, userId, null, questionId, body, persistDate, isHelpful, dateAccept,
                countValuable, countUserReputation, image, nickname, countVote, voteTypeAnswer);
    }
}
