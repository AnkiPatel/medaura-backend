package solutions.valleytech.medaura.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import solutions.valleytech.medaura.user.entity.FamilyMemberProfile;

import java.util.List;

/**
 * Repository for FamilyMemberProfile entity
 */
@Repository
public interface FamilyMemberProfileRepository extends JpaRepository<FamilyMemberProfile, Long> {

    /**
     * Find all family member profiles belonging to a primary patient
     */
    List<FamilyMemberProfile> findByPrimaryPatientId(Long primaryPatientId);

    /**
     * Count family member profiles for a primary patient
     */
    long countByPrimaryPatientId(Long primaryPatientId);
}
