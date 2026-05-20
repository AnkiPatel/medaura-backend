package solutions.valleytech.medaura.user.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import solutions.valleytech.medaura.common.exception.ResourceNotFoundException;
import solutions.valleytech.medaura.user.dto.CreateFamilyMemberRequest;
import solutions.valleytech.medaura.user.dto.FamilyMemberProfileDTO;
import solutions.valleytech.medaura.user.entity.FamilyMemberProfile;
import solutions.valleytech.medaura.user.repository.FamilyMemberProfileRepository;
import solutions.valleytech.medaura.user.repository.PatientRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FamilyMemberServiceTest {

    @Mock
    private FamilyMemberProfileRepository familyMemberRepository;

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private FamilyMemberService familyMemberService;

    private static final Long PATIENT_ID = 1L;
    private static final Long OTHER_PATIENT_ID = 99L;
    private static final Long FAMILY_MEMBER_ID = 10L;

    private CreateFamilyMemberRequest validRequest;
    private FamilyMemberProfile savedProfile;

    @BeforeEach
    void setUp() {
        validRequest = new CreateFamilyMemberRequest();
        validRequest.setFirstName("Jane");
        validRequest.setLastName("Doe");
        validRequest.setDateOfBirth(LocalDate.of(2010, 5, 15));
        validRequest.setGender("FEMALE");
        validRequest.setRelationshipToPrimary("DAUGHTER");
        validRequest.setEmail("jane@example.com");
        validRequest.setPhone("1234567890");

        savedProfile = new FamilyMemberProfile();
        savedProfile.setId(FAMILY_MEMBER_ID);
        savedProfile.setPrimaryPatientId(PATIENT_ID);
        savedProfile.setFirstName("Jane");
        savedProfile.setLastName("Doe");
        savedProfile.setDateOfBirth(LocalDate.of(2010, 5, 15));
        savedProfile.setGender("FEMALE");
        savedProfile.setRelationshipToPrimary("DAUGHTER");
        savedProfile.setEmail("jane@example.com");
        savedProfile.setPhone("1234567890");
        savedProfile.setCreatedAt(LocalDateTime.now());
        savedProfile.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("createFamilyMember returns DTO with correct fields when patient exists")
    void createFamilyMemberReturnsCorrectDto() {
        when(patientRepository.existsById(PATIENT_ID)).thenReturn(true);
        when(familyMemberRepository.save(any(FamilyMemberProfile.class))).thenReturn(savedProfile);

        FamilyMemberProfileDTO result = familyMemberService.createFamilyMember(PATIENT_ID, validRequest);

        assertThat(result.getId()).isEqualTo(FAMILY_MEMBER_ID);
        assertThat(result.getPrimaryPatientId()).isEqualTo(PATIENT_ID);
        assertThat(result.getFirstName()).isEqualTo("Jane");
        assertThat(result.getLastName()).isEqualTo("Doe");
        assertThat(result.getRelationshipToPrimary()).isEqualTo("DAUGHTER");
        verify(familyMemberRepository).save(any(FamilyMemberProfile.class));
    }

    @Test
    @DisplayName("createFamilyMember throws ResourceNotFoundException when patient does not exist")
    void createFamilyMemberThrowsWhenPatientNotFound() {
        when(patientRepository.existsById(PATIENT_ID)).thenReturn(false);

        assertThatThrownBy(() -> familyMemberService.createFamilyMember(PATIENT_ID, validRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Patient");

        verify(familyMemberRepository, never()).save(any());
    }

    @Test
    @DisplayName("getFamilyMembers returns list of DTOs for given patient")
    void getFamilyMembersReturnsList() {
        when(familyMemberRepository.findByPrimaryPatientId(PATIENT_ID))
                .thenReturn(List.of(savedProfile));

        List<FamilyMemberProfileDTO> result = familyMemberService.getFamilyMembers(PATIENT_ID);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFirstName()).isEqualTo("Jane");
    }

    @Test
    @DisplayName("getFamilyMembers returns empty list when no family members exist")
    void getFamilyMembersReturnsEmptyList() {
        when(familyMemberRepository.findByPrimaryPatientId(PATIENT_ID))
                .thenReturn(Collections.emptyList());

        List<FamilyMemberProfileDTO> result = familyMemberService.getFamilyMembers(PATIENT_ID);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getFamilyMember returns DTO when family member belongs to patient")
    void getFamilyMemberReturnsDtoForOwner() {
        when(familyMemberRepository.findById(FAMILY_MEMBER_ID)).thenReturn(Optional.of(savedProfile));

        FamilyMemberProfileDTO result = familyMemberService.getFamilyMember(PATIENT_ID, FAMILY_MEMBER_ID);

        assertThat(result.getId()).isEqualTo(FAMILY_MEMBER_ID);
        assertThat(result.getPrimaryPatientId()).isEqualTo(PATIENT_ID);
    }

    @Test
    @DisplayName("getFamilyMember throws ResourceNotFoundException when family member not found")
    void getFamilyMemberThrowsWhenNotFound() {
        when(familyMemberRepository.findById(FAMILY_MEMBER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> familyMemberService.getFamilyMember(PATIENT_ID, FAMILY_MEMBER_ID))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("FamilyMemberProfile");
    }

    @Test
    @DisplayName("getFamilyMember throws ResourceNotFoundException when patient does not own the profile")
    void getFamilyMemberThrowsOnOwnershipViolation() {
        when(familyMemberRepository.findById(FAMILY_MEMBER_ID)).thenReturn(Optional.of(savedProfile));

        assertThatThrownBy(() -> familyMemberService.getFamilyMember(OTHER_PATIENT_ID, FAMILY_MEMBER_ID))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("updateFamilyMember returns updated DTO when patient owns the profile")
    void updateFamilyMemberReturnsUpdatedDto() {
        when(familyMemberRepository.findById(FAMILY_MEMBER_ID)).thenReturn(Optional.of(savedProfile));
        when(familyMemberRepository.save(any(FamilyMemberProfile.class))).thenReturn(savedProfile);

        CreateFamilyMemberRequest updateRequest = new CreateFamilyMemberRequest();
        updateRequest.setFirstName("Janet");
        updateRequest.setLastName("Doe-Updated");

        FamilyMemberProfileDTO result = familyMemberService.updateFamilyMember(
                PATIENT_ID, FAMILY_MEMBER_ID, updateRequest);

        assertThat(result).isNotNull();
        verify(familyMemberRepository).save(any(FamilyMemberProfile.class));
    }

    @Test
    @DisplayName("updateFamilyMember throws ResourceNotFoundException when patient does not own the profile")
    void updateFamilyMemberThrowsOnOwnershipViolation() {
        when(familyMemberRepository.findById(FAMILY_MEMBER_ID)).thenReturn(Optional.of(savedProfile));

        assertThatThrownBy(() -> familyMemberService.updateFamilyMember(
                OTHER_PATIENT_ID, FAMILY_MEMBER_ID, validRequest))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(familyMemberRepository, never()).save(any());
    }

    @Test
    @DisplayName("deleteFamilyMember deletes profile when patient owns it")
    void deleteFamilyMemberSucceedsForOwner() {
        when(familyMemberRepository.findById(FAMILY_MEMBER_ID)).thenReturn(Optional.of(savedProfile));

        familyMemberService.deleteFamilyMember(PATIENT_ID, FAMILY_MEMBER_ID);

        verify(familyMemberRepository).delete(savedProfile);
    }

    @Test
    @DisplayName("deleteFamilyMember throws ResourceNotFoundException when patient does not own the profile")
    void deleteFamilyMemberThrowsOnOwnershipViolation() {
        when(familyMemberRepository.findById(FAMILY_MEMBER_ID)).thenReturn(Optional.of(savedProfile));

        assertThatThrownBy(() -> familyMemberService.deleteFamilyMember(OTHER_PATIENT_ID, FAMILY_MEMBER_ID))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(familyMemberRepository, never()).delete(any());
    }
}
