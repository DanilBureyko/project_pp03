package stackover.resource.service.dto.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import stackover.resource.service.dto.request.ProfileUserDto;
import stackover.resource.service.dto.responce.AnswerResponseDto;
import stackover.resource.service.dto.AnswerDtoService;
import stackover.resource.service.feign.AuthServiceClient;
import stackover.resource.service.feign.ProfileServiceClient;
import stackover.resource.service.repository.dto.AnswerDtoRepository;
import stackover.resource.service.exception.AccountNotFoundException;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnswerDtoServiceImpl implements AnswerDtoService {

    private final AnswerDtoRepository answerRepository;
    private final AuthServiceClient authServiceClient;
    private final ProfileServiceClient profileServiceClient;

    @Override
    public Optional<List<AnswerResponseDto>> getAnswersByQuestionId(Long questionId, Long accountId) {
        log.info("Запрос списка ответов: questionId={}, account={}", questionId, accountId);

        Boolean accountExists;
        try {
            accountExists = authServiceClient.isAccountExist(accountId);
        } catch (Exception e) {
            log.error("auth-service недоступен при проверке accountId={}: {}.", accountId, e.getMessage());
            throw new AccountNotFoundException("Не удалось проверить существование аккаунта, так как сервис недоступен");
        }

        if (Boolean.FALSE.equals(accountExists)) {
            log.warn("Аккаунт с id={} не найден в auth-service", accountId);
            throw new AccountNotFoundException("Аккаунт с id=" + accountId + " не найден");
        }

        List<AnswerResponseDto> answers = answerRepository.findAnswersDataByQuestionId(questionId, accountId);

        if (answers.isEmpty()) {
            return Optional.empty();
        }

        List<AnswerResponseDto> enrichedAnswers = answers.stream().map(answer -> {
            String email = null;
            try {
                ProfileUserDto profile = profileServiceClient.getUserProfile(answer.userId());
                if (profile != null) {
                    email = profile.email();
                }
            } catch (Exception e) {
                log.warn("Не удалось получить профиль для userId={}. Ответ будет возвращен без email.", answer.userId(), e);
            }

            return new AnswerResponseDto(
                    answer.id(),
                    answer.userId(),
                    email,
                    answer.questionId(),
                    answer.body(),
                    answer.persistDate(),
                    answer.isHelpful(),
                    answer.dateAccept(),
                    answer.countValuable(),
                    answer.countUserReputation(),
                    answer.image(),
                    answer.nickname(),
                    answer.countVote(),
                    answer.voteTypeAnswer()
            );
        }).toList();

        return Optional.of(enrichedAnswers);
    }
}