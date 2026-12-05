package stackover.resource.service.repository.dto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import stackover.resource.service.dto.responce.UserResponseDto;
import stackover.resource.service.entity.user.User;

import java.util.Optional;

@Repository
public interface UserDtoRepository extends JpaRepository<User, Long> {

    @Query("""
            SELECT new stackover.resource.service.dto.responce.UserResponseDto(
                u.id,
                u.fullName,
                u.imageLink,
                u.city,
                (SELECT COALESCE(SUM(r.count), 0L) FROM Reputation r WHERE r.author.id = u.id),
                u.persistDateTime,
                (SELECT COALESCE(COUNT(va.id), 0L) FROM VoteAnswer va WHERE va.user.id = u.id)
            )
            FROM User u
            WHERE u.id = :userId
            """)
    Optional<UserResponseDto> getUserDtoByUserId(Long userId);
}
