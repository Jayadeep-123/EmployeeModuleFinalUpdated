package com.employee.service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.employee.dto.AddressInfoDTO;
import com.employee.dto.AgreementInfoDTO;
import com.employee.dto.BankInfoDTO;
import com.employee.dto.BasicInfoDTO;
import com.employee.dto.CategoryInfoDTO;
import com.employee.dto.DocumentDTO;
import com.employee.dto.FamilyInfoDTO;
import com.employee.dto.PreviousEmployerInfoDTO;
import com.employee.dto.QualificationDTO;
import com.employee.entity.BankDetails;
import com.employee.entity.Building;
import com.employee.entity.EmpChequeDetails;
import com.employee.entity.EmpDetails;
import com.employee.entity.EmpDocuments;
import com.employee.entity.EmpExperienceDetails;
import com.employee.entity.EmpFamilyDetails;
import com.employee.entity.EmpPaymentType;
import com.employee.entity.EmpPfDetails;
import com.employee.entity.EmpQualification;
import com.employee.entity.EmpaddressInfo;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.OrgBank;
import com.employee.entity.OrgBankBranch;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.BankDetailsRepository;
import com.employee.repository.BloodGroupRepository;
import com.employee.repository.BuildingRepository;
import com.employee.repository.CampusRepository;
import com.employee.repository.CasteRepository;
import com.employee.repository.CategoryRepository;
import com.employee.repository.CityRepository;
import com.employee.repository.CountryRepository;
import com.employee.repository.DepartmentRepository;
import com.employee.repository.DesignationRepository;
import com.employee.repository.EmpChequeDetailsRepository;
import com.employee.repository.EmpDocTypeRepository;
import com.employee.repository.EmpDocumentsRepository;
import com.employee.repository.EmpExperienceDetailsRepository;
import com.employee.repository.EmpFamilyDetailsRepository;
import com.employee.repository.EmpPaymentTypeRepository;
import com.employee.repository.EmpQualificationRepository;
import com.employee.repository.EmpaddressInfoRepository;
import com.employee.repository.EmployeeCheckListStatusRepository;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.EmployeeTypeRepository;
import com.employee.repository.GenderRepository;
import com.employee.repository.JoiningAsRepository;
import com.employee.repository.MaritalStatusRepository;
import com.employee.repository.ModeOfHiringRepository;
import com.employee.repository.OccupationRepository;
import com.employee.repository.OrgBankBranchRepository;
import com.employee.repository.OrgBankRepository;
import com.employee.repository.QualificationDegreeRepository;
import com.employee.repository.QualificationRepository;
import com.employee.repository.RelationRepository;
import com.employee.repository.RelegionRepository;
import com.employee.repository.StateRepository;
import com.employee.repository.WorkingModeRepository;

/**
 * Service for Employee Entity Preparation operations.
 * Contains entity creation/preparation methods extracted from EmployeeService for better organization.
 */
@Service
public class EmployeeEntityPreparationService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeEntityPreparationService.class);

    @Autowired private CountryRepository countryRepository;
    @Autowired private StateRepository stateRepository;
    @Autowired private CityRepository cityRepository;
    @Autowired private RelationRepository relationRepository;
    @Autowired private GenderRepository genderRepository;
    @Autowired private BloodGroupRepository bloodGroupRepository;
    @Autowired private EmpDocTypeRepository empDocTypeRepository;
    @Autowired private QualificationRepository qualificationRepository;
    @Autowired private QualificationDegreeRepository qualificationDegreeRepository;
    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private EmpaddressInfoRepository empaddressInfoRepository;
    @Autowired private EmpFamilyDetailsRepository empFamilyDetailsRepository;
    @Autowired private EmpExperienceDetailsRepository empExperienceDetailsRepository;
    @Autowired private EmpQualificationRepository empQualificationRepository;
    @Autowired private EmpDocumentsRepository empDocumentsRepository;
    @Autowired private BankDetailsRepository bankDetailsRepository;
    @Autowired private CampusRepository campusRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private DesignationRepository designationRepository;
    @Autowired private EmployeeTypeRepository employeeTypeRepository;
    @Autowired private EmployeeCheckListStatusRepository employeeCheckListStatusRepository;
    @Autowired private CasteRepository casteRepository;
    @Autowired private RelegionRepository relegionRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private MaritalStatusRepository maritalStatusRepository;
    @Autowired private WorkingModeRepository workingModeRepository;
    @Autowired private JoiningAsRepository joiningAsRepository;
    @Autowired private ModeOfHiringRepository modeOfHiringRepository;
    @Autowired private EmpPaymentTypeRepository empPaymentTypeRepository;
    @Autowired private OccupationRepository occupationRepository;
    @Autowired private OrgBankRepository orgBankRepository;
    @Autowired private OrgBankBranchRepository orgBankBranchRepository;
    @Autowired private EmpChequeDetailsRepository empChequeDetailsRepository;
    @Autowired private BuildingRepository buildingRepository;

    public EmpPfDetails prepareEmpPfDetailsEntity(BasicInfoDTO basicInfo, Employee employee, Integer createdBy) {
        if (basicInfo == null) return null;
        if (basicInfo.getPreUanNum() == null && basicInfo.getPreEsiNum() == null) {
            return null;
        }
        EmpPfDetails empPfDetails = new EmpPfDetails();
        empPfDetails.setEmployee_id(employee);
        empPfDetails.setPre_uan_no(basicInfo.getPreUanNum());
        empPfDetails.setPre_esi_no(basicInfo.getPreEsiNum());
        empPfDetails.setIs_active(1);
        if (createdBy != null && createdBy > 0) {
            empPfDetails.setCreated_by(createdBy);
            empPfDetails.setCreated_date(new Timestamp(System.currentTimeMillis()));
        }
        return empPfDetails;
    }

    public EmpExperienceDetails createExperienceEntity(PreviousEmployerInfoDTO.EmployerDetailsDTO employerDTO, Employee employee, Integer createdBy) {
        EmpExperienceDetails experience = new EmpExperienceDetails();
        experience.setEmployee_id(employee);
        if (employerDTO.getCompanyName() != null) {
            String companyName = employerDTO.getCompanyName().trim();
            if (companyName.length() > 50) companyName = companyName.substring(0, 50);
            experience.setPre_organigation_name(companyName);
        } else {
            throw new ResourceNotFoundException("Company Name is required (NOT NULL column)");
        }
        if (employerDTO.getFromDate() != null) {
            experience.setDate_of_join(employerDTO.getFromDate());
        } else {
            throw new ResourceNotFoundException("From Date is required (NOT NULL column)");
        }
        if (employerDTO.getToDate() != null) {
            experience.setDate_of_leave(employerDTO.getToDate());
        } else {
            throw new ResourceNotFoundException("To Date is required (NOT NULL column)");
        }
        if (employerDTO.getDesignation() != null) {
            String designation = employerDTO.getDesignation().trim();
            if (designation.length() > 50) designation = designation.substring(0, 50);
            experience.setDesignation(designation);
        } else {
            throw new ResourceNotFoundException("Designation is required (NOT NULL column)");
        }
        if (employerDTO.getLeavingReason() != null) {
            String leavingReason = employerDTO.getLeavingReason().trim();
            if (leavingReason.length() > 50) leavingReason = leavingReason.substring(0, 50);
            experience.setLeaving_reason(leavingReason);
        } else {
            throw new ResourceNotFoundException("Leaving Reason is required (NOT NULL column)");
        }
        if (employerDTO.getNatureOfDuties() != null) {
            String natureOfDuties = employerDTO.getNatureOfDuties().trim();
            if (natureOfDuties.length() > 50) natureOfDuties = natureOfDuties.substring(0, 50);
            experience.setNature_of_duties(natureOfDuties);
        } else {
            throw new ResourceNotFoundException("Nature of Duties is required (NOT NULL column)");
        }
        String companyAddress = employerDTO.getCompanyAddressLine1() != null ? employerDTO.getCompanyAddressLine1() : "";
        if (employerDTO.getCompanyAddressLine2() != null) companyAddress += " " + employerDTO.getCompanyAddressLine2();
        if (companyAddress.trim().isEmpty()) throw new ResourceNotFoundException("Company Address is required (NOT NULL column)");
        String trimmedAddress = companyAddress.trim();
        if (trimmedAddress.length() > 50) trimmedAddress = trimmedAddress.substring(0, 50);
        experience.setCompany_addr(trimmedAddress);
        experience.setGross_salary(employerDTO.getGrossSalaryPerMonth() != null ? employerDTO.getGrossSalaryPerMonth() : 0);
        experience.setIs_active(1);
        if (createdBy != null && createdBy > 0) {
            experience.setCreated_by(createdBy);
            experience.setCreated_date(new Timestamp(System.currentTimeMillis()));
        }
        return experience;
    }

    public EmpQualification createQualificationEntity(QualificationDTO.QualificationDetailsDTO qualDTO, Employee employee, Integer createdBy) {
        EmpQualification empQual = new EmpQualification();
        empQual.setEmp_id(employee);
        empQual.setPassedout_year(qualDTO.getPassedOutYear());
        empQual.setSpecialization(qualDTO.getSpecialization());
        empQual.setUniversity(qualDTO.getUniversity());
        empQual.setInstitute(qualDTO.getInstitute());
        if (qualDTO.getQualificationId() != null) {
            empQual.setQualification_id(qualificationRepository.findById(qualDTO.getQualificationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Qualification not found")));
        }
        if (qualDTO.getQualificationDegreeId() != null) {
            empQual.setQualification_degree_id(qualificationDegreeRepository.findById(qualDTO.getQualificationDegreeId())
                    .orElseThrow(() -> new ResourceNotFoundException("QualificationDegree not found")));
        }
        empQual.setIs_active(1);
        if (createdBy != null && createdBy > 0) {
            empQual.setCreated_by(createdBy);
            empQual.setCreated_date(new Timestamp(System.currentTimeMillis()));
        }
        return empQual;
    }

    public EmpDocuments createDocumentEntity(DocumentDTO.DocumentDetailsDTO docDTO, Employee employee, Integer createdBy) {
        EmpDocuments doc = new EmpDocuments();
        doc.setEmp_id(employee);
        doc.setDoc_path(docDTO.getDocPath());
        if (docDTO.getDocTypeId() != null && docDTO.getDocTypeId() == 1) {
            doc.setSsc_no(docDTO.getSscNo());
        } else {
            doc.setSsc_no(null);
        }
        doc.setIs_verified(docDTO.getIsVerified() != null && docDTO.getIsVerified() ? 1 : 0);
        doc.setIs_active(1);
        if (docDTO.getDocTypeId() != null) {
            doc.setEmp_doc_type_id(empDocTypeRepository.findById(docDTO.getDocTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("DocumentType not found")));
        } else {
            throw new ResourceNotFoundException("Document Type ID is required (NOT NULL column)");
        }
        if (createdBy != null && createdBy > 0) {
            doc.setCreated_by(createdBy);
            doc.setCreated_date(new Timestamp(System.currentTimeMillis()));
        }
        return doc;
    }

    public EmpDocuments createFamilyGroupPhotoDocument(String familyGroupPhotoPath, Employee employee) {
        EmpDocuments doc = new EmpDocuments();
        doc.setEmp_id(employee);
        doc.setDoc_path(familyGroupPhotoPath);
        doc.setSsc_no(null);
        doc.setIs_verified(0);
        doc.setIs_active(1);
        doc.setEmp_doc_type_id(empDocTypeRepository.findByDocNameAndIsActive("Family Group Photo", 1)
                .orElseThrow(() -> new ResourceNotFoundException("Family Group Photo document type not found or inactive")));
        return doc;
    }

    public EmpaddressInfo createAddressEntity(AddressInfoDTO.AddressDTO addressDTO, Employee employee, String addressType, Integer createdBy) {
        EmpaddressInfo address = new EmpaddressInfo();
        address.setAddrs_type(addressType);
        address.setHouse_no(addressDTO.getAddressLine1());
        address.setLandmark(addressDTO.getAddressLine2() + " " + (addressDTO.getAddressLine3() != null ? addressDTO.getAddressLine3() : ""));
        address.setPostal_code(addressDTO.getPin());
        address.setIs_active(1);
        address.setEmp_id(employee);
        if (addressDTO.getCountryId() != null) {
            address.setCountry_id(countryRepository.findById(addressDTO.getCountryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Country not found")));
        } else {
            throw new ResourceNotFoundException("Country ID is required (NOT NULL column)");
        }
        if (addressDTO.getStateId() != null) {
            address.setState_id(stateRepository.findById(addressDTO.getStateId())
                    .orElseThrow(() -> new ResourceNotFoundException("State not found")));
        } else {
            throw new ResourceNotFoundException("State ID is required (NOT NULL column)");
        }
        if (addressDTO.getCityId() != null) {
            address.setCity_id(cityRepository.findById(addressDTO.getCityId())
                    .orElseThrow(() -> new ResourceNotFoundException("City not found")));
        } else {
            throw new ResourceNotFoundException("City ID is required (NOT NULL column)");
        }
        if (createdBy != null && createdBy > 0) {
            address.setCreated_by(createdBy);
            address.setCreated_date(new Timestamp(System.currentTimeMillis()));
        }
        return address;
    }

    public EmpFamilyDetails createFamilyMemberEntity(FamilyInfoDTO.FamilyMemberDTO memberDTO, Employee employee, Integer createdBy) {
        EmpFamilyDetails familyMember = new EmpFamilyDetails();
        familyMember.setEmp_id(employee);
        familyMember.setFirst_name(memberDTO.getFirstName());
        familyMember.setLast_name(memberDTO.getLastName());
        familyMember.setIs_late(memberDTO.getIsLate() != null && memberDTO.getIsLate() ? "Y" : "N");

        String occupationToStore = null;
        if (memberDTO.getOccupationId() != null && memberDTO.getOccupationId() > 0) {
            Optional<com.employee.entity.Occupation> occupationOpt = occupationRepository.findById(memberDTO.getOccupationId());
            if (occupationOpt.isPresent() && occupationOpt.get().getIsActive() != null && occupationOpt.get().getIsActive() == 1) {
                occupationToStore = occupationOpt.get().getOccupation_name();
            } else {
                occupationToStore = memberDTO.getOccupation();
            }
        } else {
            occupationToStore = memberDTO.getOccupation();
        }
        if (occupationToStore == null || occupationToStore.trim().isEmpty()) {
            throw new ResourceNotFoundException("Occupation is required (NOT NULL column).");
        }
        familyMember.setOccupation(occupationToStore);
        familyMember.setNationality(memberDTO.getNationality());
        familyMember.setIs_active(1);
        familyMember.setDate_of_birth(memberDTO.getDateOfBirth());
        familyMember.setIs_dependent(memberDTO.getIsDependent() != null && memberDTO.getIsDependent() ? 1 : 0);

        if (memberDTO.getRelationId() != null) {
            familyMember.setRelation_id(relationRepository.findById(memberDTO.getRelationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Relation not found")));
        } else {
            throw new ResourceNotFoundException("Relation ID is required (NOT NULL column)");
        }

        Integer genderIdToUse;
        if (memberDTO.getRelationId() != null) {
            if (memberDTO.getRelationId() == 1) {
                genderIdToUse = 1;
            } else if (memberDTO.getRelationId() == 2) {
                genderIdToUse = 2;
            } else {
                genderIdToUse = memberDTO.getGenderId();
            }
        } else {
            genderIdToUse = memberDTO.getGenderId();
        }
        if (genderIdToUse != null) {
            final Integer finalGenderId = genderIdToUse;
            familyMember.setGender_id(genderRepository.findById(finalGenderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Gender not found with ID: " + finalGenderId)));
        } else {
            throw new ResourceNotFoundException("Gender ID is required (NOT NULL column).");
        }

        if (memberDTO.getBloodGroupId() != null) {
            familyMember.setBlood_group_id(bloodGroupRepository.findByIdAndIsActive(memberDTO.getBloodGroupId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active BloodGroup not found with ID: " + memberDTO.getBloodGroupId())));
        } else {
            throw new ResourceNotFoundException("BloodGroup ID is required (NOT NULL column)");
        }

        Integer isSriChaitanyaEmpValue = (memberDTO.getIsSriChaitanyaEmp() != null && memberDTO.getIsSriChaitanyaEmp()) ? 1 : 0;
        familyMember.setIs_sri_chaitanya_emp(isSriChaitanyaEmpValue);

        if (isSriChaitanyaEmpValue == 1) {
            if (memberDTO.getParentEmpId() == null || memberDTO.getParentEmpId() <= 0) {
                throw new ResourceNotFoundException("parentEmpId is required when isSriChaitanyaEmp is true.");
            }
            Employee parentEmployee = employeeRepository.findById(memberDTO.getParentEmpId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent Employee not found with ID: " + memberDTO.getParentEmpId()));
            familyMember.setParent_emp_id(parentEmployee);
        } else {
            if (memberDTO.getParentEmpId() != null && memberDTO.getParentEmpId() > 0) {
                Employee parentEmployee = employeeRepository.findById(memberDTO.getParentEmpId())
                        .orElseThrow(() -> new ResourceNotFoundException("Parent Employee not found with ID: " + memberDTO.getParentEmpId()));
                familyMember.setParent_emp_id(parentEmployee);
            }
        }

        familyMember.setEmail(memberDTO.getEmail());
        if (memberDTO.getPhoneNumber() != null && !memberDTO.getPhoneNumber().trim().isEmpty()) {
            try {
                familyMember.setContact_no(Long.parseLong(memberDTO.getPhoneNumber()));
            } catch (NumberFormatException e) {
                throw new ResourceNotFoundException("Invalid phone number format for family member.");
            }
        }
        if (createdBy != null && createdBy > 0) {
            familyMember.setCreated_by(createdBy);
            familyMember.setCreated_date(new Timestamp(System.currentTimeMillis()));
        }
        return familyMember;
    }

    public List<EmpaddressInfo> prepareAddressEntities(AddressInfoDTO addressInfo, Employee employee, Integer createdBy) {
        List<EmpaddressInfo> addressList = new ArrayList<>();
        if (addressInfo == null) return addressList;
        if (addressInfo.getCurrentAddress() != null) {
            addressList.add(createAddressEntity(addressInfo.getCurrentAddress(), employee, "CURR", createdBy));
        }
        if (!Boolean.TRUE.equals(addressInfo.getPermanentAddressSameAsCurrent())) {
            if (addressInfo.getPermanentAddress() != null) {
                addressList.add(createAddressEntity(addressInfo.getPermanentAddress(), employee, "PERM", createdBy));
            }
        }
        return addressList;
    }

    public List<EmpFamilyDetails> prepareFamilyEntities(FamilyInfoDTO familyInfo, Employee employee, Integer createdBy) {
        List<EmpFamilyDetails> familyList = new ArrayList<>();
        if (familyInfo == null || familyInfo.getFamilyMembers() == null || familyInfo.getFamilyMembers().isEmpty()) return familyList;
        for (FamilyInfoDTO.FamilyMemberDTO memberDTO : familyInfo.getFamilyMembers()) {
            if (memberDTO != null) familyList.add(createFamilyMemberEntity(memberDTO, employee, createdBy));
        }
        return familyList;
    }

    public List<EmpExperienceDetails> prepareExperienceEntities(PreviousEmployerInfoDTO previousEmployerInfo, Employee employee, Integer createdBy) {
        List<EmpExperienceDetails> experienceList = new ArrayList<>();
        if (previousEmployerInfo == null || previousEmployerInfo.getPreviousEmployers() == null || previousEmployerInfo.getPreviousEmployers().isEmpty()) return experienceList;
        for (PreviousEmployerInfoDTO.EmployerDetailsDTO employer : previousEmployerInfo.getPreviousEmployers()) {
            if (employer != null) experienceList.add(createExperienceEntity(employer, employee, createdBy));
        }
        return experienceList;
    }

    public List<EmpQualification> prepareQualificationEntities(QualificationDTO qualification, Employee employee, Integer createdBy) {
        List<EmpQualification> qualificationList = new ArrayList<>();
        if (qualification == null || qualification.getQualifications() == null || qualification.getQualifications().isEmpty()) return qualificationList;
        for (QualificationDTO.QualificationDetailsDTO qualDTO : qualification.getQualifications()) {
            if (qualDTO != null) qualificationList.add(createQualificationEntity(qualDTO, employee, createdBy));
        }
        return qualificationList;
    }

    public List<EmpDocuments> prepareDocumentEntities(DocumentDTO documents, Employee employee, Integer createdBy) {
        List<EmpDocuments> documentList = new ArrayList<>();
        if (documents == null || documents.getDocuments() == null || documents.getDocuments().isEmpty()) return documentList;
        for (DocumentDTO.DocumentDetailsDTO docDTO : documents.getDocuments()) {
            if (docDTO != null) documentList.add(createDocumentEntity(docDTO, employee, createdBy));
        }
        return documentList;
    }

    public void updateOrCreateAddressEntities(List<EmpaddressInfo> newAddresses, Employee employee, AddressInfoDTO addressInfo, Integer updatedBy) {
        int empId = employee.getEmp_id();
        List<EmpaddressInfo> existingAddresses = empaddressInfoRepository.findAll().stream()
                .filter(addr -> addr.getEmp_id() != null && addr.getEmp_id().getEmp_id() == empId && addr.getIs_active() == 1)
                .collect(Collectors.toList());

        for (EmpaddressInfo newAddr : newAddresses) {
            newAddr.setEmp_id(employee);
            newAddr.setIs_active(1);
            Optional<EmpaddressInfo> existingByType = existingAddresses.stream()
                    .filter(addr -> addr.getAddrs_type() != null && addr.getAddrs_type().equals(newAddr.getAddrs_type())).findFirst();
            if (existingByType.isPresent()) {
                EmpaddressInfo existing = existingByType.get();
                updateAddressFields(existing, newAddr);
                if (updatedBy != null) {
                    existing.setUpdated_by(updatedBy);
                    existing.setUpdated_date(new Timestamp(System.currentTimeMillis()));
                }
                empaddressInfoRepository.save(existing);
                existingAddresses.remove(existing);
            } else {
                empaddressInfoRepository.save(newAddr);
            }
        }
        int permInactiveCount = 0;
        if (addressInfo != null && Boolean.TRUE.equals(addressInfo.getPermanentAddressSameAsCurrent())) {
            for (EmpaddressInfo existingAddr : existingAddresses) {
                if ("PERM".equals(existingAddr.getAddrs_type())) {
                    existingAddr.setIs_active(0);
                    empaddressInfoRepository.save(existingAddr);
                    permInactiveCount++;
                }
            }
            existingAddresses.removeIf(addr -> "PERM".equals(addr.getAddrs_type()));
        }
        for (EmpaddressInfo remainingAddr : existingAddresses) {
            remainingAddr.setIs_active(0);
            empaddressInfoRepository.save(remainingAddr);
        }
        logger.info("Updated addresses for employee {}.", empId);
    }

    public void updateOrCreateFamilyEntities(List<EmpFamilyDetails> newFamily, Employee employee, Integer updatedBy) {
        int empId = employee.getEmp_id();
        List<EmpFamilyDetails> existingFamily = empFamilyDetailsRepository.findAll().stream()
                .filter(fam -> fam.getEmp_id() != null && fam.getEmp_id().getEmp_id() == empId && fam.getIs_active() == 1)
                .collect(Collectors.toList());
        int maxSize = Math.max(newFamily.size(), existingFamily.size());
        for (int i = 0; i < maxSize; i++) {
            if (i < newFamily.size()) {
                EmpFamilyDetails newFam = newFamily.get(i);
                newFam.setEmp_id(employee);
                newFam.setIs_active(1);
                if (i < existingFamily.size()) {
                    EmpFamilyDetails existing = existingFamily.get(i);
                    updateFamilyFields(existing, newFam);
                    if (updatedBy != null) {
                        existing.setUpdated_by(updatedBy);
                        existing.setUpdated_date(new Timestamp(System.currentTimeMillis()));
                    }
                    empFamilyDetailsRepository.save(existing);
                } else {
                    empFamilyDetailsRepository.save(newFam);
                }
            } else if (i < existingFamily.size()) {
                existingFamily.get(i).setIs_active(0);
                empFamilyDetailsRepository.save(existingFamily.get(i));
            }
        }
        logger.info("Updated family records for employee {}", empId);
    }

    public void updateOrCreateExperienceEntities(List<EmpExperienceDetails> newExperience, Employee employee, Integer updatedBy) {
        int empId = employee.getEmp_id();
        List<EmpExperienceDetails> existingExperience = empExperienceDetailsRepository.findAll().stream()
                .filter(exp -> exp.getEmployee_id() != null && exp.getEmployee_id().getEmp_id() == empId && exp.getIs_active() == 1)
                .collect(Collectors.toList());
        int maxSize = Math.max(newExperience.size(), existingExperience.size());
        for (int i = 0; i < maxSize; i++) {
            if (i < newExperience.size()) {
                EmpExperienceDetails newExp = newExperience.get(i);
                newExp.setEmployee_id(employee);
                newExp.setIs_active(1);
                if (i < existingExperience.size()) {
                    EmpExperienceDetails existing = existingExperience.get(i);
                    updateExperienceFields(existing, newExp);
                    if (updatedBy != null) {
                        existing.setUpdated_by(updatedBy);
                        existing.setUpdated_date(new Timestamp(System.currentTimeMillis()));
                    }
                    empExperienceDetailsRepository.save(existing);
                } else {
                    empExperienceDetailsRepository.save(newExp);
                }
            } else if (i < existingExperience.size()) {
                existingExperience.get(i).setIs_active(0);
                empExperienceDetailsRepository.save(existingExperience.get(i));
            }
        }
        logger.info("Updated experience records for employee {}", empId);
    }

    public void updateOrCreateQualificationEntities(List<EmpQualification> newQualification, Employee employee, Integer updatedBy) {
        int empId = employee.getEmp_id();
        List<EmpQualification> existingQualification = empQualificationRepository.findAll().stream()
                .filter(qual -> qual.getEmp_id() != null && qual.getEmp_id().getEmp_id() == empId && qual.getIs_active() == 1)
                .collect(Collectors.toList());
        int maxSize = Math.max(newQualification.size(), existingQualification.size());
        for (int i = 0; i < maxSize; i++) {
            if (i < newQualification.size()) {
                EmpQualification newQual = newQualification.get(i);
                newQual.setEmp_id(employee);
                newQual.setIs_active(1);
                if (i < existingQualification.size()) {
                    EmpQualification existing = existingQualification.get(i);
                    updateQualificationFields(existing, newQual);
                    if (updatedBy != null) {
                        existing.setUpdated_by(updatedBy);
                        existing.setUpdated_date(new Timestamp(System.currentTimeMillis()));
                    }
                    empQualificationRepository.save(existing);
                } else {
                    empQualificationRepository.save(newQual);
                }
            } else if (i < existingQualification.size()) {
                existingQualification.get(i).setIs_active(0);
                empQualificationRepository.save(existingQualification.get(i));
            }
        }
        logger.info("Updated qualification records for employee {}", empId);
    }

    public void updateOrCreateDocumentEntities(List<EmpDocuments> newDocuments, Employee employee, Integer updatedBy) {
        int empId = employee.getEmp_id();
        List<EmpDocuments> existingDocuments = empDocumentsRepository.findAll().stream()
                .filter(doc -> doc.getEmp_id() != null && doc.getEmp_id().getEmp_id() == empId && doc.getIs_active() == 1)
                .collect(Collectors.toList());
        int maxSize = Math.max(newDocuments.size(), existingDocuments.size());
        for (int i = 0; i < maxSize; i++) {
            if (i < newDocuments.size()) {
                EmpDocuments newDoc = newDocuments.get(i);
                newDoc.setEmp_id(employee);
                newDoc.setIs_active(1);
                if (i < existingDocuments.size()) {
                    EmpDocuments existing = existingDocuments.get(i);
                    updateDocumentFields(existing, newDoc);
                    if (updatedBy != null) {
                        existing.setUpdated_by(updatedBy);
                        existing.setUpdated_date(new Timestamp(System.currentTimeMillis()));
                    }
                    empDocumentsRepository.save(existing);
                } else {
                    empDocumentsRepository.save(newDoc);
                }
            } else if (i < existingDocuments.size()) {
                existingDocuments.get(i).setIs_active(0);
                empDocumentsRepository.save(existingDocuments.get(i));
            }
        }
        logger.info("Updated document records for employee {}", empId);
    }

    public void updateOrCreateBankEntities(List<BankDetails> newBanks, Employee employee, Integer updatedBy) {
        int empId = employee.getEmp_id();
        List<BankDetails> existingBanks = bankDetailsRepository.findByEmpIdAndIsActive(empId, 1);
        int maxSize = Math.max(newBanks.size(), existingBanks.size());
        for (int i = 0; i < maxSize; i++) {
            if (i < newBanks.size()) {
                BankDetails newBank = newBanks.get(i);
                newBank.setEmpId(employee);
                newBank.setIsActive(1);
                if (i < existingBanks.size()) {
                    BankDetails existing = existingBanks.get(i);
                    updateBankFields(existing, newBank);
                    if (updatedBy != null) {
                        existing.setUpdatedBy(updatedBy);
                        existing.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                    }
                    bankDetailsRepository.save(existing);
                } else {
                    bankDetailsRepository.save(newBank);
                }
            } else if (i < existingBanks.size()) {
                existingBanks.get(i).setIsActive(0);
                bankDetailsRepository.save(existingBanks.get(i));
            }
        }
        logger.info("Updated bank records for employee {}", empId);
    }

    public void updateAddressFields(EmpaddressInfo target, EmpaddressInfo source) {
        target.setAddrs_type(source.getAddrs_type());
        target.setCountry_id(source.getCountry_id());
        target.setState_id(source.getState_id());
        target.setCity_id(source.getCity_id());
        target.setPostal_code(source.getPostal_code());
        target.setHouse_no(source.getHouse_no());
        target.setLandmark(source.getLandmark());
        target.setIs_active(source.getIs_active());
    }

    public void updateFamilyFields(EmpFamilyDetails target, EmpFamilyDetails source) {
        target.setFirst_name(source.getFirst_name());
        target.setLast_name(source.getLast_name());
        target.setDate_of_birth(source.getDate_of_birth());
        target.setGender_id(source.getGender_id());
        target.setRelation_id(source.getRelation_id());
        target.setBlood_group_id(source.getBlood_group_id());
        target.setNationality(source.getNationality());
        target.setOccupation(source.getOccupation());
        target.setIs_dependent(source.getIs_dependent());
        target.setIs_late(source.getIs_late());
        target.setIs_sri_chaitanya_emp(source.getIs_sri_chaitanya_emp());
        target.setParent_emp_id(source.getParent_emp_id());
        target.setEmail(source.getEmail());
        target.setContact_no(source.getContact_no());
        target.setIs_active(source.getIs_active());
    }

    public void updateExperienceFields(EmpExperienceDetails target, EmpExperienceDetails source) {
        target.setPre_organigation_name(source.getPre_organigation_name());
        target.setDate_of_join(source.getDate_of_join());
        target.setDate_of_leave(source.getDate_of_leave());
        target.setDesignation(source.getDesignation());
        target.setLeaving_reason(source.getLeaving_reason());
        target.setNature_of_duties(source.getNature_of_duties());
        target.setCompany_addr(source.getCompany_addr());
        target.setGross_salary(source.getGross_salary());
        target.setIs_active(source.getIs_active());
    }

    public void updateQualificationFields(EmpQualification target, EmpQualification source) {
        target.setQualification_id(source.getQualification_id());
        target.setQualification_degree_id(source.getQualification_degree_id());
        target.setUniversity(source.getUniversity());
        target.setInstitute(source.getInstitute());
        target.setPassedout_year(source.getPassedout_year());
        target.setSpecialization(source.getSpecialization());
        target.setIs_active(source.getIs_active());
    }

    public void updateDocumentFields(EmpDocuments target, EmpDocuments source) {
        target.setEmp_doc_type_id(source.getEmp_doc_type_id());
        target.setDoc_path(source.getDoc_path());
        target.setSsc_no(source.getSsc_no());
        target.setIs_verified(source.getIs_verified());
        target.setIs_active(source.getIs_active());
    }

    public void updateBankFields(BankDetails target, BankDetails source) {
        target.setEmpPaymentType(source.getEmpPaymentType());
        target.setBankHolderName(source.getBankHolderName());
        target.setAccNo(source.getAccNo());
        target.setIfscCode(source.getIfscCode());
        target.setNetPayable(source.getNetPayable());
        target.setBankName(source.getBankName());
        target.setBankBranch(source.getBankBranch());
        target.setAccType(source.getAccType());
        target.setBankStatementChequePath(source.getBankStatementChequePath());
        target.setIsActive(source.getIsActive());
    }

    public Employee prepareEmployeeEntity(BasicInfoDTO basicInfo) {
        if (basicInfo == null) throw new ResourceNotFoundException("Basic Info is required");

        Employee employee = new Employee();
        employee.setFirst_name(basicInfo.getFirstName());
        employee.setLast_name(basicInfo.getLastName());
        employee.setDate_of_join(basicInfo.getDateOfJoin());
        employee.setPrimary_mobile_no(basicInfo.getPrimaryMobileNo());
        employee.setEmail(null);
        if (basicInfo.getTotalExperience() != null) employee.setTotal_experience(basicInfo.getTotalExperience().doubleValue());
        if (basicInfo.getAge() != null) employee.setAge(basicInfo.getAge());
        employee.setIs_active(1);
        employee.setStatus("ACTIVE");
        if (basicInfo.getTempPayrollId() != null && !basicInfo.getTempPayrollId().trim().isEmpty()) {
            employee.setTempPayrollId(basicInfo.getTempPayrollId());
        }
        if (basicInfo.getCreatedBy() != null && basicInfo.getCreatedBy() > 0) {
            employee.setCreated_by(basicInfo.getCreatedBy());
        }
        if (basicInfo.getCampusId() != null) {
            employee.setCampus_id(campusRepository.findByCampusIdAndIsActive(basicInfo.getCampusId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Campus not found with ID: " + basicInfo.getCampusId())));
        }
        if (basicInfo.getBuildingId() != null && basicInfo.getBuildingId() > 0) {
            Building building = buildingRepository.findById(basicInfo.getBuildingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Building not found with ID: " + basicInfo.getBuildingId()));
            if (building.getIsActive() != 1) throw new ResourceNotFoundException("Building with ID: " + basicInfo.getBuildingId() + " is not active");
            employee.setBuilding_id(building);
        } else {
            employee.setBuilding_id(null);
        }
        if (basicInfo.getGenderId() != null) {
            employee.setGender(genderRepository.findByIdAndIsActive(basicInfo.getGenderId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Gender not found")));
        }
        if (basicInfo.getCategoryId() != null) {
            employee.setCategory(categoryRepository.findByIdAndIsActive(basicInfo.getCategoryId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Category not found")));
        }
        if (basicInfo.getEmpTypeId() != null) {
            employee.setEmployee_type_id(employeeTypeRepository.findByIdAndIsActive(basicInfo.getEmpTypeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active EmployeeType not found")));
        }
        if (basicInfo.getQualificationId() != null) {
            employee.setQualification_id(qualificationRepository.findById(basicInfo.getQualificationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Qualification not found with ID: " + basicInfo.getQualificationId())));
        }
        if (basicInfo.getEmpWorkModeId() != null) {
            employee.setWorkingMode_id(workingModeRepository.findByIdAndIsActive(basicInfo.getEmpWorkModeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active WorkingMode not found")));
        }
        if (basicInfo.getJoinTypeId() != null) {
            employee.setJoin_type_id(joiningAsRepository.findByIdAndIsActive(basicInfo.getJoinTypeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active JoiningAs not found")));
            if (basicInfo.getJoinTypeId() == 3) {
                if (basicInfo.getReplacedByEmpId() == null || basicInfo.getReplacedByEmpId() <= 0) {
                    throw new ResourceNotFoundException("replacedByEmpId is required when joinTypeId is 3 (Replacement).");
                }
                employee.setEmployee_replaceby_id(employeeRepository.findByIdAndIs_active(basicInfo.getReplacedByEmpId(), 0)
                        .orElseThrow(() -> new ResourceNotFoundException("Inactive Replacement Employee not found with ID: " + basicInfo.getReplacedByEmpId())));
            } else if (basicInfo.getReplacedByEmpId() != null && basicInfo.getReplacedByEmpId() > 0) {
                employee.setEmployee_replaceby_id(employeeRepository.findByIdAndIs_active(basicInfo.getReplacedByEmpId(), 0).orElse(null));
            } else {
                employee.setEmployee_replaceby_id(null);
            }
            if (basicInfo.getJoinTypeId() == 4) {
                if (basicInfo.getContractStartDate() != null) {
                    employee.setContract_start_date(basicInfo.getContractStartDate());
                } else {
                    employee.setContract_start_date(basicInfo.getDateOfJoin());
                }
                if (basicInfo.getContractEndDate() != null) {
                    employee.setContract_end_date(basicInfo.getContractEndDate());
                } else {
                    java.sql.Date startDate = basicInfo.getContractStartDate() != null ? basicInfo.getContractStartDate() : basicInfo.getDateOfJoin();
                    if (startDate != null) {
                        long oneYearInMillis = 365L * 24 * 60 * 60 * 1000;
                        java.util.Date endDateUtil = new java.util.Date(startDate.getTime() + oneYearInMillis);
                        employee.setContract_end_date(new java.sql.Date(endDateUtil.getTime()));
                    }
                }
            }
        }
        if (basicInfo.getModeOfHiringId() != null) {
            employee.setModeOfHiring_id(modeOfHiringRepository.findByIdAndIsActive(basicInfo.getModeOfHiringId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active ModeOfHiring not found")));
        }
        EmployeeCheckListStatus pendingAtDOStatus = employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")
                .orElseThrow(() -> new ResourceNotFoundException("EmployeeCheckListStatus with name 'Pending at DO' not found"));
        employee.setEmp_check_list_status_id(pendingAtDOStatus);
        if (basicInfo.getReferenceEmpId() != null && basicInfo.getReferenceEmpId() > 0) {
            employee.setEmployee_reference(employeeRepository.findByIdAndIs_active(basicInfo.getReferenceEmpId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Reference Employee not found")));
        } else {
            employee.setEmployee_reference(null);
        }
        if (basicInfo.getHiredByEmpId() != null && basicInfo.getHiredByEmpId() > 0) {
            employee.setEmployee_hired(employeeRepository.findByIdAndIs_active(basicInfo.getHiredByEmpId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Hired By Employee not found")));
        } else {
            employee.setEmployee_hired(null);
        }
        if (basicInfo.getManagerId() != null && basicInfo.getManagerId() > 0) {
            employee.setEmployee_manager_id(employeeRepository.findByIdAndIs_active(basicInfo.getManagerId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Manager not found")));
        } else {
            employee.setEmployee_manager_id(null);
        }
        if (basicInfo.getReportingManagerId() != null && basicInfo.getReportingManagerId() > 0) {
            employee.setEmployee_reporting_id(employeeRepository.findByIdAndIs_active(basicInfo.getReportingManagerId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Reporting Manager not found")));
        } else {
            employee.setEmployee_reporting_id(null);
        }
        if (basicInfo.getPreChaitanyaId() != null && basicInfo.getPreChaitanyaId() > 0) {
            employee.setPre_chaitanya_id(employeeRepository.findByIdAndIs_active(basicInfo.getPreChaitanyaId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("Previous Chaitanya Employee not found or active")));
        } else {
            employee.setPre_chaitanya_id(null);
        }
        return employee;
    }

    public EmpDetails prepareEmpDetailsEntity(BasicInfoDTO basicInfo, AddressInfoDTO addressInfo, Employee employee, Integer createdBy) {
        if (basicInfo == null) throw new ResourceNotFoundException("Basic Info is required");
        EmpDetails empDetails = new EmpDetails();
        empDetails.setEmployee_id(employee);
        empDetails.setAdhaar_name(basicInfo.getAdhaarName());
        empDetails.setDate_of_birth(basicInfo.getDateOfBirth());
        empDetails.setPersonal_email(basicInfo.getEmail());
        if (basicInfo.getEmergencyPhNo() == null || basicInfo.getEmergencyPhNo().trim().isEmpty()) {
            throw new ResourceNotFoundException("Emergency contact phone number is required");
        }
        empDetails.setEmergency_ph_no(basicInfo.getEmergencyPhNo().trim());
        if (basicInfo.getEmergencyRelationId() != null && basicInfo.getEmergencyRelationId() > 0) {
            empDetails.setRelation_id(relationRepository.findById(basicInfo.getEmergencyRelationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Emergency Relation not found")));
        } else {
            empDetails.setRelation_id(null);
        }
        empDetails.setAdhaar_no(basicInfo.getAadharNum());
        empDetails.setPancard_no(basicInfo.getPancardNum());
        empDetails.setAdhaar_enrolment_no(basicInfo.getAadharEnrolmentNum());
        empDetails.setPassout_year(0);
        empDetails.setIs_active(1);
        empDetails.setStatus("ACTIVE");
        if (basicInfo.getBloodGroupId() == null) throw new ResourceNotFoundException("BloodGroup ID is required");
        empDetails.setBloodGroup_id(bloodGroupRepository.findByIdAndIsActive(basicInfo.getBloodGroupId(), 1)
                .orElseThrow(() -> new ResourceNotFoundException("Active BloodGroup not found")));
        if (basicInfo.getCasteId() == null) throw new ResourceNotFoundException("Caste ID is required");
        empDetails.setCaste_id(casteRepository.findById(basicInfo.getCasteId())
                .orElseThrow(() -> new ResourceNotFoundException("Caste not found")));
        if (basicInfo.getReligionId() == null) throw new ResourceNotFoundException("Religion ID is required");
        empDetails.setReligion_id(relegionRepository.findById(basicInfo.getReligionId())
                .orElseThrow(() -> new ResourceNotFoundException("Religion not found")));
        if (basicInfo.getMaritalStatusId() == null) throw new ResourceNotFoundException("MaritalStatus ID is required");
        empDetails.setMarital_status_id(maritalStatusRepository.findByIdAndIsActive(basicInfo.getMaritalStatusId(), 1)
                .orElseThrow(() -> new ResourceNotFoundException("Active MaritalStatus not found")));
        if (createdBy != null && createdBy > 0) {
            empDetails.setCreated_by(createdBy);
            empDetails.setCreated_date(new Timestamp(System.currentTimeMillis()));
        }
        return empDetails;
    }

    public List<BankDetails> prepareBankEntities(BankInfoDTO bankInfo, Employee employee, Integer createdBy) {
        List<BankDetails> bankList = new ArrayList<>();
        if (bankInfo == null) return bankList;
        EmpPaymentType paymentType = null;
        if (bankInfo.getPaymentTypeId() != null && bankInfo.getPaymentTypeId() > 0) {
            paymentType = empPaymentTypeRepository.findByIdAndIsActive(bankInfo.getPaymentTypeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Payment Type not found"));
        }
        if (bankInfo.getPersonalAccount() != null) {
            BankDetails personalAccount = new BankDetails();
            personalAccount.setEmpId(employee);
            personalAccount.setAccType("PERSONAL");
            personalAccount.setBankName(bankInfo.getPersonalAccount().getBankName());
            personalAccount.setBankBranch(null);
            personalAccount.setBankHolderName(bankInfo.getPersonalAccount().getAccountHolderName());
            if (bankInfo.getSalaryAccount() == null) {
                personalAccount.setEmpPaymentType(paymentType);
            } else {
                personalAccount.setEmpPaymentType(null);
            }
            if (bankInfo.getPersonalAccount().getAccountNo() != null) {
                try {
                    personalAccount.setAccNo(Long.parseLong(bankInfo.getPersonalAccount().getAccountNo()));
                } catch (NumberFormatException e) {
                    throw new ResourceNotFoundException("Invalid account number format.");
                }
            } else {
                throw new ResourceNotFoundException("Account number is required");
            }
            if (bankInfo.getPersonalAccount().getIfscCode() != null) {
                personalAccount.setIfscCode(bankInfo.getPersonalAccount().getIfscCode());
            } else {
                throw new ResourceNotFoundException("IFSC Code is required");
            }
            personalAccount.setNetPayable(null);
            personalAccount.setIsActive(1);
            if (createdBy != null && createdBy > 0) {
                personalAccount.setCreatedBy(createdBy);
                personalAccount.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            }
            bankList.add(personalAccount);
        }
        if (bankInfo.getSalaryAccount() != null && bankInfo.getSalaryAccount().getAccountNo() != null && !bankInfo.getSalaryAccount().getAccountNo().trim().isEmpty()) {
            BankDetails salaryAccount = new BankDetails();
            salaryAccount.setEmpId(employee);
            salaryAccount.setAccType("SALARY");
            // Handle bank branch: can provide either ID or name
            if (bankInfo.getBankBranchId() != null && bankInfo.getBankBranchId() > 0) {
                // If ID is provided, validate it exists in master and get the name
                if (bankInfo.getBankBranchName() != null && !bankInfo.getBankBranchName().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Please provide either bankBranchId OR bankBranchName, not both.");
                }
                OrgBankBranch orgBankBranch = orgBankBranchRepository.findById(bankInfo.getBankBranchId())
                        .orElseThrow(() -> new ResourceNotFoundException("Organization Bank Branch not found"));
                if (orgBankBranch.getBranch_name() != null && !orgBankBranch.getBranch_name().trim().isEmpty()) {
                    salaryAccount.setBankBranch(orgBankBranch.getBranch_name());
                }
            } else if (bankInfo.getBankBranchName() != null && !bankInfo.getBankBranchName().trim().isEmpty()) {
                // If name is provided directly, store it (no validation against master)
                salaryAccount.setBankBranch(bankInfo.getBankBranchName().trim());
            }
            // If neither ID nor name is provided, bankBranch remains null (optional field)
            salaryAccount.setEmpPaymentType(paymentType);
            if (bankInfo.getBankId() != null && bankInfo.getBankId() > 0) {
                OrgBank orgBank = orgBankRepository.findById(bankInfo.getBankId())
                        .orElseThrow(() -> new ResourceNotFoundException("Organization Bank not found"));
                if (orgBank.getBank_name() != null && !orgBank.getBank_name().trim().isEmpty()) {
                    salaryAccount.setBankName(orgBank.getBank_name());
                }
                if (bankInfo.getSalaryAccount().getIfscCode() != null && !bankInfo.getSalaryAccount().getIfscCode().trim().isEmpty()) {
                    salaryAccount.setIfscCode(bankInfo.getSalaryAccount().getIfscCode());
                } else if (orgBank.getIfsc_code() != null && !orgBank.getIfsc_code().trim().isEmpty()) {
                    salaryAccount.setIfscCode(orgBank.getIfsc_code());
                } else {
                    throw new ResourceNotFoundException("IFSC Code is required");
                }
            } else {
                if (bankInfo.getSalaryAccount().getIfscCode() != null && !bankInfo.getSalaryAccount().getIfscCode().trim().isEmpty()) {
                    salaryAccount.setIfscCode(bankInfo.getSalaryAccount().getIfscCode());
                } else {
                    throw new ResourceNotFoundException("IFSC Code is required");
                }
            }
            if (bankInfo.getSalaryAccount().getAccountHolderName() != null && !bankInfo.getSalaryAccount().getAccountHolderName().trim().isEmpty()) {
                salaryAccount.setBankHolderName(bankInfo.getSalaryAccount().getAccountHolderName());
            } else {
                salaryAccount.setBankHolderName((employee.getFirst_name() + " " + employee.getLast_name()).trim());
            }
            if (bankInfo.getSalaryAccount().getAccountNo() != null) {
                try {
                    salaryAccount.setAccNo(Long.parseLong(bankInfo.getSalaryAccount().getAccountNo()));
                } catch (NumberFormatException e) {
                    throw new ResourceNotFoundException("Invalid account number format.");
                }
            } else {
                throw new ResourceNotFoundException("Account number is required");
            }
            salaryAccount.setNetPayable(null);
            salaryAccount.setIsActive(1);
            if (createdBy != null && createdBy > 0) {
                salaryAccount.setCreatedBy(createdBy);
                salaryAccount.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            }
            bankList.add(salaryAccount);
        }
        return bankList;
    }

    public void prepareCategoryInfoUpdates(CategoryInfoDTO categoryInfo, Employee employee) {
        if (categoryInfo == null) return;
        if (categoryInfo.getEmployeeTypeId() != null) {
            employee.setEmployee_type_id(employeeTypeRepository.findById(categoryInfo.getEmployeeTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Employee Type not found")));
        }
        if (categoryInfo.getDepartmentId() != null) {
            employee.setDepartment(departmentRepository.findById(categoryInfo.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found")));
        }
        if (categoryInfo.getDesignationId() != null) {
            employee.setDesignation(designationRepository.findById(categoryInfo.getDesignationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Designation not found")));
        }
    }

    public void updateEmployeeEntity(Employee employee, BasicInfoDTO basicInfo) {
        if (basicInfo == null) return;
        if (basicInfo.getFirstName() != null && !basicInfo.getFirstName().trim().isEmpty()) employee.setFirst_name(basicInfo.getFirstName());
        if (basicInfo.getLastName() != null && !basicInfo.getLastName().trim().isEmpty()) employee.setLast_name(basicInfo.getLastName());
        if (basicInfo.getDateOfJoin() != null) employee.setDate_of_join(basicInfo.getDateOfJoin());
        if (basicInfo.getPrimaryMobileNo() != null && basicInfo.getPrimaryMobileNo() > 0) employee.setPrimary_mobile_no(basicInfo.getPrimaryMobileNo());
        employee.setEmail(null);
        if (basicInfo.getTotalExperience() != null) employee.setTotal_experience(basicInfo.getTotalExperience().doubleValue());
        if (basicInfo.getAge() != null) employee.setAge(basicInfo.getAge());
        if (basicInfo.getTempPayrollId() != null && !basicInfo.getTempPayrollId().trim().isEmpty()) employee.setTempPayrollId(basicInfo.getTempPayrollId());
        if (basicInfo.getCreatedBy() != null && basicInfo.getCreatedBy() > 0) employee.setCreated_by(basicInfo.getCreatedBy());
        if (basicInfo.getCampusId() != null) {
            employee.setCampus_id(campusRepository.findByCampusIdAndIsActive(basicInfo.getCampusId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Campus not found")));
        }
        if (basicInfo.getBuildingId() != null && basicInfo.getBuildingId() > 0) {
            Building building = buildingRepository.findById(basicInfo.getBuildingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Building not found"));
            if (building.getIsActive() != 1) throw new ResourceNotFoundException("Building is not active");
            employee.setBuilding_id(building);
        } else if (basicInfo.getBuildingId() != null && basicInfo.getBuildingId() == 0) {
            employee.setBuilding_id(null);
        }
        if (basicInfo.getGenderId() != null) {
            employee.setGender(genderRepository.findByIdAndIsActive(basicInfo.getGenderId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Gender not found")));
        }
        if (basicInfo.getCategoryId() != null) {
            employee.setCategory(categoryRepository.findByIdAndIsActive(basicInfo.getCategoryId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Category not found")));
        }
        if (basicInfo.getEmpTypeId() != null) {
            employee.setEmployee_type_id(employeeTypeRepository.findByIdAndIsActive(basicInfo.getEmpTypeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active EmployeeType not found")));
        }
        if (basicInfo.getQualificationId() != null) {
            employee.setQualification_id(qualificationRepository.findById(basicInfo.getQualificationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Qualification not found with ID: " + basicInfo.getQualificationId())));
        }
        if (basicInfo.getEmpWorkModeId() != null) {
            employee.setWorkingMode_id(workingModeRepository.findByIdAndIsActive(basicInfo.getEmpWorkModeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active WorkingMode not found")));
        }
        if (basicInfo.getJoinTypeId() != null) {
            employee.setJoin_type_id(joiningAsRepository.findByIdAndIsActive(basicInfo.getJoinTypeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active JoiningAs not found")));
            if (basicInfo.getJoinTypeId() == 3) {
                if (basicInfo.getReplacedByEmpId() == null || basicInfo.getReplacedByEmpId() <= 0) {
                    throw new ResourceNotFoundException("replacedByEmpId is required when joinTypeId is 3.");
                }
                employee.setEmployee_replaceby_id(employeeRepository.findByIdAndIs_active(basicInfo.getReplacedByEmpId(), 0)
                        .orElseThrow(() -> new ResourceNotFoundException("Inactive Replacement Employee not found")));
            } else if (basicInfo.getReplacedByEmpId() != null && basicInfo.getReplacedByEmpId() > 0) {
                employee.setEmployee_replaceby_id(employeeRepository.findByIdAndIs_active(basicInfo.getReplacedByEmpId(), 0).orElse(null));
            } else {
                employee.setEmployee_replaceby_id(null);
            }
            if (basicInfo.getJoinTypeId() == 4) {
                if (basicInfo.getContractStartDate() != null) {
                    employee.setContract_start_date(basicInfo.getContractStartDate());
                } else if (basicInfo.getDateOfJoin() != null) {
                    employee.setContract_start_date(basicInfo.getDateOfJoin());
                }
                if (basicInfo.getContractEndDate() != null) {
                    employee.setContract_end_date(basicInfo.getContractEndDate());
                } else {
                    java.sql.Date startDate = basicInfo.getContractStartDate() != null ? basicInfo.getContractStartDate() : basicInfo.getDateOfJoin();
                    if (startDate != null) {
                        long oneYearInMillis = 365L * 24 * 60 * 60 * 1000;
                        java.util.Date endDateUtil = new java.util.Date(startDate.getTime() + oneYearInMillis);
                        employee.setContract_end_date(new java.sql.Date(endDateUtil.getTime()));
                    }
                }
            }
        }
        if (basicInfo.getModeOfHiringId() != null) {
            employee.setModeOfHiring_id(modeOfHiringRepository.findByIdAndIsActive(basicInfo.getModeOfHiringId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active ModeOfHiring not found")));
        }
        if (basicInfo.getReferenceEmpId() != null && basicInfo.getReferenceEmpId() > 0) {
            employee.setEmployee_reference(employeeRepository.findByIdAndIs_active(basicInfo.getReferenceEmpId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Reference Employee not found")));
        } else {
            employee.setEmployee_reference(null);
        }
        if (basicInfo.getHiredByEmpId() != null && basicInfo.getHiredByEmpId() > 0) {
            employee.setEmployee_hired(employeeRepository.findByIdAndIs_active(basicInfo.getHiredByEmpId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Hired By Employee not found")));
        } else {
            employee.setEmployee_hired(null);
        }
        if (basicInfo.getManagerId() != null && basicInfo.getManagerId() > 0) {
            employee.setEmployee_manager_id(employeeRepository.findByIdAndIs_active(basicInfo.getManagerId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Manager not found")));
        } else {
            employee.setEmployee_manager_id(null);
        }
        if (basicInfo.getReportingManagerId() != null && basicInfo.getReportingManagerId() > 0) {
            employee.setEmployee_reporting_id(employeeRepository.findByIdAndIs_active(basicInfo.getReportingManagerId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Reporting Manager not found")));
        } else {
            employee.setEmployee_reporting_id(null);
        }
        if (basicInfo.getPreChaitanyaId() != null && basicInfo.getPreChaitanyaId() > 0) {
            employee.setPre_chaitanya_id(employeeRepository.findByIdAndIs_active(basicInfo.getPreChaitanyaId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("Previous Chaitanya Employee not found or active")));
        } else {
            employee.setPre_chaitanya_id(null);
        }
    }

    public void updateEmpDetailsFields(EmpDetails target, EmpDetails source) {
        target.setAdhaar_name(source.getAdhaar_name());
        target.setDate_of_birth(source.getDate_of_birth());
        target.setPersonal_email(source.getPersonal_email());
        target.setEmergency_ph_no(source.getEmergency_ph_no());
        target.setRelation_id(source.getRelation_id());
        target.setAdhaar_no(source.getAdhaar_no());
        target.setPancard_no(source.getPancard_no());
        target.setAdhaar_enrolment_no(source.getAdhaar_enrolment_no());
        target.setBloodGroup_id(source.getBloodGroup_id());
        target.setCaste_id(source.getCaste_id());
        target.setReligion_id(source.getReligion_id());
        target.setMarital_status_id(source.getMarital_status_id());
        target.setIs_active(source.getIs_active());
        target.setStatus(source.getStatus());
    }

    public void updateEmpDetailsFieldsExceptEmail(EmpDetails target, EmpDetails source) {
        target.setAdhaar_name(source.getAdhaar_name());
        target.setDate_of_birth(source.getDate_of_birth());
        target.setEmergency_ph_no(source.getEmergency_ph_no());
        target.setRelation_id(source.getRelation_id());
        target.setAdhaar_no(source.getAdhaar_no());
        target.setPancard_no(source.getPancard_no());
        target.setAdhaar_enrolment_no(source.getAdhaar_enrolment_no());
        target.setBloodGroup_id(source.getBloodGroup_id());
        target.setCaste_id(source.getCaste_id());
        target.setReligion_id(source.getReligion_id());
        target.setMarital_status_id(source.getMarital_status_id());
        target.setIs_active(source.getIs_active());
        target.setStatus(source.getStatus());
    }

    public void saveAgreementInfo(AgreementInfoDTO agreementInfo, Employee employee) {
        if (agreementInfo == null) return;
        if (Boolean.TRUE.equals(agreementInfo.getIsCheckSubmit())) {
            if (agreementInfo.getChequeDetails() == null || agreementInfo.getChequeDetails().isEmpty()) {
                throw new ResourceNotFoundException("Cheque details are required when isCheckSubmit is true.");
            }
        }
        if (agreementInfo.getAgreementOrgId() != null) employee.setAgreement_org_id(agreementInfo.getAgreementOrgId());
        if (agreementInfo.getAgreementType() != null && !agreementInfo.getAgreementType().trim().isEmpty()) {
            employee.setAgreement_type(agreementInfo.getAgreementType());
        }
        if (agreementInfo.getIsCheckSubmit() != null) {
            if (Boolean.TRUE.equals(agreementInfo.getIsCheckSubmit())) {
                employee.setIs_check_submit(1);
            } else {
                employee.setIs_check_submit(null);
            }
        }
        if (Boolean.TRUE.equals(agreementInfo.getIsCheckSubmit()) && agreementInfo.getChequeDetails() != null && !agreementInfo.getChequeDetails().isEmpty()) {
            int empId = employee.getEmp_id();
            List<EmpChequeDetails> existingCheques = empChequeDetailsRepository.findAll().stream()
                    .filter(c -> c.getEmpId() != null && c.getEmpId().getEmp_id() == empId && c.getIsActive() == 1)
                    .collect(Collectors.toList());
            for (int i = 0; i < agreementInfo.getChequeDetails().size(); i++) {
                AgreementInfoDTO.ChequeDetailDTO chequeDTO = agreementInfo.getChequeDetails().get(i);
                if (chequeDTO == null) continue;
                if (chequeDTO.getChequeNo() == null) throw new ResourceNotFoundException("Cheque Number is required");
                if (chequeDTO.getChequeBankName() == null || chequeDTO.getChequeBankName().trim().isEmpty()) throw new ResourceNotFoundException("Cheque Bank Name is required");
                if (chequeDTO.getChequeBankIfscCode() == null || chequeDTO.getChequeBankIfscCode().trim().isEmpty()) throw new ResourceNotFoundException("Cheque Bank IFSC Code is required");
                if (i < existingCheques.size()) {
                    EmpChequeDetails existing = existingCheques.get(i);
                    existing.setChequeNo(chequeDTO.getChequeNo());
                    existing.setChequeBankName(chequeDTO.getChequeBankName().trim());
                    existing.setChequeBankIfscCode(chequeDTO.getChequeBankIfscCode().trim());
                    existing.setIsActive(1);
                    existing.setUpdatedDate(new java.sql.Timestamp(System.currentTimeMillis()));
                    empChequeDetailsRepository.save(existing);
                } else {
                    EmpChequeDetails cheque = new EmpChequeDetails();
                    cheque.setEmpId(employee);
                    cheque.setChequeNo(chequeDTO.getChequeNo());
                    cheque.setChequeBankName(chequeDTO.getChequeBankName().trim());
                    cheque.setChequeBankIfscCode(chequeDTO.getChequeBankIfscCode().trim());
                    cheque.setIsActive(1);
                    if (employee.getCreated_by() != null) {
                        cheque.setCreatedBy(employee.getCreated_by());
                    } else {
                        cheque.setCreatedBy(1);
                    }
                    cheque.setCreatedDate(new java.sql.Timestamp(System.currentTimeMillis()));
                    empChequeDetailsRepository.save(cheque);
                }
            }
            if (existingCheques.size() > agreementInfo.getChequeDetails().size()) {
                for (int i = agreementInfo.getChequeDetails().size(); i < existingCheques.size(); i++) {
                    existingCheques.get(i).setIsActive(0);
                    existingCheques.get(i).setUpdatedDate(new java.sql.Timestamp(System.currentTimeMillis()));
                    empChequeDetailsRepository.save(existingCheques.get(i));
                }
            }
        } else {
            int empId = employee.getEmp_id();
            List<EmpChequeDetails> existingCheques = empChequeDetailsRepository.findAll().stream()
                    .filter(c -> c.getEmpId() != null && c.getEmpId().getEmp_id() == empId && c.getIsActive() == 1)
                    .collect(Collectors.toList());
            for (EmpChequeDetails existing : existingCheques) {
                existing.setIsActive(0);
                existing.setUpdatedDate(new java.sql.Timestamp(System.currentTimeMillis()));
                empChequeDetailsRepository.save(existing);
            }
        }
    }
}