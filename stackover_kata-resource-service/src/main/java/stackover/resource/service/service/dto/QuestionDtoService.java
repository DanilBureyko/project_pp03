package stackover.resource.service.service.dto;

import stackover.resource.service.dto.request.QuestionCreateRequestDto;
import stackover.resource.service.dto.responce.QuestionResponseDto;

public interface QuestionDtoService {

    QuestionResponseDto addNewQuestion(Long accountId, QuestionCreateRequestDto request);

    QuestionResponseDto getQuestionDtoById(Long questionId, Long accountId);

    QuestionResponseDto addNewQuestionWithoutRole(Long accountId, QuestionCreateRequestDto request);
}