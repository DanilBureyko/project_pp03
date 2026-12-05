package stackover.resource.service.service.entity.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import stackover.resource.service.dto.request.QuestionCreateRequestDto;
import stackover.resource.service.entity.question.Question;
import stackover.resource.service.entity.question.Tag;
import stackover.resource.service.entity.user.User;
import stackover.resource.service.feign.AuthServiceClient;
import stackover.resource.service.repository.entity.QuestionRepository;
import stackover.resource.service.service.entity.QuestionService;
import stackover.resource.service.service.entity.TagService;
import stackover.resource.service.service.entity.UserService;

import java.util.List;

@Slf4j
@Service
public class QuestionServiceImpl implements QuestionService {

    private final UserService userService;
    private final AuthServiceClient authServiceClient;
    private final QuestionRepository questionRepository;
    private final TagService tagService;

    public QuestionServiceImpl(
            UserService userService,
            AuthServiceClient authServiceClient,
            QuestionRepository questionRepository,
            TagService tagService
    ) {
        this.userService = userService;
        this.authServiceClient = authServiceClient;
        this.questionRepository = questionRepository;
        this.tagService = tagService;
    }

    @Override
    @Transactional
    public Question addNewQuestion(Long accountId, QuestionCreateRequestDto request) {
        log.info("Creating question for accountId={}", accountId);

        if (!Boolean.TRUE.equals(authServiceClient.isAccountExist(accountId))) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }

        User user = userService.getUserByAccountId(accountId);
        Question question = new Question();
        question.setTitle(request.title());
        question.setDescription(request.description());
        question.setUser(user);

        List<Tag> tags = tagService.getOrCreateTags(request.tags());

        question.setTags(tags);

        Question savedQuestion = questionRepository.save(question);

        log.info(
                "Question created successfully: questionId={}, accountId={}",
                savedQuestion.getId(),
                accountId
        );

        return savedQuestion;
    }

    @Override
    @Transactional
    public Question addNewQuestionWithoutRole(
            Long accountId,
            QuestionCreateRequestDto request
    ) {
        log.info("Creating question without role check, accountId={}", accountId);

        authServiceClient.checkAccountExists(accountId);

        User user = userService.getUserByAccountId(accountId);

        Question question = new Question();
        question.setTitle(request.title());
        question.setDescription(request.description());
        question.setUser(user);

        List<Tag> tags = tagService.getOrCreateTags(request.tags());
        question.setTags(tags);

        Question savedQuestion = questionRepository.save(question);

        log.info(
                "Question created: questionId={}, accountId={}",
                savedQuestion.getId(),
                accountId
        );

        return savedQuestion;
    }

}
