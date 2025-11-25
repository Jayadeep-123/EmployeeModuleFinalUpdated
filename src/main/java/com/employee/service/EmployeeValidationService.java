package com.employee.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.employee.dto.AddressInfoDTO;
import com.employee.dto.BankInfoDTO;
import com.employee.dto.BasicInfoDTO;
import com.employee.dto.CategoryInfoDTO;
import com.employee.dto.DocumentDTO;
import com.employee.dto.EmployeeOnboardingDTO;
import com.employee.dto.FamilyInfoDTO;
import com.employee.dto.PreviousEmployerInfoDTO;
import com.employee.dto.QualificationDTO;
import com.employee.entity.BankDetails;
import com.employee.entity.EmpaddressInfo;
import com.employee.entity.EmpDetails;
import com.employee.entity.EmpDocuments;
import com.employee.entity.EmpExperienceDetails;
import com.employee.entity.EmpFamilyDetails;
import com.employee.entity.EmpPfDetails;
import com.employee.entity.EmpQualification;
import com.employee.entity.Employee;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.BloodGroupRepository;
import com.employee.repository.BuildingRepository;
import com.employee.repository.CampusRepository;
import com.employee.repository.CategoryRepository;
import com.employee.repository.CityRepository;
import com.employee.repository.CountryRepository;
import com.employee.repository.DepartmentRepository;
import com.employee.repository.DesignationRepository;
import com.employee.repository.EmpDocTypeRepository;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.EmployeeTypeRepository;
import com.employee.repository.GenderRepository;
import com.employee.repository.JoiningAsRepository;
import com.employee.repository.ModeOfHiringRepository;
import com.employee.repository.OrgBankBranchRepository;
import com.employee.repository.OrgBankRepository;
import com.employee.repository.QualificationDegreeRepository;
import com.employee.repository.QualificationRepository;
import com.employee.repository.RelationRepository;
import com.employee.repository.SkillTestDetailsRepository;
import com.employee.repository.StateRepository;
import com.employee.repository.SubjectRepository;
import com.employee.repository.WorkingModeRepository;
import com.employee.repository.EmpPaymentTypeRepository;

/**
 * Service for Employee Validation operations.
 * Contains validation methods extracted from EmployeeService for better organization.
 * 
 * This service handles:
 * - Pre-flight validation checks
 * - Onboarding data validation
 * - Prepared entities validation
 */
@Service
public class EmployeeValidationService {

    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private GenderRepository genderRepository;
    @Autowired
    private BloodGroupRepository bloodGroupRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private DesignationRepository designationRepository;
    @Autowired
    private EmployeeTypeRepository employeeTypeRepository;
    @Autowired
    private QualificationRepository qualificationRepository;
    @Autowired
    private QualificationDegreeRepository qualificationDegreeRepository;
    @Autowired
    private WorkingModeRepository workingModeRepository;
    @Autowired
    private JoiningAsRepository joiningAsRepository;
    @Autowired
    private ModeOfHiringRepository modeOfHiringRepository;
    @Autowired
    private CountryRepository countryRepository;
    @Autowired
    private StateRepository stateRepository;
    @Autowired
    private CityRepository cityRepository;
    @Autowired
    private RelationRepository relationRepository;
    @Autowired
    private EmpDocTypeRepository empDocTypeRepository;
    @Autowired
    private SubjectRepository subjectRepository;
    @Autowired
    private SkillTestDetailsRepository skillTestDetlRepository;
    @Autowired
    private CampusRepository campusRepository;
    @Autowired
    private BuildingRepository buildingRepository;
    @Autowired
    private EmpPaymentTypeRepository empPaymentTypeRepository;
    @Autowired
    private OrgBankRepository orgBankRepository;
    @Autowired
    private OrgBankBranchRepository orgBankBranchRepository;

    /**
     * Pre-flight checks: Validate data formats, lengths, and constraints that could cause runtime errors
     * This catches issues that might cause failures AFTER employee.save() (which would consume emp_id)
     * Called AFTER validateOnboardingData but BEFORE any database saves
     */
    public void performPreFlightChecks(EmployeeOnboardingDTO onboardingDTO) {
        if (onboardingDTO == null || onboardingDTO.getBasicInfo() == null) {
            return;
        }

        BasicInfoDTO basicInfo = onboardingDTO.getBasicInfo();

        if (basicInfo.getFirstName() != null && basicInfo.getFirstName().length() > 50) {
            throw new ResourceNotFoundException("First Name cannot exceed 50 characters");
        }

        if (basicInfo.getLastName() != null && basicInfo.getLastName().length() > 50) {
            throw new ResourceNotFoundException("Last Name cannot exceed 50 characters");
        }

        // Email validation - email goes to EmpDetails.personal_email only (not Employee entity)
        if (basicInfo.getEmail() != null && basicInfo.getEmail().length() > 50) {
            throw new ResourceNotFoundException("Email cannot exceed 50 characters");
        }

        String username = (basicInfo.getFirstName() + "." + basicInfo.getLastName()).toLowerCase();
        if (username.length() > 50) {
            username = username.substring(0, 50);
        }

        if (onboardingDTO.getAddressInfo() != null) {
            if (onboardingDTO.getAddressInfo().getCurrentAddress() != null) {
                AddressInfoDTO.AddressDTO current = onboardingDTO.getAddressInfo().getCurrentAddress();
                if (current.getPin() != null && current.getPin().length() > 10) {
                    throw new ResourceNotFoundException("PIN code cannot exceed 10 characters");
                }
                if (current.getName() != null && current.getName().length() > 50) {
                    throw new ResourceNotFoundException("Address name cannot exceed 50 characters");
                }
            }
            if (onboardingDTO.getAddressInfo().getPermanentAddress() != null) {
                AddressInfoDTO.AddressDTO permanent = onboardingDTO.getAddressInfo().getPermanentAddress();
                if (permanent.getPin() != null && permanent.getPin().length() > 10) {
                    throw new ResourceNotFoundException("PIN code cannot exceed 10 characters");
                }
                if (permanent.getName() != null && permanent.getName().length() > 50) {
                    throw new ResourceNotFoundException("Address name cannot exceed 50 characters");
                }
            }
        }

        if (onboardingDTO.getBankInfo() != null) {
            if (onboardingDTO.getBankInfo().getPersonalAccount() != null
                    && onboardingDTO.getBankInfo().getPersonalAccount().getAccountNo() != null) {
                try {
                    Long.parseLong(onboardingDTO.getBankInfo().getPersonalAccount().getAccountNo());
                } catch (NumberFormatException e) {
                    throw new ResourceNotFoundException("Personal Account Number must be numeric");
                }
            }
            if (onboardingDTO.getBankInfo().getSalaryAccount() != null
                    && onboardingDTO.getBankInfo().getSalaryAccount().getAccountNo() != null) {
                try {
                    Long.parseLong(onboardingDTO.getBankInfo().getSalaryAccount().getAccountNo());
                } catch (NumberFormatException e) {
                    throw new ResourceNotFoundException("Salary Account Number must be numeric");
                }
            }
        }
    }

    /**
     * Validate all onboarding data BEFORE any database operation
     * This prevents ID consumption when validation fails
     * Call this method BEFORE saveBasicInfo to avoid consuming emp_id
     * 
     * Note: basicInfo can be null when validating only remaining tabs (e.g., in saveRemainingTabs)
     */
    public void validateOnboardingData(EmployeeOnboardingDTO onboardingDTO) {
        if (onboardingDTO == null) {
            throw new ResourceNotFoundException("Employee onboarding data is required");
        }

        BasicInfoDTO basicInfo = onboardingDTO.getBasicInfo();
        // Allow basicInfo to be null for remaining tabs validation
        // Only validate basicInfo if it's provided
        if (basicInfo != null) {

        if (basicInfo.getFirstName() == null || basicInfo.getFirstName().trim().isEmpty()) {
            throw new ResourceNotFoundException("First Name is required");
        }

        if (basicInfo.getLastName() == null || basicInfo.getLastName().trim().isEmpty()) {
            throw new ResourceNotFoundException("Last Name is required");
        }

        if (basicInfo.getDateOfJoin() == null) {
            throw new ResourceNotFoundException("Date of Join is required");
        }

        if (basicInfo.getPrimaryMobileNo() == null || basicInfo.getPrimaryMobileNo() == 0) {
            throw new ResourceNotFoundException("Primary Mobile Number is required");
        }

        // Email is optional - goes to EmpDetails.personal_email only (not Employee entity)
        // Email validation removed - personal_email is nullable in database

        if (basicInfo.getGenderId() != null) {
            genderRepository.findById(basicInfo.getGenderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Gender not found with ID: " + basicInfo.getGenderId()));
        } else {
            throw new ResourceNotFoundException("Gender ID is required (NOT NULL column)");
        }

        // Note: designationId and departmentId are now handled in CategoryInfoDTO only
        // Validation for these fields should be done when CategoryInfo is saved

        if (basicInfo.getCategoryId() != null) {
            categoryRepository.findById(basicInfo.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + basicInfo.getCategoryId()));
        } else {
            throw new ResourceNotFoundException("Category ID is required (NOT NULL column)");
        }

        if (basicInfo.getReferenceEmpId() != null && basicInfo.getReferenceEmpId() > 0) {
            employeeRepository.findByIdAndIs_active(basicInfo.getReferenceEmpId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Reference Employee not found with ID: " + basicInfo.getReferenceEmpId()));
        }

        if (basicInfo.getHiredByEmpId() != null && basicInfo.getHiredByEmpId() > 0) {
            employeeRepository.findByIdAndIs_active(basicInfo.getHiredByEmpId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Hired By Employee not found with ID: " + basicInfo.getHiredByEmpId()));
        }

        if (basicInfo.getManagerId() != null && basicInfo.getManagerId() > 0) {
            employeeRepository.findByIdAndIs_active(basicInfo.getManagerId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Manager not found with ID: " + basicInfo.getManagerId()));
        }

        if (basicInfo.getReportingManagerId() != null && basicInfo.getReportingManagerId() > 0) {
            employeeRepository.findByIdAndIs_active(basicInfo.getReportingManagerId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Reporting Manager not found with ID: " + basicInfo.getReportingManagerId()));
        }

        if (basicInfo.getReplacedByEmpId() != null && basicInfo.getReplacedByEmpId() > 0) {
            employeeRepository.findByIdAndIs_active(basicInfo.getReplacedByEmpId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("Inactive Replacement Employee not found with ID: " + basicInfo.getReplacedByEmpId() + ". Only inactive employees (is_active = 0) can be used as replacement."));
        }

        // Validate preChaitanyaId: if entered, must be an inactive employee (is_active = 0)
        if (basicInfo.getPreChaitanyaId() != null && basicInfo.getPreChaitanyaId() > 0) {
            employeeRepository.findByIdAndIs_active(basicInfo.getPreChaitanyaId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("Previous Chaitanya Employee not found with ID: " + basicInfo.getPreChaitanyaId() + ". Only inactive employees (is_active = 0) can be used as previous Chaitanya employee."));
        }

        if (basicInfo.getCampusId() != null && basicInfo.getCampusId() > 0) {
            campusRepository.findByCampusIdAndIsActive(basicInfo.getCampusId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Campus not found with ID: " + basicInfo.getCampusId()));
        }

        if (basicInfo.getEmpTypeId() != null) {
            employeeTypeRepository.findById(basicInfo.getEmpTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Employee Type not found with ID: " + basicInfo.getEmpTypeId()));
        }

        // Note: qualificationId is now passed from BasicInfoDTO (not from qualification tab's isHighest)
        if (basicInfo.getQualificationId() != null) {
            qualificationRepository.findById(basicInfo.getQualificationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Qualification not found with ID: " + basicInfo.getQualificationId()));
        }

        if (basicInfo.getEmpWorkModeId() != null) {
            workingModeRepository.findById(basicInfo.getEmpWorkModeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Working Mode not found with ID: " + basicInfo.getEmpWorkModeId()));
        }

        if (basicInfo.getJoinTypeId() != null) {
            joiningAsRepository.findById(basicInfo.getJoinTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Join Type not found with ID: " + basicInfo.getJoinTypeId()));

            // If joinTypeId = 3 (Replacement), replacedByEmpId is MANDATORY
            if (basicInfo.getJoinTypeId() == 3) {
                if (basicInfo.getReplacedByEmpId() == null || basicInfo.getReplacedByEmpId() <= 0) {
                    throw new ResourceNotFoundException(
                            "replacedByEmpId is required when joinTypeId is 3 (Replacement). Please provide a valid replacement employee ID.");
                }
            }
        }

        if (basicInfo.getModeOfHiringId() != null) {
            modeOfHiringRepository.findById(basicInfo.getModeOfHiringId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mode of Hiring not found with ID: " + basicInfo.getModeOfHiringId()));
        }

        // Validate BloodGroup ID (REQUIRED - NOT NULL column in EmpDetails)
        if (basicInfo.getBloodGroupId() == null) {
            throw new ResourceNotFoundException("BloodGroup ID is required (NOT NULL column)");
        }
        bloodGroupRepository.findByIdAndIsActive(basicInfo.getBloodGroupId(), 1)
                .orElseThrow(() -> new ResourceNotFoundException("Active BloodGroup not found with ID: " + basicInfo.getBloodGroupId()));

        // Validate Caste ID (REQUIRED - NOT NULL column in EmpDetails)
        if (basicInfo.getCasteId() == null) {
            throw new ResourceNotFoundException("Caste ID is required (NOT NULL column)");
        }
        // Note: Caste validation will be done in entity preparation as casteRepository is not available in validation service
        // This check ensures the field is provided

        // Validate Religion ID (REQUIRED - NOT NULL column in EmpDetails)
        if (basicInfo.getReligionId() == null) {
            throw new ResourceNotFoundException("Religion ID is required (NOT NULL column)");
        }
        // Note: Religion validation will be done in entity preparation as religionRepository is not available in validation service
        // This check ensures the field is provided

        // Validate MaritalStatus ID (REQUIRED - NOT NULL column in EmpDetails)
        if (basicInfo.getMaritalStatusId() == null) {
            throw new ResourceNotFoundException("MaritalStatus ID is required (NOT NULL column)");
        }
        // Note: MaritalStatus validation will be done in entity preparation as maritalStatusRepository is not available in validation service
        // This check ensures the field is provided

        // Validate Emergency Relation ID (OPTIONAL - can be null)
        if (basicInfo.getEmergencyRelationId() != null && basicInfo.getEmergencyRelationId() > 0) {
            relationRepository.findById(basicInfo.getEmergencyRelationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Emergency Relation not found with ID: " + basicInfo.getEmergencyRelationId()));
        }

        // Validate Emergency Phone Number (REQUIRED - NOT NULL column in EmpDetails)
        if (basicInfo.getEmergencyPhNo() == null || basicInfo.getEmergencyPhNo().trim().isEmpty()) {
            throw new ResourceNotFoundException("Emergency contact phone number (emergencyPhNo) is required (NOT NULL column)");
        }

        // Validate Aadhaar Number format IF provided (optional field)
        if (basicInfo.getAadharNum() != null && !basicInfo.getAadharNum().trim().isEmpty()) {
            String aadhar = basicInfo.getAadharNum().trim();
            
            // Layer 1: Format validation - must be exactly 12 numeric digits
            if (!aadhar.matches("^[0-9]{12}$")) {
                throw new ResourceNotFoundException("Aadhaar must be exactly 12 numeric digits. Please remove any spaces, dashes, or special characters.");
            }
            
            // Layer 2: Verhoeff algorithm validation - checks mathematical validity
            if (!isValidAadhaar(aadhar)) {
                throw new ResourceNotFoundException("Invalid Aadhaar number format. Please verify the Aadhaar number and try again.");
            }
        }

        // Validate tempPayrollId against SkillTestDetl table if provided
        if (basicInfo.getTempPayrollId() != null && !basicInfo.getTempPayrollId().trim().isEmpty()) {
            skillTestDetlRepository.findByTempPayrollId(basicInfo.getTempPayrollId())
                    .orElseThrow(() -> new ResourceNotFoundException("Temp Payroll ID not found in Skill Test Details: " + basicInfo.getTempPayrollId() + ". Please provide a valid temp payroll ID."));

            // Note: We no longer throw error if temp_payroll_id already exists
            // The onboardEmployee method will handle both INSERT (new employee) and UPDATE (existing employee) cases
        }
        } // End of basicInfo validation block - allow null basicInfo for remaining tabs validation

        // Validate remaining tabs (address, family, previous employer, qualification, documents, category info, bank info)
        // These validations run regardless of whether basicInfo is present
        if (onboardingDTO.getAddressInfo() != null) {
            AddressInfoDTO addressInfo = onboardingDTO.getAddressInfo();

            if (addressInfo.getCurrentAddress() != null) {
                if (addressInfo.getCurrentAddress().getCityId() != null) {
                    cityRepository.findById(addressInfo.getCurrentAddress().getCityId())
                            .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + addressInfo.getCurrentAddress().getCityId()));
                }
                if (addressInfo.getCurrentAddress().getStateId() != null) {
                    stateRepository.findById(addressInfo.getCurrentAddress().getStateId())
                            .orElseThrow(() -> new ResourceNotFoundException("State not found with ID: " + addressInfo.getCurrentAddress().getStateId()));
                }
                if (addressInfo.getCurrentAddress().getCountryId() != null) {
                    countryRepository.findById(addressInfo.getCurrentAddress().getCountryId())
                            .orElseThrow(() -> new ResourceNotFoundException("Country not found with ID: " + addressInfo.getCurrentAddress().getCountryId()));
                }
            }
        }

        // Only validate permanent address if permanentAddressSameAsCurrent is NOT true
        // If permanentAddressSameAsCurrent = true, permanent address is ignored (can be null/empty)
        if (onboardingDTO.getAddressInfo() != null 
                && !Boolean.TRUE.equals(onboardingDTO.getAddressInfo().getPermanentAddressSameAsCurrent())
                && onboardingDTO.getAddressInfo().getPermanentAddress() != null) {
            AddressInfoDTO addressInfo = onboardingDTO.getAddressInfo();
            if (addressInfo.getPermanentAddress().getCityId() != null) {
                cityRepository.findById(addressInfo.getPermanentAddress().getCityId())
                        .orElseThrow(() -> new ResourceNotFoundException("Permanent Address City not found with ID: " + addressInfo.getPermanentAddress().getCityId()));
            }
            if (addressInfo.getPermanentAddress().getStateId() != null) {
                stateRepository.findById(addressInfo.getPermanentAddress().getStateId())
                        .orElseThrow(() -> new ResourceNotFoundException("Permanent Address State not found with ID: " + addressInfo.getPermanentAddress().getStateId()));
            }
            if (addressInfo.getPermanentAddress().getCountryId() != null) {
                countryRepository.findById(addressInfo.getPermanentAddress().getCountryId())
                        .orElseThrow(() -> new ResourceNotFoundException("Permanent Address Country not found with ID: " + addressInfo.getPermanentAddress().getCountryId()));
            }
        }

        // Validate Family Group Photo document type if provided
        if (onboardingDTO.getFamilyInfo() != null && onboardingDTO.getFamilyInfo().getFamilyGroupPhotoPath() != null
                && !onboardingDTO.getFamilyInfo().getFamilyGroupPhotoPath().trim().isEmpty()) {
            // Validate that Family Group Photo document type exists by name
            empDocTypeRepository.findByDocNameAndIsActive("Family Group Photo", 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Family Group Photo document type not found or inactive in document type master. Please ensure the document type is configured and active."));
        }

        if (onboardingDTO.getFamilyInfo() != null && onboardingDTO.getFamilyInfo().getFamilyMembers() != null) {
            for (FamilyInfoDTO.FamilyMemberDTO member : onboardingDTO.getFamilyInfo().getFamilyMembers()) {
                if (member == null) continue;

                if (member.getRelationId() == null) {
                    throw new ResourceNotFoundException("Relation ID is required for family member: " + member.getFirstName());
                }

                relationRepository.findById(member.getRelationId())
                        .orElseThrow(() -> new ResourceNotFoundException("Relation not found with ID: " + member.getRelationId() + " for family member: " + member.getFirstName()));

                // Gender validation: For Father (relationId=1) and Mother (relationId=2), gender is auto-set by backend
                // For other relations, genderId is required from DTO
                if (member.getRelationId() != 1 && member.getRelationId() != 2) {
                    if (member.getGenderId() == null) {
                        throw new ResourceNotFoundException("Gender ID is required for family member: " + member.getFirstName() +
                                " (relationId: " + member.getRelationId() + "). Gender is only auto-set for Father and Mother.");
                    }
                    genderRepository.findById(member.getGenderId())
                            .orElseThrow(() -> new ResourceNotFoundException("Gender not found with ID: " + member.getGenderId() + " for family member: " + member.getFirstName()));
                }
                // Note: For Father (relationId=1) and Mother (relationId=2), genderId from DTO is ignored - backend auto-sets it

                if (member.getBloodGroupId() == null) {
                    throw new ResourceNotFoundException("Blood Group ID is required for family member: " + member.getFirstName());
                }
                bloodGroupRepository.findByIdAndIsActive(member.getBloodGroupId(), 1)
                        .orElseThrow(() -> new ResourceNotFoundException("Active Blood Group not found with ID: " + member.getBloodGroupId() + " for family member: " + member.getFirstName()));

                if (member.getNationality() == null || member.getNationality().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Nationality is required for family member: " + member.getFirstName());
                }

                if (member.getOccupation() == null || member.getOccupation().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Occupation is required for family member: " + member.getFirstName());
                }
            }
        }

        if (onboardingDTO.getPreviousEmployerInfo() != null && onboardingDTO.getPreviousEmployerInfo().getPreviousEmployers() != null) {
            for (PreviousEmployerInfoDTO.EmployerDetailsDTO employer : onboardingDTO.getPreviousEmployerInfo().getPreviousEmployers()) {
                if (employer == null) continue;

                if (employer.getCompanyName() == null || employer.getCompanyName().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Company Name is required for previous employer");
                }
                if (employer.getFromDate() == null) {
                    throw new ResourceNotFoundException("From Date is required for previous employer: " + employer.getCompanyName());
                }
                if (employer.getToDate() == null) {
                    throw new ResourceNotFoundException("To Date is required for previous employer: " + employer.getCompanyName());
                }
                if (employer.getDesignation() == null || employer.getDesignation().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Designation is required for previous employer: " + employer.getCompanyName());
                }
                if (employer.getLeavingReason() == null || employer.getLeavingReason().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Leaving Reason is required for previous employer: " + employer.getCompanyName());
                }
                if (employer.getNatureOfDuties() == null || employer.getNatureOfDuties().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Nature of Duties is required for previous employer: " + employer.getCompanyName());
                }
                if (employer.getCompanyAddressLine1() == null || employer.getCompanyAddressLine1().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Company Address Line 1 is required for previous employer: " + employer.getCompanyName());
                }
            }
        }

        if (onboardingDTO.getQualification() != null && onboardingDTO.getQualification().getQualifications() != null) {
            // Note: isHighest flag validation removed - qualification_id is now set from BasicInfoDTO.qualificationId

            for (QualificationDTO.QualificationDetailsDTO qual : onboardingDTO.getQualification().getQualifications()) {
                if (qual == null) continue;

                if (qual.getQualificationId() != null) {
                    qualificationRepository.findById(qual.getQualificationId())
                            .orElseThrow(() -> new ResourceNotFoundException("Qualification not found with ID: " + qual.getQualificationId()));
                }
                if (qual.getQualificationDegreeId() != null) {
                    qualificationDegreeRepository.findById(qual.getQualificationDegreeId())
                            .orElseThrow(() -> new ResourceNotFoundException("Qualification Degree not found with ID: " + qual.getQualificationDegreeId()));
                }
            }
        }

        if (onboardingDTO.getDocuments() != null && onboardingDTO.getDocuments().getDocuments() != null) {
            for (DocumentDTO.DocumentDetailsDTO doc : onboardingDTO.getDocuments().getDocuments()) {
                if (doc == null) continue;

                if (doc.getDocTypeId() == null) {
                    throw new ResourceNotFoundException("Document Type ID is required for document");
                }
                empDocTypeRepository.findById(doc.getDocTypeId())
                        .orElseThrow(() -> new ResourceNotFoundException("Document Type not found with ID: " + doc.getDocTypeId()));
            }
        }

        if (onboardingDTO.getCategoryInfo() != null) {
            CategoryInfoDTO categoryInfo = onboardingDTO.getCategoryInfo();

            if (categoryInfo.getEmployeeTypeId() != null) {
                employeeTypeRepository.findById(categoryInfo.getEmployeeTypeId())
                        .orElseThrow(() -> new ResourceNotFoundException("Employee Type not found with ID: " + categoryInfo.getEmployeeTypeId()));
            }
            if (categoryInfo.getDepartmentId() != null) {
                departmentRepository.findById(categoryInfo.getDepartmentId())
                        .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + categoryInfo.getDepartmentId()));
            }
            if (categoryInfo.getDesignationId() != null) {
                designationRepository.findById(categoryInfo.getDesignationId())
                        .orElseThrow(() -> new ResourceNotFoundException("Designation not found with ID: " + categoryInfo.getDesignationId()));
            }
            if (categoryInfo.getSubjectId() != null && categoryInfo.getSubjectId() > 0) {
                subjectRepository.findById(categoryInfo.getSubjectId())
                        .orElseThrow(() -> new ResourceNotFoundException("Subject not found with ID: " + categoryInfo.getSubjectId()));
            }
        }

        if (onboardingDTO.getBankInfo() != null) {
            BankInfoDTO bankInfo = onboardingDTO.getBankInfo();

            if (bankInfo.getPaymentTypeId() != null && bankInfo.getPaymentTypeId() > 0) {
                empPaymentTypeRepository.findByIdAndIsActive(bankInfo.getPaymentTypeId(), 1)
                        .orElseThrow(() -> new ResourceNotFoundException("Active Payment Type not found with ID: " + bankInfo.getPaymentTypeId()));
            }

            if (bankInfo.getPersonalAccount() != null) {
                if (bankInfo.getPersonalAccount().getAccountNo() == null || bankInfo.getPersonalAccount().getAccountNo().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Personal Account Number is required");
                }
                try {
                    Long.parseLong(bankInfo.getPersonalAccount().getAccountNo());
                } catch (NumberFormatException e) {
                    throw new ResourceNotFoundException("Personal Account Number must be numeric");
                }
                if (bankInfo.getPersonalAccount().getIfscCode() == null || bankInfo.getPersonalAccount().getIfscCode().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Personal Account IFSC Code is required");
                }
                if (bankInfo.getPersonalAccount().getAccountHolderName() == null || bankInfo.getPersonalAccount().getAccountHolderName().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Personal Account Holder Name is required");
                }
            }

            if (bankInfo.getSalaryAccount() != null) {
                if (bankInfo.getBankId() != null && bankInfo.getBankId() > 0) {
                    orgBankRepository.findById(bankInfo.getBankId())
                            .orElseThrow(() -> new ResourceNotFoundException("Organization Bank not found with ID: " + bankInfo.getBankId()));
                }
                // Validate bank branch: either ID or name can be provided, but not both
                if (bankInfo.getBankBranchId() != null && bankInfo.getBankBranchId() > 0 
                        && bankInfo.getBankBranchName() != null && !bankInfo.getBankBranchName().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Please provide either bankBranchId OR bankBranchName, not both.");
                }
                if (bankInfo.getBankBranchId() != null && bankInfo.getBankBranchId() > 0) {
                    orgBankBranchRepository.findById(bankInfo.getBankBranchId())
                            .orElseThrow(() -> new ResourceNotFoundException("Organization Bank Branch not found with ID: " + bankInfo.getBankBranchId()));
                }
                // If bankBranchName is provided, no validation needed - it will be stored directly
                if (bankInfo.getSalaryAccount().getAccountNo() == null || bankInfo.getSalaryAccount().getAccountNo().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Salary Account Number is required");
                }
                try {
                    Long.parseLong(bankInfo.getSalaryAccount().getAccountNo());
                } catch (NumberFormatException e) {
                    throw new ResourceNotFoundException("Salary Account Number must be numeric");
                }
                if (bankInfo.getSalaryAccount().getIfscCode() == null || bankInfo.getSalaryAccount().getIfscCode().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Salary Account IFSC Code is required");
                }
                if (bankInfo.getSalaryAccount().getAccountHolderName() == null || bankInfo.getSalaryAccount().getAccountHolderName().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Salary Account Holder Name is required");
                }
            }
        }
    }

    /**
     * Validate all prepared entities before saving to catch any issues before ID consumption
     * This is the FINAL check before employee.save() consumes a sequence number
     */
    public void validatePreparedEntities(Employee employee, EmpDetails empDetails, EmpPfDetails empPfDetails,
            List<EmpaddressInfo> addressEntities, List<EmpFamilyDetails> familyEntities,
            List<EmpExperienceDetails> experienceEntities, List<EmpQualification> qualificationEntities,
            List<EmpDocuments> documentEntities, List<BankDetails> bankEntities) {

        if (employee == null) {
            throw new ResourceNotFoundException("Employee entity cannot be null");
        }

        if (employee.getFirst_name() == null || employee.getFirst_name().trim().isEmpty()) {
            throw new ResourceNotFoundException("Employee first name is required");
        }

        if (employee.getLast_name() == null || employee.getLast_name().trim().isEmpty()) {
            throw new ResourceNotFoundException("Employee last name is required");
        }

        // Email validation removed - email is not stored in Employee entity

        if (employee.getCreated_by() == null || employee.getCreated_by() <= 0) {
            throw new ResourceNotFoundException("Employee created_by must be set (NOT NULL column)");
        }

        if (empDetails == null) {
            throw new ResourceNotFoundException("EmpDetails entity cannot be null");
        }

        if (empDetails.getCreated_by() == null || empDetails.getCreated_by() <= 0) {
            empDetails.setCreated_by(employee.getCreated_by());
        }

        if (empDetails.getEmergency_ph_no() == null || empDetails.getEmergency_ph_no().trim().isEmpty()) {
            throw new ResourceNotFoundException("EmpDetails: Emergency Phone Number is required (NOT NULL column)");
        }

        if (empPfDetails != null && (empPfDetails.getCreated_by() == null || empPfDetails.getCreated_by() <= 0)) {
            empPfDetails.setCreated_by(employee.getCreated_by());
        }

        for (EmpaddressInfo addr : addressEntities) {
            if (addr.getEmp_id() == null) {
                throw new ResourceNotFoundException("Address entity must have emp_id reference");
            }
            if (addr.getCreated_by() == null || addr.getCreated_by() <= 0) {
                addr.setCreated_by(employee.getCreated_by());
            }
            if (addr.getCountry_id() == null) {
                throw new ResourceNotFoundException("Address: Country ID is required (NOT NULL column)");
            }
            if (addr.getState_id() == null) {
                throw new ResourceNotFoundException("Address: State ID is required (NOT NULL column)");
            }
            if (addr.getCity_id() == null) {
                throw new ResourceNotFoundException("Address: City ID is required (NOT NULL column)");
            }
        }

        for (EmpFamilyDetails family : familyEntities) {
            if (family.getEmp_id() == null) {
                throw new ResourceNotFoundException("Family entity must have emp_id reference");
            }
            if (family.getCreated_by() == null || family.getCreated_by() <= 0) {
                family.setCreated_by(employee.getCreated_by());
            }
            if (family.getFirst_name() == null || family.getFirst_name().trim().isEmpty()) {
                throw new ResourceNotFoundException("Family: First Name is required (NOT NULL column)");
            }
            if (family.getLast_name() == null || family.getLast_name().trim().isEmpty()) {
                throw new ResourceNotFoundException("Family: Last Name is required (NOT NULL column)");
            }
            if (family.getOccupation() == null || family.getOccupation().trim().isEmpty()) {
                throw new ResourceNotFoundException("Family: Occupation is required (NOT NULL column)");
            }
            if (family.getGender_id() == null) {
                throw new ResourceNotFoundException("Family: Gender ID is required (NOT NULL column)");
            }
            if (family.getBlood_group_id() == null) {
                throw new ResourceNotFoundException("Family: Blood Group ID is required (NOT NULL column)");
            }
            if (family.getNationality() == null || family.getNationality().trim().isEmpty()) {
                throw new ResourceNotFoundException("Family: Nationality is required (NOT NULL column)");
            }
            if (family.getRelation_id() == null) {
                throw new ResourceNotFoundException("Family: Relation ID is required (NOT NULL column)");
            }
        }

        for (EmpExperienceDetails exp : experienceEntities) {
            if (exp.getEmployee_id() == null) {
                throw new ResourceNotFoundException("Experience entity must have employee_id reference");
            }
            if (exp.getCreated_by() == null || exp.getCreated_by() <= 0) {
                exp.setCreated_by(employee.getCreated_by());
            }
            if (exp.getPre_organigation_name() == null || exp.getPre_organigation_name().trim().isEmpty()) {
                throw new ResourceNotFoundException("Experience: Company Name is required (NOT NULL column)");
            }
            if (exp.getPre_organigation_name() != null && exp.getPre_organigation_name().length() > 50) {
                throw new ResourceNotFoundException("Experience: Company Name cannot exceed 50 characters. Current length: " + exp.getPre_organigation_name().length());
            }
            if (exp.getDate_of_join() == null) {
                throw new ResourceNotFoundException("Experience: From Date is required (NOT NULL column)");
            }
            if (exp.getDate_of_leave() == null) {
                throw new ResourceNotFoundException("Experience: To Date is required (NOT NULL column)");
            }
            if (exp.getDesignation() == null || exp.getDesignation().trim().isEmpty()) {
                throw new ResourceNotFoundException("Experience: Designation is required (NOT NULL column)");
            }
            if (exp.getDesignation() != null && exp.getDesignation().length() > 50) {
                throw new ResourceNotFoundException("Experience: Designation cannot exceed 50 characters. Current length: " + exp.getDesignation().length());
            }
            if (exp.getLeaving_reason() == null || exp.getLeaving_reason().trim().isEmpty()) {
                throw new ResourceNotFoundException("Experience: Leaving Reason is required (NOT NULL column)");
            }
            if (exp.getLeaving_reason() != null && exp.getLeaving_reason().length() > 50) {
                throw new ResourceNotFoundException("Experience: Leaving Reason cannot exceed 50 characters. Current length: " + exp.getLeaving_reason().length());
            }
            if (exp.getNature_of_duties() == null || exp.getNature_of_duties().trim().isEmpty()) {
                throw new ResourceNotFoundException("Experience: Nature of Duties is required (NOT NULL column)");
            }
            if (exp.getNature_of_duties() != null && exp.getNature_of_duties().length() > 50) {
                throw new ResourceNotFoundException("Experience: Nature of Duties cannot exceed 50 characters. Current length: " + exp.getNature_of_duties().length());
            }
            if (exp.getCompany_addr() == null || exp.getCompany_addr().trim().isEmpty()) {
                throw new ResourceNotFoundException("Experience: Company Address is required (NOT NULL column)");
            }
            if (exp.getCompany_addr() != null && exp.getCompany_addr().length() > 50) {
                throw new ResourceNotFoundException("Experience: Company Address cannot exceed 50 characters. Current length: " + exp.getCompany_addr().length());
            }
        }

        for (EmpQualification qual : qualificationEntities) {
            if (qual.getEmp_id() == null) {
                throw new ResourceNotFoundException("Qualification entity must have emp_id reference");
            }
            if (qual.getCreated_by() == null || qual.getCreated_by() <= 0) {
                qual.setCreated_by(employee.getCreated_by());
            }
        }

        for (EmpDocuments doc : documentEntities) {
            if (doc.getEmp_id() == null) {
                throw new ResourceNotFoundException("Document entity must have emp_id reference");
            }
            if (doc.getCreated_by() == null || doc.getCreated_by() <= 0) {
                doc.setCreated_by(employee.getCreated_by());
            }
        }

        for (BankDetails bank : bankEntities) {
            if (bank.getEmpId() == null) {
                throw new ResourceNotFoundException("Bank entity must have emp_id reference");
            }
            if (bank.getCreatedBy() == null || bank.getCreatedBy() <= 0) {
                bank.setCreatedBy(employee.getCreated_by());
            }
            if (bank.getAccType() == null || bank.getAccType().trim().isEmpty()) {
                throw new ResourceNotFoundException("Bank: Account Type is required (NOT NULL column)");
            }
            if (bank.getBankHolderName() == null || bank.getBankHolderName().trim().isEmpty()) {
                throw new ResourceNotFoundException("Bank: Account Holder Name is required (NOT NULL column)");
            }
            if (bank.getAccNo() == null) {
                throw new ResourceNotFoundException("Bank: Account Number is required (NOT NULL column)");
            }
            if (bank.getIfscCode() == null || bank.getIfscCode().trim().isEmpty()) {
                throw new ResourceNotFoundException("Bank: IFSC Code is required (NOT NULL column)");
            }
        }
    }

    // ============================================================================
    // TAB-BASED VALIDATION METHODS (for EmployeeBasicInfoTabService and EmployeeRemainingTabService)
    // ============================================================================

    /**
     * Validate Basic Info DTO for tab-based API
     */
    public void validateBasicInfo(BasicInfoDTO basicInfo, String tempPayrollId) {
        if (basicInfo == null) {
            throw new ResourceNotFoundException("Basic Info is required");
        }

        if (basicInfo.getFirstName() == null || basicInfo.getFirstName().trim().isEmpty()) {
            throw new ResourceNotFoundException("First Name is required");
        }

        if (basicInfo.getFirstName().length() > 50) {
            throw new ResourceNotFoundException("First Name cannot exceed 50 characters");
        }

        if (basicInfo.getLastName() == null || basicInfo.getLastName().trim().isEmpty()) {
            throw new ResourceNotFoundException("Last Name is required");
        }

        if (basicInfo.getLastName().length() > 50) {
            throw new ResourceNotFoundException("Last Name cannot exceed 50 characters");
        }

        if (basicInfo.getDateOfJoin() == null) {
            throw new ResourceNotFoundException("Date of Join is required");
        }

        if (basicInfo.getPrimaryMobileNo() == null || basicInfo.getPrimaryMobileNo() == 0) {
            throw new ResourceNotFoundException("Primary Mobile Number is required");
        }

        if (basicInfo.getEmail() != null && basicInfo.getEmail().length() > 50) {
            throw new ResourceNotFoundException("Email cannot exceed 50 characters");
        }

        if (basicInfo.getGenderId() != null) {
            genderRepository.findById(basicInfo.getGenderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Gender not found with ID: " + basicInfo.getGenderId()));
        } else {
            throw new ResourceNotFoundException("Gender ID is required (NOT NULL column)");
        }

        // Note: designationId and departmentId are now handled in CategoryInfoDTO only
        // Validation for these fields should be done when CategoryInfo is saved

        if (basicInfo.getCategoryId() != null) {
            categoryRepository.findById(basicInfo.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + basicInfo.getCategoryId()));
        } else {
            throw new ResourceNotFoundException("Category ID is required (NOT NULL column)");
        }

        if (basicInfo.getReferenceEmpId() != null && basicInfo.getReferenceEmpId() > 0) {
            employeeRepository.findByIdAndIs_active(basicInfo.getReferenceEmpId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Reference Employee not found with ID: " + basicInfo.getReferenceEmpId()));
        }

        if (basicInfo.getHiredByEmpId() != null && basicInfo.getHiredByEmpId() > 0) {
            employeeRepository.findByIdAndIs_active(basicInfo.getHiredByEmpId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Hired By Employee not found with ID: " + basicInfo.getHiredByEmpId()));
        }

        if (basicInfo.getManagerId() != null && basicInfo.getManagerId() > 0) {
            employeeRepository.findByIdAndIs_active(basicInfo.getManagerId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Manager not found with ID: " + basicInfo.getManagerId()));
        }

        if (basicInfo.getReportingManagerId() != null && basicInfo.getReportingManagerId() > 0) {
            employeeRepository.findByIdAndIs_active(basicInfo.getReportingManagerId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Reporting Manager not found with ID: " + basicInfo.getReportingManagerId()));
        }

        if (basicInfo.getReplacedByEmpId() != null && basicInfo.getReplacedByEmpId() > 0) {
            employeeRepository.findByIdAndIs_active(basicInfo.getReplacedByEmpId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("Inactive Replacement Employee not found with ID: " + basicInfo.getReplacedByEmpId() + ". Only inactive employees (is_active = 0) can be used as replacement."));
        }

        // Validate preChaitanyaId: if entered, must be an inactive employee (is_active = 0)
        if (basicInfo.getPreChaitanyaId() != null && basicInfo.getPreChaitanyaId() > 0) {
            employeeRepository.findByIdAndIs_active(basicInfo.getPreChaitanyaId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("Previous Chaitanya Employee not found with ID: " + basicInfo.getPreChaitanyaId() + ". Only inactive employees (is_active = 0) can be used as previous Chaitanya employee."));
        }

        if (basicInfo.getCampusId() != null && basicInfo.getCampusId() > 0) {
            campusRepository.findByCampusIdAndIsActive(basicInfo.getCampusId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Campus not found with ID: " + basicInfo.getCampusId()));
        }

        if (basicInfo.getEmpTypeId() != null) {
            employeeTypeRepository.findById(basicInfo.getEmpTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Employee Type not found with ID: " + basicInfo.getEmpTypeId()));
        }

        if (basicInfo.getEmpWorkModeId() != null) {
            workingModeRepository.findById(basicInfo.getEmpWorkModeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Working Mode not found with ID: " + basicInfo.getEmpWorkModeId()));
        }

        if (basicInfo.getJoinTypeId() != null) {
            joiningAsRepository.findById(basicInfo.getJoinTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Join Type not found with ID: " + basicInfo.getJoinTypeId()));

            if (basicInfo.getJoinTypeId() == 3) {
                if (basicInfo.getReplacedByEmpId() == null || basicInfo.getReplacedByEmpId() <= 0) {
                    throw new ResourceNotFoundException(
                            "replacedByEmpId is required when joinTypeId is 3 (Replacement). Please provide a valid replacement employee ID.");
                }
            }
        }

        if (basicInfo.getModeOfHiringId() != null) {
            modeOfHiringRepository.findById(basicInfo.getModeOfHiringId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mode of Hiring not found with ID: " + basicInfo.getModeOfHiringId()));
        }

        // Validate tempPayrollId against SkillTestDetl table if provided
        if (tempPayrollId != null && !tempPayrollId.trim().isEmpty()) {
            skillTestDetlRepository.findByTempPayrollId(tempPayrollId)
                    .orElseThrow(() -> new ResourceNotFoundException("Temp Payroll ID not found in Skill Test Details: " + tempPayrollId + ". Please provide a valid temp payroll ID."));
        }
    }

    /**
     * Validate Address Info DTO for tab-based API
     */
    public void validateAddressInfo(AddressInfoDTO addressInfo) {
        if (addressInfo == null) {
            return; // Address info is optional
        }

        if (addressInfo.getCurrentAddress() != null) {
            if (addressInfo.getCurrentAddress().getCityId() != null) {
                cityRepository.findById(addressInfo.getCurrentAddress().getCityId())
                        .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + addressInfo.getCurrentAddress().getCityId()));
            }
            if (addressInfo.getCurrentAddress().getStateId() != null) {
                stateRepository.findById(addressInfo.getCurrentAddress().getStateId())
                        .orElseThrow(() -> new ResourceNotFoundException("State not found with ID: " + addressInfo.getCurrentAddress().getStateId()));
            }
            if (addressInfo.getCurrentAddress().getCountryId() != null) {
                countryRepository.findById(addressInfo.getCurrentAddress().getCountryId())
                        .orElseThrow(() -> new ResourceNotFoundException("Country not found with ID: " + addressInfo.getCurrentAddress().getCountryId()));
            }
            if (addressInfo.getCurrentAddress().getPin() != null && addressInfo.getCurrentAddress().getPin().length() > 10) {
                throw new ResourceNotFoundException("PIN code cannot exceed 10 characters");
            }
        }

        // Only validate permanent address if permanentAddressSameAsCurrent is NOT true
        // If permanentAddressSameAsCurrent = true, permanent address is ignored (can be null/empty)
        if (!Boolean.TRUE.equals(addressInfo.getPermanentAddressSameAsCurrent()) && addressInfo.getPermanentAddress() != null) {
            if (addressInfo.getPermanentAddress().getCityId() != null) {
                cityRepository.findById(addressInfo.getPermanentAddress().getCityId())
                        .orElseThrow(() -> new ResourceNotFoundException("Permanent Address City not found with ID: " + addressInfo.getPermanentAddress().getCityId()));
            }
            if (addressInfo.getPermanentAddress().getStateId() != null) {
                stateRepository.findById(addressInfo.getPermanentAddress().getStateId())
                        .orElseThrow(() -> new ResourceNotFoundException("Permanent Address State not found with ID: " + addressInfo.getPermanentAddress().getStateId()));
            }
            if (addressInfo.getPermanentAddress().getCountryId() != null) {
                countryRepository.findById(addressInfo.getPermanentAddress().getCountryId())
                        .orElseThrow(() -> new ResourceNotFoundException("Permanent Address Country not found with ID: " + addressInfo.getPermanentAddress().getCountryId()));
            }
            if (addressInfo.getPermanentAddress().getPin() != null && addressInfo.getPermanentAddress().getPin().length() > 10) {
                throw new ResourceNotFoundException("PIN code cannot exceed 10 characters");
            }
        }
    }

    /**
     * Validate Family Info DTO for tab-based API
     */
    public void validateFamilyInfo(FamilyInfoDTO familyInfo) {
        if (familyInfo == null) {
            return; // Family info is optional
        }

        // Validate Family Group Photo document type if provided
        if (familyInfo.getFamilyGroupPhotoPath() != null && !familyInfo.getFamilyGroupPhotoPath().trim().isEmpty()) {
            empDocTypeRepository.findByDocNameAndIsActive("Family Group Photo", 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Family Group Photo document type not found or inactive in document type master. Please ensure the document type is configured and active."));
        }

        if (familyInfo.getFamilyMembers() != null) {
            for (FamilyInfoDTO.FamilyMemberDTO member : familyInfo.getFamilyMembers()) {
                if (member == null) continue;

                if (member.getRelationId() == null) {
                    throw new ResourceNotFoundException("Relation ID is required for family member: " + member.getFirstName());
                }

                relationRepository.findById(member.getRelationId())
                        .orElseThrow(() -> new ResourceNotFoundException("Relation not found with ID: " + member.getRelationId() + " for family member: " + member.getFirstName()));

                // Gender validation: For Father (relationId=1) and Mother (relationId=2), gender is auto-set by backend
                if (member.getRelationId() != 1 && member.getRelationId() != 2) {
                    if (member.getGenderId() == null) {
                        throw new ResourceNotFoundException("Gender ID is required for family member: " + member.getFirstName() +
                                " (relationId: " + member.getRelationId() + "). Gender is only auto-set for Father and Mother.");
                    }
                    genderRepository.findById(member.getGenderId())
                            .orElseThrow(() -> new ResourceNotFoundException("Gender not found with ID: " + member.getGenderId() + " for family member: " + member.getFirstName()));
                }

                if (member.getBloodGroupId() == null) {
                    throw new ResourceNotFoundException("Blood Group ID is required for family member: " + member.getFirstName());
                }
                bloodGroupRepository.findByIdAndIsActive(member.getBloodGroupId(), 1)
                        .orElseThrow(() -> new ResourceNotFoundException("Active Blood Group not found with ID: " + member.getBloodGroupId() + " for family member: " + member.getFirstName()));

                if (member.getNationality() == null || member.getNationality().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Nationality is required for family member: " + member.getFirstName());
                }

                if (member.getOccupation() == null || member.getOccupation().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Occupation is required for family member: " + member.getFirstName());
                }
            }
        }
    }

    /**
     * Validate Previous Employer Info DTO for tab-based API
     */
    public void validatePreviousEmployerInfo(PreviousEmployerInfoDTO previousEmployerInfo) {
        if (previousEmployerInfo == null) {
            return; // Previous employer info is optional
        }

        if (previousEmployerInfo.getPreviousEmployers() != null) {
            for (PreviousEmployerInfoDTO.EmployerDetailsDTO employer : previousEmployerInfo.getPreviousEmployers()) {
                if (employer == null) continue;

                if (employer.getCompanyName() == null || employer.getCompanyName().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Company Name is required for previous employer");
                }
                if (employer.getCompanyName().length() > 50) {
                    throw new ResourceNotFoundException("Company Name cannot exceed 50 characters");
                }
                if (employer.getFromDate() == null) {
                    throw new ResourceNotFoundException("From Date is required for previous employer: " + employer.getCompanyName());
                }
                if (employer.getToDate() == null) {
                    throw new ResourceNotFoundException("To Date is required for previous employer: " + employer.getCompanyName());
                }
                if (employer.getDesignation() == null || employer.getDesignation().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Designation is required for previous employer: " + employer.getCompanyName());
                }
                if (employer.getDesignation().length() > 50) {
                    throw new ResourceNotFoundException("Designation cannot exceed 50 characters");
                }
                if (employer.getLeavingReason() == null || employer.getLeavingReason().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Leaving Reason is required for previous employer: " + employer.getCompanyName());
                }
                if (employer.getLeavingReason().length() > 50) {
                    throw new ResourceNotFoundException("Leaving Reason cannot exceed 50 characters");
                }
                if (employer.getNatureOfDuties() == null || employer.getNatureOfDuties().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Nature of Duties is required for previous employer: " + employer.getCompanyName());
                }
                if (employer.getNatureOfDuties().length() > 50) {
                    throw new ResourceNotFoundException("Nature of Duties cannot exceed 50 characters");
                }
                if (employer.getCompanyAddressLine1() == null || employer.getCompanyAddressLine1().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Company Address Line 1 is required for previous employer: " + employer.getCompanyName());
                }
                String companyAddress = employer.getCompanyAddressLine1() + 
                        (employer.getCompanyAddressLine2() != null ? " " + employer.getCompanyAddressLine2() : "");
                if (companyAddress.trim().length() > 50) {
                    throw new ResourceNotFoundException("Company Address cannot exceed 50 characters");
                }
            }
        }
    }

    /**
     * Validate Qualification DTO for tab-based API
     */
    public void validateQualification(QualificationDTO qualification) {
        if (qualification == null) {
            return; // Qualification is optional
        }

        if (qualification.getQualifications() != null) {
            // Note: isHighest flag validation removed - qualification_id is now set from BasicInfoDTO.qualificationId

            for (QualificationDTO.QualificationDetailsDTO qual : qualification.getQualifications()) {
                if (qual == null) continue;

                if (qual.getQualificationId() != null) {
                    qualificationRepository.findById(qual.getQualificationId())
                            .orElseThrow(() -> new ResourceNotFoundException("Qualification not found with ID: " + qual.getQualificationId()));
                }
                if (qual.getQualificationDegreeId() != null) {
                    qualificationDegreeRepository.findById(qual.getQualificationDegreeId())
                            .orElseThrow(() -> new ResourceNotFoundException("Qualification Degree not found with ID: " + qual.getQualificationDegreeId()));
                }
            }
        }
    }

    /**
     * Validate Documents DTO for tab-based API
     */
    public void validateDocuments(DocumentDTO documents) {
        if (documents == null) {
            return; // Documents are optional
        }

        if (documents.getDocuments() != null) {
            for (DocumentDTO.DocumentDetailsDTO doc : documents.getDocuments()) {
                if (doc == null) continue;

                if (doc.getDocTypeId() == null) {
                    throw new ResourceNotFoundException("Document Type ID is required for document");
                }
                empDocTypeRepository.findById(doc.getDocTypeId())
                        .orElseThrow(() -> new ResourceNotFoundException("Document Type not found with ID: " + doc.getDocTypeId()));
            }
        }
    }

    /**
     * Validate Category Info DTO for tab-based API
     */
    public void validateCategoryInfo(CategoryInfoDTO categoryInfo) {
        if (categoryInfo == null) {
            return; // Category info is optional
        }

        if (categoryInfo.getEmployeeTypeId() != null) {
            employeeTypeRepository.findById(categoryInfo.getEmployeeTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Employee Type not found with ID: " + categoryInfo.getEmployeeTypeId()));
        }
        if (categoryInfo.getDepartmentId() != null) {
            departmentRepository.findById(categoryInfo.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + categoryInfo.getDepartmentId()));
        }
        if (categoryInfo.getDesignationId() != null) {
            designationRepository.findById(categoryInfo.getDesignationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Designation not found with ID: " + categoryInfo.getDesignationId()));
        }
        if (categoryInfo.getSubjectId() != null && categoryInfo.getSubjectId() > 0) {
            subjectRepository.findById(categoryInfo.getSubjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Subject not found with ID: " + categoryInfo.getSubjectId()));
        }
    }

    /**
     * Validate Bank Info DTO for tab-based API
     */
    public void validateBankInfo(BankInfoDTO bankInfo) {
        if (bankInfo == null) {
            return; // Bank info is optional
        }

        if (bankInfo.getPaymentTypeId() != null && bankInfo.getPaymentTypeId() > 0) {
            empPaymentTypeRepository.findByIdAndIsActive(bankInfo.getPaymentTypeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Payment Type not found with ID: " + bankInfo.getPaymentTypeId()));
        }

        if (bankInfo.getPersonalAccount() != null) {
            if (bankInfo.getPersonalAccount().getAccountNo() == null || bankInfo.getPersonalAccount().getAccountNo().trim().isEmpty()) {
                throw new ResourceNotFoundException("Personal Account Number is required");
            }
            try {
                Long.parseLong(bankInfo.getPersonalAccount().getAccountNo());
            } catch (NumberFormatException e) {
                throw new ResourceNotFoundException("Personal Account Number must be numeric");
            }
            if (bankInfo.getPersonalAccount().getIfscCode() == null || bankInfo.getPersonalAccount().getIfscCode().trim().isEmpty()) {
                throw new ResourceNotFoundException("Personal Account IFSC Code is required");
            }
            if (bankInfo.getPersonalAccount().getAccountHolderName() == null || bankInfo.getPersonalAccount().getAccountHolderName().trim().isEmpty()) {
                throw new ResourceNotFoundException("Personal Account Holder Name is required");
            }
        }

        // Only validate salary account if it has actual data (at least accountNo is provided)
        // If salaryAccount object exists but is empty, treat it as not provided
        if (bankInfo.getSalaryAccount() != null 
                && bankInfo.getSalaryAccount().getAccountNo() != null 
                && !bankInfo.getSalaryAccount().getAccountNo().trim().isEmpty()) {
            // Salary account has data, validate all required fields
            if (bankInfo.getBankId() != null && bankInfo.getBankId() > 0) {
                orgBankRepository.findById(bankInfo.getBankId())
                        .orElseThrow(() -> new ResourceNotFoundException("Organization Bank not found with ID: " + bankInfo.getBankId()));
            }
            // Validate bank branch: either ID or name can be provided, but not both
            if (bankInfo.getBankBranchId() != null && bankInfo.getBankBranchId() > 0 
                    && bankInfo.getBankBranchName() != null && !bankInfo.getBankBranchName().trim().isEmpty()) {
                throw new ResourceNotFoundException("Please provide either bankBranchId OR bankBranchName, not both.");
            }
            if (bankInfo.getBankBranchId() != null && bankInfo.getBankBranchId() > 0) {
                orgBankBranchRepository.findById(bankInfo.getBankBranchId())
                        .orElseThrow(() -> new ResourceNotFoundException("Organization Bank Branch not found with ID: " + bankInfo.getBankBranchId()));
            }
            // If bankBranchName is provided, no validation needed - it will be stored directly
            if (bankInfo.getSalaryAccount().getAccountNo() == null || bankInfo.getSalaryAccount().getAccountNo().trim().isEmpty()) {
                throw new ResourceNotFoundException("Salary Account Number is required");
            }
            try {
                Long.parseLong(bankInfo.getSalaryAccount().getAccountNo());
            } catch (NumberFormatException e) {
                throw new ResourceNotFoundException("Salary Account Number must be numeric");
            }
            if (bankInfo.getSalaryAccount().getIfscCode() == null || bankInfo.getSalaryAccount().getIfscCode().trim().isEmpty()) {
                throw new ResourceNotFoundException("Salary Account IFSC Code is required");
            }
            if (bankInfo.getSalaryAccount().getAccountHolderName() == null || bankInfo.getSalaryAccount().getAccountHolderName().trim().isEmpty()) {
                throw new ResourceNotFoundException("Salary Account Holder Name is required");
            }
        }
    }

    /**
     * Validate Aadhaar number using Verhoeff algorithm
     * This algorithm checks the mathematical validity of the Aadhaar number structure
     * 
     * @param aadhaar 12-digit Aadhaar number
     * @return true if Aadhaar format is valid, false otherwise
     */
    private boolean isValidAadhaar(String aadhaar) {

        if (aadhaar == null || !aadhaar.matches("\\d{12}")) {
            return false;
        }

        // Aadhaar cannot start with 0 or 1 (UIDAI rule)
        if (aadhaar.charAt(0) == '0' || aadhaar.charAt(0) == '1') {
            return false;
        }

        final int[][] d = {
                {0,1,2,3,4,5,6,7,8,9},
                {1,2,3,4,0,6,7,8,9,5},
                {2,3,4,0,1,7,8,9,5,6},
                {3,4,0,1,2,8,9,5,6,7},
                {4,0,1,2,3,9,5,6,7,8},
                {5,9,8,7,6,0,4,3,2,1},
                {6,5,9,8,7,1,0,4,3,2},
                {7,6,5,9,8,2,1,0,4,3},
                {8,7,6,5,9,3,2,1,0,4},
                {9,8,7,6,5,4,3,2,1,0}
        };

        final int[][] p = {
                {0,1,2,3,4,5,6,7,8,9},
                {1,5,7,6,2,8,3,0,9,4},
                {5,8,0,3,7,9,6,1,4,2},
                {8,9,1,6,0,4,3,5,2,7},
                {9,4,5,3,1,2,6,8,7,0},
                {4,2,8,6,5,7,3,9,0,1},
                {2,7,9,3,8,0,6,4,1,5},
                {7,0,4,6,9,1,3,2,5,8}
        };

        int c = 0;
        int[] arr = new int[aadhaar.length()];

        // Reverse digits
        for (int i = 0; i < aadhaar.length(); i++) {
            arr[i] = Character.getNumericValue(aadhaar.charAt(aadhaar.length() - 1 - i));
        }

        // Apply Verhoeff checksum
        for (int i = 0; i < arr.length; i++) {
            c = d[c][p[i % 8][arr[i]]];
        }

        return c == 0;
    }
}