package com.employee.service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import com.employee.dto.AddressInfoDTO;
import com.employee.dto.AgreementInfoDTO;
import com.employee.dto.BankInfoDTO;
import com.employee.dto.BasicInfoDTO;
import com.employee.dto.CategoryInfoDTO;
import com.employee.dto.DocumentDTO;
import com.employee.dto.EmployeeOnboardingDTO;
import com.employee.dto.FamilyInfoDTO;
import com.employee.dto.PreviousEmployerInfoDTO;
import com.employee.dto.QualificationDTO;
import com.employee.dto.RemainingTabsDTO;
import com.employee.dto.RemainingTabsResponseDTO;
import com.employee.dto.TempPayrollIdResponseDTO;
import com.employee.entity.BankDetails;
import com.employee.entity.EmpChequeDetails;
import com.employee.entity.EmpaddressInfo;
import com.employee.entity.EmpDetails;
import com.employee.entity.EmpDocuments;
import com.employee.entity.EmpExperienceDetails;
import com.employee.entity.EmpFamilyDetails;
import com.employee.entity.EmpPfDetails;
import com.employee.entity.EmpQualification;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.Campus;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.BloodGroupRepository;
import com.employee.repository.CampusRepository;
import com.employee.repository.CasteRepository;
import com.employee.repository.CategoryRepository;
import com.employee.repository.CityRepository;
import com.employee.repository.CountryRepository;
import com.employee.repository.DepartmentRepository;
import com.employee.repository.DesignationRepository;
import com.employee.repository.DistrictRepository;
import com.employee.repository.EmpaddressInfoRepository;
import com.employee.repository.EmpChequeDetailsRepository;
import com.employee.repository.EmpDetailsRepository;
import com.employee.repository.EmpDocTypeRepository;
import com.employee.repository.EmpDocumentsRepository;
import com.employee.repository.EmpExperienceDetailsRepository;
import com.employee.repository.EmpFamilyDetailsRepository;
import com.employee.repository.EmpPfDetailsRepository;
import com.employee.repository.EmpQualificationRepository;
import com.employee.repository.EmpSubjectRepository;
import com.employee.repository.EmpPaymentTypeRepository;
import com.employee.repository.EmployeeCheckListStatusRepository;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.EmployeeTypeRepository;
import com.employee.repository.GenderRepository;
import com.employee.repository.JoiningAsRepository;
import com.employee.repository.MaritalStatusRepository;
import com.employee.repository.ModeOfHiringRepository;
import com.employee.repository.QualificationDegreeRepository;
import com.employee.repository.QualificationRepository;
import com.employee.repository.RelationRepository;
import com.employee.repository.RelegionRepository;
import com.employee.repository.SkillTestDetailsRepository;
import com.employee.repository.StateRepository;
import com.employee.repository.WorkingModeRepository;
import com.employee.repository.BankDetailsRepository;
import com.employee.repository.OrgBankRepository;
import com.employee.repository.OrgBankBranchRepository;
import com.employee.repository.SubjectRepository;
import com.employee.entity.EmpSubject;
import com.employee.entity.EmpPaymentType;
import com.employee.entity.OrgBank;
import com.employee.entity.OrgBankBranch;

@Service
@Transactional
public class EmployeeService {

       private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

       @Autowired
       private EmployeeRepository employeeRepository;
       @Autowired
       private EmpDetailsRepository empDetailsRepository;
       @Autowired
       private EmpPfDetailsRepository empPfDetailsRepository;
       @Autowired
       private EmpaddressInfoRepository empaddressInfoRepository;
       @Autowired
       private EmpFamilyDetailsRepository empFamilyDetailsRepository;
       @Autowired
       private EmpExperienceDetailsRepository empExperienceDetailsRepository;
       @Autowired
       private EmpQualificationRepository empQualificationRepository;
       @Autowired
       private EmpDocumentsRepository empDocumentsRepository;
       @Autowired
       private BankDetailsRepository bankDetailsRepository;
       @Autowired
       private DepartmentRepository departmentRepository;
       @Autowired
       private GenderRepository genderRepository;
       @Autowired
       private BloodGroupRepository bloodGroupRepository;
       @Autowired
       private CasteRepository casteRepository;
       @Autowired
       private RelegionRepository relegionRepository;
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
       private EmployeeCheckListStatusRepository employeeCheckListStatusRepository;
       @Autowired
       private MaritalStatusRepository maritalStatusRepository;
       @Autowired
       private CountryRepository countryRepository;
       @Autowired
       private StateRepository stateRepository;
       @Autowired
       private CityRepository cityRepository;
       @Autowired
       private DistrictRepository districtRepository;
       @Autowired
       private RelationRepository relationRepository;
       @Autowired
       private EmpDocTypeRepository empDocTypeRepository;
       @Autowired
       private EmpSubjectRepository empSubjectRepository;
       @Autowired
       private SubjectRepository subjectRepository;
       @Autowired
       private SkillTestDetailsRepository skillTestDetlRepository;
       @Autowired
       private CampusRepository campusRepository;
       @Autowired
       private EmpPaymentTypeRepository empPaymentTypeRepository;
       @Autowired
       private OrgBankRepository orgBankRepository;
       @Autowired
       private EmpChequeDetailsRepository empChequeDetailsRepository;
       @Autowired
       private OrgBankBranchRepository orgBankBranchRepository;
       @Autowired
       private SkillTestDetailsRepository skillTestDetailsRepository;
       @Autowired
       private ModelMapper modelMapper;
       @PersistenceContext
       private EntityManager entityManager;
       @Autowired
       private EmployeeValidationService employeeValidationService;
       @Autowired
       private EmployeeEntityPreparationService entityPreparationService;

       public EmployeeOnboardingDTO onboardEmployee(EmployeeOnboardingDTO onboardingDTO) {
              try {
                     employeeValidationService.validateOnboardingData(onboardingDTO);
                     employeeValidationService.performPreFlightChecks(onboardingDTO);
              } catch (Exception e) {
                     logger.error("❌ ERROR: Employee onboarding failed DURING VALIDATION. NO ID consumed. Error will be thrown before employee.save(). Root cause: {}",
                                   e.getMessage(), e);
                     throw e;
              }
              Employee employee = null;
              boolean isUpdate = false;
              // Check if employee already exists by temp_payroll_id
              if (onboardingDTO.getBasicInfo() != null &&
                            onboardingDTO.getBasicInfo().getTempPayrollId() != null &&
                            !onboardingDTO.getBasicInfo().getTempPayrollId().trim().isEmpty()) {
                     Optional<Employee> existingEmployee = employeeRepository.findByTempPayrollId(
                                   onboardingDTO.getBasicInfo().getTempPayrollId().trim());
                     if (existingEmployee.isPresent()) {
                            employee = existingEmployee.get();
                            isUpdate = true;
                            logger.info("🔄 UPDATE MODE: Employee with temp_payroll_id '{}' already exists (emp_id: {}). Updating existing employee and child tables.",
                                          onboardingDTO.getBasicInfo().getTempPayrollId(), employee.getEmp_id());

                            // Check if status is "Back to Campus" - update to "Pending at DO" and clear
                            // remarks

                            if (employee.getEmp_check_list_status_id() != null) {

                                   String currentStatus = employee.getEmp_check_list_status_id()
                                                 .getCheck_app_status_name();

                                   if ("Back to Campus".equals(currentStatus)) {

                                          EmployeeCheckListStatus pendingAtDOStatus = employeeCheckListStatusRepository
                                                        .findByCheck_app_status_name("Pending at DO")

                                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                                      "EmployeeCheckListStatus with name 'Pending at DO' not found"));

                                          employee.setEmp_check_list_status_id(pendingAtDOStatus);

                                          // Clear remarks when re-forwarding from "Back to Campus" to "Pending at DO"

                                          employee.setRemarks(null);

                                          logger.info("✅ Updated status from 'Back to Campus' to 'Pending at DO' and cleared remarks for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                   }

                            }

                            // Note: We will UPDATE existing child entities instead of deleting them

                            // This preserves data integrity and avoids deletion issues

                     }

              }

              try {

                     if (!isUpdate) {

                            // INSERT MODE: Create new employee

                            employee = entityPreparationService.prepareEmployeeEntity(onboardingDTO.getBasicInfo());

                            logger.info("➕ INSERT MODE: Creating new employee with temp_payroll_id: {}",

                                          onboardingDTO.getBasicInfo() != null
                                                        ? onboardingDTO.getBasicInfo().getTempPayrollId()
                                                        : "N/A");

                     } else {

                            // UPDATE MODE: Update existing employee fields

                            entityPreparationService.updateEmployeeEntity(employee, onboardingDTO.getBasicInfo());

                            logger.info("🔄 UPDATE MODE: Updating existing employee (emp_id: {})",
                                          employee.getEmp_id());

                     }

                     // Only previous UAN and previous ESI numbers are stored at HR level (not
                     // current PF/ESI/UAN)

                     // Get createdBy from DTO - check root level first, then basicInfo as fallback
                     Integer createdBy = onboardingDTO.getCreatedBy();
                     if (createdBy == null && onboardingDTO.getBasicInfo() != null) {
                         createdBy = onboardingDTO.getBasicInfo().getCreatedBy();
                     }

                     EmpPfDetails empPfDetails = entityPreparationService
                                   .prepareEmpPfDetailsEntity(onboardingDTO.getBasicInfo(), employee, createdBy);

                     EmpDetails empDetails = entityPreparationService.prepareEmpDetailsEntity(
                                   onboardingDTO.getBasicInfo(), onboardingDTO.getAddressInfo(), employee, createdBy);

                     List<EmpaddressInfo> addressEntities = entityPreparationService
                                   .prepareAddressEntities(onboardingDTO.getAddressInfo(), employee, createdBy);

                     List<EmpFamilyDetails> familyEntities = entityPreparationService
                                   .prepareFamilyEntities(onboardingDTO.getFamilyInfo(), employee, createdBy);

                     List<EmpExperienceDetails> experienceEntities = entityPreparationService
                                   .prepareExperienceEntities(onboardingDTO.getPreviousEmployerInfo(), employee, createdBy);

                     List<EmpQualification> qualificationEntities = entityPreparationService
                                   .prepareQualificationEntities(onboardingDTO.getQualification(), employee, createdBy);

                     List<EmpDocuments> documentEntities = entityPreparationService
                                   .prepareDocumentEntities(onboardingDTO.getDocuments(), employee, createdBy);

                     List<BankDetails> bankEntities = entityPreparationService
                                   .prepareBankEntities(onboardingDTO.getBankInfo(), employee, createdBy);

                     entityPreparationService.prepareCategoryInfoUpdates(onboardingDTO.getCategoryInfo(), employee);

                     employeeValidationService.validatePreparedEntities(employee, empDetails, empPfDetails,
                                   addressEntities, familyEntities,

                                   experienceEntities, qualificationEntities, documentEntities, bankEntities);

                     if (!isUpdate) {

                            // INSERT MODE: Save new employee (generates new emp_id)

                            employee = employeeRepository.save(employee);

                            logger.info("✅ Employee ID {} generated and consumed from sequence - proceeding with child entity saves",
                                          employee.getEmp_id());

                     } else {

                            // UPDATE MODE: Save existing employee (emp_id already exists)
                            // Set updated_by and updated_date ONLY if status is "Confirm"
                            if (employee.getEmp_check_list_status_id() != null) {
                                String currentStatus = employee.getEmp_check_list_status_id().getCheck_app_status_name();
                                if ("Confirm".equals(currentStatus)) {
                                    Integer updatedBy = onboardingDTO.getUpdatedBy() != null ? onboardingDTO.getUpdatedBy() : 1;
                                    employee.setUpdated_by(updatedBy);
                                    employee.setUpdated_date(new Timestamp(System.currentTimeMillis()));
                                }
                            }

                            employee = employeeRepository.save(employee);

                            logger.info("✅ Employee ID {} updated - proceeding with child entity saves",
                                          employee.getEmp_id());

                     }

                     // Only previous UAN and previous ESI numbers are stored (not current
                     // PF/ESI/UAN)

                     if (empPfDetails != null) {

                            empPfDetails.setEmployee_id(employee);

                            // Update existing or create new

                            if (isUpdate) {

                                   Optional<EmpPfDetails> existingPfDetails = empPfDetailsRepository
                                                 .findByEmployeeId(employee.getEmp_id());

                                   if (existingPfDetails.isPresent()) {

                                          // Update existing record

                                          EmpPfDetails existing = existingPfDetails.get();

                                          existing.setPre_uan_no(empPfDetails.getPre_uan_no());

                                          existing.setPre_esi_no(empPfDetails.getPre_esi_no());

                                          existing.setIs_active(empPfDetails.getIs_active());
                                          
                                          // Set updated_by and updated_date
                                          Integer updatedBy = onboardingDTO.getUpdatedBy() != null ? onboardingDTO.getUpdatedBy() : 1;
                                          existing.setUpdated_by(updatedBy);
                                          existing.setUpdated_date(new Timestamp(System.currentTimeMillis()));

                                          empPfDetailsRepository.save(existing);

                                          logger.info("Updated existing EmpPfDetails for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                   } else {

                                          // Create new record

                                          empPfDetailsRepository.save(empPfDetails);

                                          logger.info("Created new EmpPfDetails for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                   }

                            } else {

                                   // INSERT MODE: Create new

                                   empPfDetailsRepository.save(empPfDetails);

                            }

                     }

                     // Update or create EmpDetails

                     empDetails.setEmployee_id(employee);

                     if (isUpdate) {

                            // First, try to find by emp_id

                            Optional<EmpDetails> existingDetails = empDetailsRepository.findById(employee.getEmp_id());

                            if (existingDetails.isPresent()) {

                                   // Update existing record - copy all fields from new to existing

                                   EmpDetails existing = existingDetails.get();

                                   entityPreparationService.updateEmpDetailsFields(existing, empDetails);
                                   
                                   // Set updated_by and updated_date
                                   Integer updatedBy = onboardingDTO.getUpdatedBy() != null ? onboardingDTO.getUpdatedBy() : 1;
                                   existing.setUpdated_by(updatedBy);
                                   existing.setUpdated_date(new Timestamp(System.currentTimeMillis()));

                                   empDetailsRepository.save(existing);

                                   logger.info("Updated existing EmpDetails for employee (emp_id: {})",
                                                 employee.getEmp_id());

                            } else {

                                   // Not found by emp_id - check by email if email is provided

                                   if (empDetails.getPersonal_email() != null
                                                 && !empDetails.getPersonal_email().trim().isEmpty()) {

                                          Optional<EmpDetails> existingByEmail = empDetailsRepository
                                                        .findByPersonal_email(empDetails.getPersonal_email().trim());

                                          if (existingByEmail.isPresent()) {

                                                 // Email already exists - update that record (preserve email, update
                                                 // other fields)

                                                 EmpDetails existing = existingByEmail.get();

                                                 // Update all fields except email (preserve existing email to avoid
                                                 // unique constraint violation)

                                                 entityPreparationService.updateEmpDetailsFieldsExceptEmail(existing,
                                                               empDetails);

                                                 // Update employee_id to point to current employee

                                                 existing.setEmployee_id(employee);

                                                 empDetailsRepository.save(existing);

                                                 logger.info("Updated existing EmpDetails found by email for employee (emp_id: {}), email: {}",

                                                               employee.getEmp_id(), empDetails.getPersonal_email());

                                          } else {

                                                 // Email doesn't exist - create new record

                                                 empDetailsRepository.save(empDetails);

                                                 logger.info("Created new EmpDetails for employee (emp_id: {})",
                                                               employee.getEmp_id());

                                          }

                                   } else {

                                          // No email provided - create new record

                                          empDetailsRepository.save(empDetails);

                                          logger.info("Created new EmpDetails for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                   }

                            }

                     } else {

                            // INSERT MODE: Check if email already exists before creating

                            if (empDetails.getPersonal_email() != null
                                          && !empDetails.getPersonal_email().trim().isEmpty()) {

                                   Optional<EmpDetails> existingByEmail = empDetailsRepository
                                                 .findByPersonal_email(empDetails.getPersonal_email().trim());

                                   if (existingByEmail.isPresent()) {

                                          // Email already exists - update that record (preserve email, update other
                                          // fields)

                                          EmpDetails existing = existingByEmail.get();

                                                 // Update all fields except email (preserve existing email to avoid unique
                                                 // constraint violation)

                                                 entityPreparationService.updateEmpDetailsFieldsExceptEmail(existing,
                                                               empDetails);

                                                 // Update employee_id to point to current employee

                                                 existing.setEmployee_id(employee);
                                                 
                                                 // Set updated_by and updated_date
                                                 Integer updatedBy = onboardingDTO.getUpdatedBy() != null ? onboardingDTO.getUpdatedBy() : 1;
                                                 existing.setUpdated_by(updatedBy);
                                                 existing.setUpdated_date(new Timestamp(System.currentTimeMillis()));

                                                 empDetailsRepository.save(existing);

                                          logger.info("Updated existing EmpDetails found by email during INSERT for employee (emp_id: {}), email: {}",

                                                        employee.getEmp_id(), empDetails.getPersonal_email());

                                   } else {

                                          // Email doesn't exist - create new record

                                          empDetailsRepository.save(empDetails);

                                          logger.info("Created new EmpDetails for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                   }

                            } else {

                                   // No email provided - create new record

                                   empDetailsRepository.save(empDetails);

                                   logger.info("Created new EmpDetails for employee (emp_id: {})",
                                                 employee.getEmp_id());

                            }

                     }

                     // Update or create list entities (UPDATE mode: overwrite existing, INSERT mode:
                     // create new)

                     if (isUpdate) {

                            // UPDATE MODE: Overwrite existing records
                            Integer updatedBy = onboardingDTO.getUpdatedBy() != null ? onboardingDTO.getUpdatedBy() : 1;

                            entityPreparationService.updateOrCreateAddressEntities(addressEntities, employee,
                                          onboardingDTO.getAddressInfo(), updatedBy);

                            entityPreparationService.updateOrCreateFamilyEntities(familyEntities, employee, updatedBy);

                            entityPreparationService.updateOrCreateExperienceEntities(experienceEntities, employee, updatedBy);

                            entityPreparationService.updateOrCreateQualificationEntities(qualificationEntities,
                                          employee, updatedBy);

                            entityPreparationService.updateOrCreateDocumentEntities(documentEntities, employee, updatedBy);

                            entityPreparationService.updateOrCreateBankEntities(bankEntities, employee, updatedBy);

                     } else {

                            // INSERT MODE: Create new records

                            for (EmpaddressInfo addr : addressEntities) {

                                   addr.setEmp_id(employee);

                                   addr.setIs_active(1);

                                   empaddressInfoRepository.save(addr);

                            }

                            for (EmpFamilyDetails family : familyEntities) {

                                   family.setEmp_id(employee);

                                   family.setIs_active(1);

                                   empFamilyDetailsRepository.save(family);

                            }

                            for (EmpExperienceDetails exp : experienceEntities) {

                                   try {

                                          exp.setEmployee_id(employee);

                                          exp.setIs_active(1);

                                          empExperienceDetailsRepository.save(exp);

                                   } catch (Exception e) {

                                          logger.error("❌ CRITICAL: Failed to save EmpExperienceDetails. Employee ID {} was already consumed. Company: {}, Error: {}",

                                                        employee.getEmp_id(), exp.getPre_organigation_name(),
                                                        e.getMessage(), e);

                                          throw new ResourceNotFoundException(
                                                        "Failed to save Experience Details for company: " +

                                                                      (exp.getPre_organigation_name() != null
                                                                                    ? exp.getPre_organigation_name()
                                                                                    : "Unknown")
                                                                      +

                                                                      ". Error: " + e.getMessage()
                                                                      + ". Note: Employee ID " + employee.getEmp_id()
                                                                      + " was already consumed.");

                                   }

                            }

                            for (EmpQualification qual : qualificationEntities) {

                                   qual.setEmp_id(employee);

                                   qual.setIs_active(1);

                                   empQualificationRepository.save(qual);

                            }

                            for (EmpDocuments doc : documentEntities) {

                                   doc.setEmp_id(employee);

                                   doc.setIs_active(1);

                                   empDocumentsRepository.save(doc);

                            }

                            for (BankDetails bank : bankEntities) {

                                   bank.setEmpId(employee);

                                   bank.setIsActive(1);

                                   bankDetailsRepository.save(bank);

                            }

                     }

                     // Save Family Group Photo as a document if provided

                     if (onboardingDTO.getFamilyInfo() != null
                                   && onboardingDTO.getFamilyInfo().getFamilyGroupPhotoPath() != null

                                   && !onboardingDTO.getFamilyInfo().getFamilyGroupPhotoPath().trim().isEmpty()) {

                            EmpDocuments familyPhotoDoc = entityPreparationService.createFamilyGroupPhotoDocument(
                                          onboardingDTO.getFamilyInfo().getFamilyGroupPhotoPath(), employee);

                            empDocumentsRepository.save(familyPhotoDoc);

                            logger.info("✅ Family Group Photo saved as document for Employee ID: {}",
                                          employee.getEmp_id());

                     }

                     // Note: qualification_id is now set from BasicInfoDTO.qualificationId (not from qualification tab's isHighest)
                     // Removed logic that sets qualification_id from isHighest flag

                     // Handle EmpSubject - update existing or create new

                     if (onboardingDTO.getCategoryInfo() != null
                                   && onboardingDTO.getCategoryInfo().getSubjectId() != null

                                   && onboardingDTO.getCategoryInfo().getSubjectId() > 0

                                   && onboardingDTO.getCategoryInfo().getAgreedPeriodsPerWeek() != null) {

                            if (isUpdate) {

                                   // Update existing or create new

                                   int empId = employee.getEmp_id();

                                   List<EmpSubject> existingEmpSubjects = empSubjectRepository.findAll().stream()

                                                 .filter(es -> es.getEmp_id() != null
                                                               && es.getEmp_id().getEmp_id() == empId)

                                                 .collect(Collectors.toList());

                                   if (!existingEmpSubjects.isEmpty()) {

                                          // Update first existing record

                                          EmpSubject existing = existingEmpSubjects.get(0);

                                          existing.setSubject_id(subjectRepository
                                                        .findById(onboardingDTO.getCategoryInfo().getSubjectId())

                                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                                      "Subject not found with ID: "
                                                                                    + onboardingDTO.getCategoryInfo()
                                                                                                  .getSubjectId())));

                                          existing.setAgree_no_period(
                                                        onboardingDTO.getCategoryInfo().getAgreedPeriodsPerWeek());

                                          existing.setOrientation_id(onboardingDTO.getCategoryInfo().getOrientationId()); // orientation_id is nullable, can be null

                                          existing.setIs_active(1);

                                          // Set updated_by and updated_date on update
                                          Integer updatedByForChildEntities = onboardingDTO.getUpdatedBy() != null ? onboardingDTO.getUpdatedBy() : null;
                                          if (updatedByForChildEntities != null && updatedByForChildEntities > 0) {
                                              existing.setUpdated_by(updatedByForChildEntities);
                                              existing.setUpdated_date(new Timestamp(System.currentTimeMillis()));
                                          }

                                          empSubjectRepository.save(existing);

                                          logger.info("Updated existing EmpSubject for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                          // Mark other existing records as inactive if there are multiple

                                          if (existingEmpSubjects.size() > 1) {

                                                 for (int i = 1; i < existingEmpSubjects.size(); i++) {

                                                        existingEmpSubjects.get(i).setIs_active(0);

                                                        empSubjectRepository.save(existingEmpSubjects.get(i));

                                                 }

                                                 logger.info("Marked {} additional EmpSubject records as inactive for employee (emp_id: {})",

                                                               existingEmpSubjects.size() - 1, employee.getEmp_id());

                                          }

                                   } else {

                                          // Create new record

                                          EmpSubject empSubject = new EmpSubject();

                                          empSubject.setEmp_id(employee);

                                          empSubject.setSubject_id(subjectRepository
                                                        .findById(onboardingDTO.getCategoryInfo().getSubjectId())

                                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                                      "Subject not found with ID: "
                                                                                    + onboardingDTO.getCategoryInfo()
                                                                                                  .getSubjectId())));

                                          empSubject.setAgree_no_period(
                                                        onboardingDTO.getCategoryInfo().getAgreedPeriodsPerWeek());

                                          empSubject.setOrientation_id(onboardingDTO.getCategoryInfo().getOrientationId()); // orientation_id is nullable, can be null

                                          empSubject.setIs_active(1);

                                          // Set created_by only if provided from frontend, otherwise don't set it (entity default will be used)
                                          Integer createdByForEmpSubject = onboardingDTO.getCreatedBy() != null ? onboardingDTO.getCreatedBy() : 
                                                              (onboardingDTO.getCategoryInfo() != null ? onboardingDTO.getCategoryInfo().getCreatedBy() : null);
                                          if (createdByForEmpSubject != null && createdByForEmpSubject > 0) {
                                              empSubject.setCreated_by(createdByForEmpSubject);
                                              empSubject.setCreated_date(new Timestamp(System.currentTimeMillis()));
                                          }
                                          // If createdBy is null, don't set created_by - entity default value will be used

                                          empSubjectRepository.save(empSubject);

                                          logger.info("Created new EmpSubject for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                   }

                            } else {

                                   // INSERT MODE: Create new

                                   EmpSubject empSubject = new EmpSubject();

                                   empSubject.setEmp_id(employee);

                                   empSubject.setSubject_id(subjectRepository
                                                 .findById(onboardingDTO.getCategoryInfo().getSubjectId())

                                                 .orElseThrow(() -> new ResourceNotFoundException(
                                                               "Subject not found with ID: " + onboardingDTO
                                                                             .getCategoryInfo().getSubjectId())));

                                   empSubject.setAgree_no_period(
                                                 onboardingDTO.getCategoryInfo().getAgreedPeriodsPerWeek());

                                   empSubject.setOrientation_id(onboardingDTO.getCategoryInfo().getOrientationId()); // orientation_id is nullable, can be null

                                   empSubject.setIs_active(1);

                                   // Set created_by only if provided from frontend, otherwise don't set it (entity default will be used)
                                   Integer createdByForEmpSubjectInsert = onboardingDTO.getCreatedBy() != null ? onboardingDTO.getCreatedBy() : 
                                                       (onboardingDTO.getCategoryInfo() != null ? onboardingDTO.getCategoryInfo().getCreatedBy() : null);
                                   if (createdByForEmpSubjectInsert != null && createdByForEmpSubjectInsert > 0) {
                                       empSubject.setCreated_by(createdByForEmpSubjectInsert);
                                       empSubject.setCreated_date(new Timestamp(System.currentTimeMillis()));
                                   }
                                   // If createdBy is null, don't set created_by - entity default value will be used

                                   empSubjectRepository.save(empSubject);

                            }

                     }

                     // Set updated_by and updated_date ONLY if status is "Confirm"
                     if (employee.getEmp_check_list_status_id() != null) {
                         String currentStatus = employee.getEmp_check_list_status_id().getCheck_app_status_name();
                         if ("Confirm".equals(currentStatus)) {
                             Integer updatedBy = onboardingDTO.getUpdatedBy() != null ? onboardingDTO.getUpdatedBy() : 1;
                             employee.setUpdated_by(updatedBy);
                             employee.setUpdated_date(new Timestamp(System.currentTimeMillis()));
                         }
                     }
                     
                     employeeRepository.save(employee);

                     // Save Agreement Info and Cheque Details (after employee is saved to get
                     // emp_id)

                     entityPreparationService.saveAgreementInfo(onboardingDTO.getAgreementInfo(), employee);

                     // Save employee again to persist agreement fields
                     // Update timestamp ONLY if status is "Confirm"
                     if (employee.getEmp_check_list_status_id() != null) {
                         String currentStatus = employee.getEmp_check_list_status_id().getCheck_app_status_name();
                         if ("Confirm".equals(currentStatus)) {
                             Integer updatedBy = onboardingDTO.getUpdatedBy() != null ? onboardingDTO.getUpdatedBy() : 1;
                             employee.setUpdated_by(updatedBy);
                             employee.setUpdated_date(new Timestamp(System.currentTimeMillis()));
                         }
                     }
                     employeeRepository.save(employee);

                     if (onboardingDTO.getBasicInfo() != null) {

                            onboardingDTO.getBasicInfo().setEmpId(employee.getEmp_id());

                     }

                     return onboardingDTO;

              } catch (Exception e) {

                     if (employee != null && employee.getEmp_id() > 0) {

                            logger.error("❌ ERROR: Employee onboarding failed AFTER ID consumption. Employee ID {} was consumed but transaction rolled back. Root cause: {}",

                                          employee.getEmp_id(), e.getMessage(), e);

                     } else {

                            logger.error("❌ ERROR: Employee onboarding failed DURING PREPARATION. NO ID consumed. Error will be thrown before employee.save(). Root cause: {}",

                                          e.getMessage(), e);

                     }

                     throw e;

              }

       }
}