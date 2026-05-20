package solutions.valleytech.medaura.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import solutions.valleytech.medaura.common.exception.ResourceNotFoundException;
import solutions.valleytech.medaura.user.dto.CreateFamilyMemberRequest;
import solutions.valleytech.medaura.user.dto.FamilyMemberProfileDTO;
import solutions.valleytech.medaura.user.entity.FamilyMemberProfile;
import solutions.valleytech.medaura.user.entity.Patient;
import solutions.valleytech.medaura.user.repository.FamilyMemberProfileRepository;
import solutions.valleytech.medaura.user.repository.PatientRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing family member profiles
 * 
 * Family members are NOT users - they cannot log in.
 * All operations are performed by the primary patient who owns these profiles.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FamilyMemberService {

    private final FamilyMemberProfileRepository familyMemberRepository;
    private final PatientRepository patientRepository;

    /**
     * Create a family member profile for a primary patient
     */
    @Transactional
    public FamilyMemberProfileDTO createFamilyMember(Long primaryPatientId, CreateFamilyMemberRequest request) {
        log.info("Creating family member profile for patient ID: {}", primaryPatientId);

        // Verify primary patient exists
        if (!patientRepository.existsById(primaryPatientId)) {
            throw new ResourceNotFoundException("Patient", "id", primaryPatientId);
        }

        FamilyMemberProfile profile = new FamilyMemberProfile();
        profile.setPrimaryPatientId(primaryPatientId);
        profile.setFirstName(request.getFirstName());
        profile.setLastName(request.getLastName());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());
        profile.setRelationshipToPrimary(request.getRelationshipToPrimary());
        profile.setEmail(request.getEmail());
        profile.setPhone(request.getPhone());

        FamilyMemberProfile saved = familyMemberRepository.save(profile);
        log.info("Family member profile created with ID: {} for patient ID: {}", saved.getId(), primaryPatientId);

        return toDTO(saved);
    }

    /**
     * Get all family member profiles for a primary patient
     */
    @Transactional(readOnly = true)
    public List<FamilyMemberProfileDTO> getFamilyMembers(Long primaryPatientId) {
        log.debug("Fetching family members for patient ID: {}", primaryPatientId);

        return familyMemberRepository.findByPrimaryPatientId(primaryPatientId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get a specific family member profile
     */
    @Transactional(readOnly = true)
    public FamilyMemberProfileDTO getFamilyMember(Long primaryPatientId, Long familyMemberId) {
        log.debug("Fetching family member ID: {} for patient ID: {}", familyMemberId, primaryPatientId);

        FamilyMemberProfile profile = familyMemberRepository.findById(familyMemberId)
                .orElseThrow(() -> new ResourceNotFoundException("FamilyMemberProfile", "id", familyMemberId));

        // Verify ownership
        if (!profile.getPrimaryPatientId().equals(primaryPatientId)) {
            throw new ResourceNotFoundException("FamilyMemberProfile not found for this patient");
        }

        return toDTO(profile);
    }

    /**
     * Update a family member profile
     */
    @Transactional
    public FamilyMemberProfileDTO updateFamilyMember(Long primaryPatientId, Long familyMemberId,
            CreateFamilyMemberRequest request) {
        log.info("Updating family member ID: {} for patient ID: {}", familyMemberId, primaryPatientId);

        FamilyMemberProfile profile = familyMemberRepository.findById(familyMemberId)
                .orElseThrow(() -> new ResourceNotFoundException("FamilyMemberProfile", "id", familyMemberId));

        // Verify ownership
        if (!profile.getPrimaryPatientId().equals(primaryPatientId)) {
            throw new ResourceNotFoundException("FamilyMemberProfile not found for this patient");
        }

        profile.setFirstName(request.getFirstName());
        profile.setLastName(request.getLastName());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());
        profile.setRelationshipToPrimary(request.getRelationshipToPrimary());
        profile.setEmail(request.getEmail());
        profile.setPhone(request.getPhone());

        FamilyMemberProfile updated = familyMemberRepository.save(profile);
        log.info("Family member profile updated: {}", familyMemberId);

        return toDTO(updated);
    }

    /**
     * Delete a family member profile
     */
    @Transactional
    public void deleteFamilyMember(Long primaryPatientId, Long familyMemberId) {
        log.info("Deleting family member ID: {} for patient ID: {}", familyMemberId, primaryPatientId);

        FamilyMemberProfile profile = familyMemberRepository.findById(familyMemberId)
                .orElseThrow(() -> new ResourceNotFoundException("FamilyMemberProfile", "id", familyMemberId));

        // Verify ownership
        if (!profile.getPrimaryPatientId().equals(primaryPatientId)) {
            throw new ResourceNotFoundException("FamilyMemberProfile not found for this patient");
        }

        familyMemberRepository.delete(profile);
        log.info("Family member profile deleted: {}", familyMemberId);
    }

    /**
     * Convert entity to DTO
     */
    private FamilyMemberProfileDTO toDTO(FamilyMemberProfile profile) {
        FamilyMemberProfileDTO dto = new FamilyMemberProfileDTO();
        dto.setId(profile.getId());
        dto.setPrimaryPatientId(profile.getPrimaryPatientId());
        dto.setFirstName(profile.getFirstName());
        dto.setLastName(profile.getLastName());
        dto.setDateOfBirth(profile.getDateOfBirth());
        dto.setGender(profile.getGender());
        dto.setRelationshipToPrimary(profile.getRelationshipToPrimary());
        dto.setEmail(profile.getEmail());
        dto.setPhone(profile.getPhone());
        dto.setCreatedAt(profile.getCreatedAt());
        dto.setUpdatedAt(profile.getUpdatedAt());
        return dto;
    }
}
