package solutions.valleytech.medaura.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for creating a family member profile
 * 
 * Note: Family members do NOT have login credentials
 * They are profiles managed by the primary patient
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateFamilyMemberRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;

    private LocalDate dateOfBirth;

    @Size(max = 10, message = "Gender must not exceed 10 characters")
    private String gender;

    @Size(max = 50, message = "Relationship must not exceed 50 characters")
    private String relationshipToPrimary; // SON, DAUGHTER, SPOUSE, PARENT, etc.

    // Email and phone for NOTIFICATIONS ONLY - NOT for authentication
    @Email(message = "Invalid email format")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Size(max = 20, message = "Phone must not exceed 20 characters")
    private String phone;
}
