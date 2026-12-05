package stackover.resource.service.repository.entity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import stackover.resource.service.entity.question.Question;

import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    @Query("""
        SELECT DISTINCT q
        FROM Question q
        LEFT JOIN FETCH q.user
        LEFT JOIN FETCH q.tags
        WHERE q.id = :questionId
        """)
    Optional<Question> findQuestionWithUserAndTags(
            @Param("questionId") Long questionId
    );
}