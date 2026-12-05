package stackover.resource.service.repository.dto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import stackover.resource.service.dto.responce.AnswerResponseDto;
import stackover.resource.service.entity.question.answer.Answer;

import java.util.List;

@Repository
public interface AnswerDtoRepository extends JpaRepository<Answer, Long> {

    @Query("""
            SELECT new stackover.resource.service.dto.responce.AnswerResponseDto(
                a.id,
                u.id,
                q.id,
                a.htmlBody,
                a.persistDateTime,
                a.isHelpful,
                a.dateAcceptTime,
                (SELECT COALESCE(SUM(CASE WHEN va.voteTypeAnswer = stackover.resource.service.entity.question.answer.VoteTypeAnswer.UP THEN 1
                                          WHEN va.voteTypeAnswer = stackover.resource.service.entity.question.answer.VoteTypeAnswer.DOWN THEN -1
                                          ELSE 0 END), 0)
                FROM VoteAnswer va WHERE va.answer = a),
                (SELECT COALESCE(SUM(r.count), 0)
                FROM Reputation r WHERE r.author.id = u.id),
                u.imageLink,
                u.nickname,
                (SELECT COUNT(va2.id) FROM VoteAnswer va2 WHERE va2.answer = a),
                (SELECT va3.voteTypeAnswer FROM VoteAnswer va3
                 WHERE va3.answer = a AND va3.user.id = :accountId)
            )
            FROM Answer a
            JOIN a.user u
            JOIN a.question q
            WHERE q.id = :questionId
            """)
    List<AnswerResponseDto> findAnswersDataByQuestionId(
            @Param("questionId") Long questionId,
            @Param("accountId") Long accountId
    );
}
