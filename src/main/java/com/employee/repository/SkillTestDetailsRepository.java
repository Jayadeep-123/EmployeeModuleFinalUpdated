package com.employee.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

// Note: SkillTestDetailsDto import is removed as it's not used here
import com.employee.entity.SkillTestDetails;


@Repository
public interface SkillTestDetailsRepository extends JpaRepository<SkillTestDetails, Integer>{

	//
	// --- THIS METHOD WAS REMOVED ---
	// Spring Data's save() method only works with entities (SkillTestDetails),
	// not DTOs (SkillTestDetailsDto).
	//
	// SkillTestDetailsDto save(SkillTestDetailsDto details);
	//

	@Query("SELECT MAX(s.tempPayrollId) FROM SkillTestDetails s WHERE s.tempPayrollId LIKE :keyPrefix")
    String findMaxTempPayrollIdByKey(@Param("keyPrefix") String keyPrefix);
	
    /**
     * Corrected Query: Uses the entity name "SkillTestDetails"
     */
	@Query("SELECT std FROM SkillTestDetails std WHERE std.tempPayrollId = :tempPayrollId")
	Optional<SkillTestDetails> findByTempPayrollId(@Param("tempPayrollId") String tempPayrollId);

	
	@Query("SELECT std FROM SkillTestDetails std WHERE std.aadhaar_no = :aadhaarNo AND std.contact_number = :contactNumber")
	Optional<SkillTestDetails> findByAadhaarNoAndContactNumber(
		@Param("aadhaarNo") String aadhaarNo, 
		@Param("contactNumber") Long contactNumber
	);
	
	/**
	 * Find SkillTestDetails by Aadhaar number only
	 * Used to check if Aadhaar number already exists in SkillTestDetails table
	 */
	@Query("SELECT std FROM SkillTestDetails std WHERE std.aadhaar_no = :aadhaarNo")
	Optional<SkillTestDetails> findByAadhaarNo(@Param("aadhaarNo") String aadhaarNo);
	
	/**
	 * Find SkillTestDetails by Contact number only
	 * Used to check if phone number already exists in SkillTestDetails table
	 */
	@Query("SELECT std FROM SkillTestDetails std WHERE std.contact_number = :contactNumber")
	Optional<SkillTestDetails> findByContactNumber(@Param("contactNumber") Long contactNumber);
    
	
	
}