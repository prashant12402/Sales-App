package com.doritech.api.DigiApp.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doritech.api.DigiApp.Entity.VisitingBranchEntity;

@Repository
public interface VisitingBranchRepository extends JpaRepository<VisitingBranchEntity, Long> {


	List<VisitingBranchEntity> findByTaskId(Long id);

	Optional<VisitingBranchEntity> findByTask_TaskNumberAndBranchCode(String taskNumber, String branchCode);
	List<VisitingBranchEntity> findByTask_TaskNumber(String taskNumber);
	

}
