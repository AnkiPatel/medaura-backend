package solutions.valleytech.medaura.user.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * GP (General Practitioner) entity - extends User
 * Supports both primary GPs and GP staff members
 */
@Entity
@Table(name = "gps")
@DiscriminatorValue("GP")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class GP extends User {

    @Column(name = "full_official_name", nullable = false)
    private String fullOfficialName;

    @Column(length = 100)
    private String specialization;

    @Column(name = "experience_years")
    private Integer experienceYears;

    @Column(name = "external_id", length = 100)
    private String externalId;

    @Column(name = "location_lat", precision = 10, scale = 8)
    private BigDecimal locationLat;

    @Column(name = "location_lng", precision = 11, scale = 8)
    private BigDecimal locationLng;

    @Column(name = "short_bio", columnDefinition = "TEXT")
    private String shortBio;

    @Column(name = "profile_photo", length = 500)
    private String profilePhoto; // S3 URL

    @Column(nullable = false, length = 20)
    private String category; // PRIMARY or SECONDARY

    @Column(name = "parent_gp_id")
    private Long parentGpId; // For GP_STAFF, links to primary GP
}
