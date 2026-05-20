package solutions.valleytech.medaura.common.enums;

/**
 * User roles in the Medaura platform
 * 
 * 4 Authentication Roles (not 5 - family members are profiles, not users):
 * - ADMIN: Platform operations and GP registration
 * - PATIENT: Service consumer, can book for self and manage family member
 * profiles
 * - GP: Service provider (PRIMARY category)
 * - GP_STAFF: Staff member acting on behalf of GP (SECONDARY category)
 * 
 * Note: Family members are NOT users - they are profiles managed by primary
 * patients.
 * See: family_member_profiles table and FamilyMemberProfile entity.
 */
public enum UserRole {
    ADMIN,
    PATIENT,
    GP,
    GP_STAFF
}
