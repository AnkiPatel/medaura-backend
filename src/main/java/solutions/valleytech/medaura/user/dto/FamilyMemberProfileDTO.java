package solutions.valleytech.medaura.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for FamilyMemberProfile responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FamilyMemberProfileDTO {

    private Long id;
    private Long primaryPatientId;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String gender;
    private String relationshipToPrimary;
    private String email;
    private String phone;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
