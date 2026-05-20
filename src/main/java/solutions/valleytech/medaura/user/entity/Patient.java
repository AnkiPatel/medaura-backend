package solutions.valleytech.medaura.user.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Patient entity - extends User
 * Represents authenticated patient users only
 * 
 * Note: Family members are NOT patients - they are profiles managed by
 * patients.
 * See: FamilyMemberProfile entity for family member data.
 */
@Entity
@Table(name = "patients")
@DiscriminatorValue("PATIENT")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Patient extends User {

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(length = 10)
    private String gender;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(name = "profile_picture", length = 500)
    private String profilePicture; // S3 URL
}
