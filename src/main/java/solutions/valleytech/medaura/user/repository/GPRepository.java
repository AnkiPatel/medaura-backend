package solutions.valleytech.medaura.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import solutions.valleytech.medaura.user.entity.GP;

import java.util.List;

/**
 * Repository for GP entity
 */
@Repository
public interface GPRepository extends JpaRepository<GP, Long> {

    List<GP> findByParentGpId(Long parentGpId);

    List<GP> findByCategory(String category);
}
