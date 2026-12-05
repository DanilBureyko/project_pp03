package stackover.resource.service.service.entity.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import stackover.resource.service.dto.responce.TagResponseDto;
import stackover.resource.service.entity.question.Tag;
import stackover.resource.service.repository.entity.TagRepository;
import stackover.resource.service.service.entity.TagService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;

    public TagServiceImpl(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Override
    @Transactional
    public Tag getOrCreateTag(String name) {
        return tagRepository.findByName(name)
                .orElseGet(() -> {
                    log.info("Creating new tag: name={}", name);
                    Tag tag = new Tag();
                    tag.setName(name);
                    return tagRepository.save(tag);
                });
    }

    @Override
    @Transactional
    public List<Tag> getOrCreateTags(List<TagResponseDto> tags) {
        List<String> names = tags.stream()
                .map(TagResponseDto::name)
                .distinct()
                .toList();

        Map<String, Tag> existingTags = tagRepository.findAllByNameIn(names).stream()
                .collect(Collectors.toMap(Tag::getName, Function.identity()));

        List<Tag> result = new ArrayList<>();

        for (String name : names) {
            Tag tag = existingTags.get(name);

            if (tag == null) {
                tag = new Tag();
                tag.setName(name);
                tag = tagRepository.save(tag);
                existingTags.put(name, tag);
                log.info("Creating new tag: name={}", name);
            }

            result.add(tag);
        }

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagResponseDto> getTagResponseDtosByQuestionId(Long questionId) {
        return tagRepository.findAllByQuestions_Id(questionId).stream()
                .map(tag -> new TagResponseDto(
                        tag.getId(),
                        tag.getName(),
                        tag.getDescription()
                ))
                .toList();
    }
}