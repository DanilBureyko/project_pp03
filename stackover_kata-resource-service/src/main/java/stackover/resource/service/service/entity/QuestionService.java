package stackover.resource.service.service.entity;

import stackover.resource.service.dto.request.QuestionCreateRequestDto;
import stackover.resource.service.entity.question.Question;

public interface QuestionService {

    Question addNewQuestion(Long accountId, QuestionCreateRequestDto questionCreateRequestDto);

    Question addNewQuestionWithoutRole(Long accountId, QuestionCreateRequestDto request);
}