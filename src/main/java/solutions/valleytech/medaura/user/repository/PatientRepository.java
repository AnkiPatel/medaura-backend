package solutions.valleytech.medaura.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import solutions.valleytech.medaura.user.entity.Patient;

/**
 * Repository for Patient entity
 * 
 * Note: Family members are now in FamilyMemberProfileRepository
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    // Patient-specific queries can be added here as needed
}
