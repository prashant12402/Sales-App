package com.doritech.api.DigiApp.Repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.doritech.api.DigiApp.Entity.BranchMasterEntity;

@Repository
public interface BranchMasterRepository extends JpaRepository<BranchMasterEntity, String> {

	List<BranchMasterEntity> findByBranchName(String branchName);

	BranchMasterEntity findByBranchCode(String branchCode);

	@Query(value = "SELECT branch_code FROM branch_master WHERE branch_name = :branchName AND zone_name = :zoneName", nativeQuery = true)
	String findBranchCodeByBranchNameAndZoneName(@Param("branchName") String branchName,
			@Param("zoneName") String zoneName);

	boolean existsByBranchNameAndZoneName(String branchName, String zoneName);

	Page<BranchMasterEntity> findByBranchNameContainingIgnoreCase(String branchName, Pageable pageable);

	boolean existsByBranchNameAndZoneNameAndBranchCodeNot(String newBranchName, String newZoneName, String branchCode);

}
