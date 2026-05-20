package solutions.valleytech.medaura.user.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Family Member Profile Entity
 * 
 * Represents family members managed by a primary patient.
 * Family members are NOT users - they cannot log in independently.
 * All actions for family members are performed by the primary patient who owns
 * these profiles.
 * 
 * Authentication: Family members do NOT have Cognito accounts or login
 * credentials.
 * Bookings: Primary patient books appointments for family members.
 * Notifications: Optional email/phone for notifications, but NOT for
 * authentication.
 */
@Entity
@Table(name = "family_member_profiles", indexes = {
        @Index(name = "idx_family_member_patient", columnList = "primary_patient_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FamilyMemberProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "primary_patient_id", nullable = false)
    private Long primaryPatientId;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(length = 10)
    private String gender;

    @Column(name = "relationship_to_primary", length = 50)
    private String relationshipToPrimary; // SON, DAUGHTER, SPOUSE, PARENT, etc.

    // Email and phone for NOTIFICATIONS ONLY - NOT for authentication
    @Column(length = 255)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
