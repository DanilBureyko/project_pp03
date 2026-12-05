package stackover.resource.service.service.dto;

import stackover.resource.service.dto.responce.UserResponseDto;

public interface UserDtoService {
    UserResponseDto getUserDtoByUserId(Long userId);
}

