package stackover.resource.service.service.dto.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import stackover.resource.service.dto.request.ProfileUserDto;
import stackover.resource.service.dto.request.QuestionCreateRequestDto;
import stackover.resource.service.dto.responce.QuestionResponseDto;
import stackover.resource.service.feign.ProfileServiceClient;
import stackover.resource.service.repository.dto.QuestionDtoRepository;
import stackover.resource.service.service.dto.QuestionDtoService;
import stackover.resource.service.service.entity.QuestionService;
import stackover.resource.service.service.entity.TagService;
import stackover.resource.service.entity.question.Question;

@Service
public class QuestionDtoServiceImpl implements QuestionDtoService {

    private final QuestionService questionService;
    private final QuestionDtoRepository questionDtoRepository;
    private final TagService tagService;
    private final ProfileServiceClient profileServiceClient;

    public QuestionDtoServiceImpl(
            QuestionService questionService,
            QuestionDtoRepository questionDtoRepository,
            TagService tagService,
            ProfileServiceClient profileServiceClient
    ) {
        this.questionService = questionService;
        this.questionDtoRepository = questionDtoRepository;
        this.tagService = tagService;
        this.profileServiceClient = profileServiceClient;
    }

    @Override
    public QuestionResponseDto addNewQuestion(Long accountId, QuestionCreateRequestDto request) {
        Question question = questionService.addNewQuestion(accountId, request);
        return getQuestionDtoById(question.getId(), accountId);
    }

    @Override
    public QuestionResponseDto addNewQuestionWithoutRole(
            Long accountId,
            QuestionCreateRequestDto request
    ) {
        Question question = questionService.addNewQuestionWithoutRole(
                accountId,
                request
        );

        return getQuestionDtoById(question.getId(), accountId);
    }

    @Override
    @Transactional(readOnly = true)
    public QuestionResponseDto getQuestionDtoById(Long questionId, Long accountId) {
        QuestionResponseDto question = questionDtoRepository
                .findQuestionDtoData(questionId, accountId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Question not found: " + questionId));

        ProfileUserDto profile = profileServiceClient.getUserProfile(question.authorId());

        return new QuestionResponseDto(
                question.id(),
                question.title(),
                question.authorId(),
                question.authorName(),
                profile.email(),
                question.authorImage(),
                question.description(),
                question.viewCount(),
                question.authorReputation(),
                question.countAnswer(),
                question.countValuable(),
                question.persistDateTime(),
                question.lastUpdateDateTime(),
                question.countVote(),
                question.voteTypeQuestion(),
                tagService.getTagResponseDtosByQuestionId(questionId)
        );
    }
}