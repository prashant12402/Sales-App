package com.doritech.api.DigiApp.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doritech.api.DigiApp.Entity.TaskDetails;

@Repository
public interface TaskDetailsRepository extends JpaRepository<TaskDetails, Long> {

	List<TaskDetails> findByVisitId(Long id);

	List<TaskDetails> findByVisit_TaskNumberAndBranchCode(String taskNumber, String branchCode);

	List<TaskDetails> findByVisit_TaskNumber(String taskNumber);

}
