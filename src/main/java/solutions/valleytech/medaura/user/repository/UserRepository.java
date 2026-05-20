package solutions.valleytech.medaura.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import solutions.valleytech.medaura.common.enums.UserRole;
import solutions.valleytech.medaura.user.entity.User;

import java.util.List;
import java.util.Optional;

/**
 * Repository for User entity
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByCognitoId(String cognitoId);

    Optional<User> findByUsername(String username);

    List<User> findByRole(UserRole role);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}
