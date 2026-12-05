package stackover.resource.service.service.entity;

import stackover.resource.service.dto.responce.TagResponseDto;
import stackover.resource.service.entity.question.Tag;

import java.util.List;

public interface TagService {

    Tag getOrCreateTag(String name);

    List<Tag> getOrCreateTags(List<TagResponseDto> tags);

    List<TagResponseDto> getTagResponseDtosByQuestionId(Long questionId);
}