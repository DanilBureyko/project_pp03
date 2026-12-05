package stackover.resource.service.repository.dto;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import stackover.resource.service.dto.responce.QuestionResponseDto;
import stackover.resource.service.entity.question.Question;

import java.util.Optional;

public interface QuestionDtoRepository extends Repository<Question, Long> {

    @Query("""
        SELECT new stackover.resource.service.dto.responce.QuestionResponseDto(
            q.id,
            q.title,
            q.user.accountId,
            q.user.fullName,
            q.user.imageLink,
            q.description,
            (SELECT COUNT(qv)
             FROM QuestionViewed qv
             WHERE qv.question.id = q.id),
            COALESCE(
                (SELECT SUM(r.count)
                 FROM Reputation r
                 WHERE r.author.id = q.user.id),
                0L
            ),
            (SELECT COUNT(a)
             FROM Answer a
             WHERE a.question.id = q.id
               AND (a.isDeleted = false OR a.isDeleted IS NULL)
               AND (a.isDeletedByModerator = false OR a.isDeletedByModerator IS NULL)),
            (SELECT COUNT(a)
             FROM Answer a
             WHERE a.question.id = q.id
               AND a.isHelpful = true
               AND (a.isDeleted = false OR a.isDeleted IS NULL)
               AND (a.isDeletedByModerator = false OR a.isDeletedByModerator IS NULL)),
            q.persistDateTime,
            q.lastUpdateDateTime,
            (SELECT COUNT(v)
             FROM VoteQuestion v
             WHERE v.question.id = q.id),
            (SELECT v.voteTypeQuestion
             FROM VoteQuestion v
             WHERE v.question.id = q.id
               AND v.user.accountId = :accountId)
        )
        FROM Question q
        WHERE q.id = :questionId
        """)
    Optional<QuestionResponseDto> findQuestionDtoData(
            @Param("questionId") Long questionId,
            @Param("accountId") Long accountId
    );
}