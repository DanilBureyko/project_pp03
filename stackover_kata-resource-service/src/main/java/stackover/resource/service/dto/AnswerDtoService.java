package stackover.resource.service.dto;

import stackover.resource.service.dto.responce.AnswerResponseDto;

import java.util.List;
import java.util.Optional;

public interface AnswerDtoService {
    Optional<List<AnswerResponseDto>> getAnswersByQuestionId(Long questionId, Long accountId);
}