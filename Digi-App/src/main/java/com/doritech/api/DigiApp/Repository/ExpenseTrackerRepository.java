package com.doritech.api.DigiApp.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doritech.api.DigiApp.Entity.ExpenseTrackerEntity;

@Repository
public interface ExpenseTrackerRepository extends JpaRepository<ExpenseTrackerEntity, Long> {

	List<ExpenseTrackerEntity> findByBranch(String branchName);

	List<ExpenseTrackerEntity> findByCreatedBy(String loginEmpId);

	List<ExpenseTrackerEntity> findByCreatedByIn(List<String> empIds);

	List<ExpenseTrackerEntity> findByTourVisitId(String tourVisitId);

	Optional<ExpenseTrackerEntity> findFirstByTourVisitId(String tourVisitId);

	List<ExpenseTrackerEntity> findByTourVisitIdIn(List<String> tourVisitIds);

	Long countByExpenseStatus(String string);

	Long countByExpenseStatusAndCreatedBy(String string, String empId);
}
