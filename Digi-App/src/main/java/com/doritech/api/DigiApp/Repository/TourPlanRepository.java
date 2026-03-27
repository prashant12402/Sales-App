package com.doritech.api.DigiApp.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.doritech.api.DigiApp.Entity.TourPlan;

public interface TourPlanRepository extends JpaRepository<TourPlan, String> {

	List<TourPlan> findByWeekEndGreaterThanEqual(LocalDate currentDate);

	List<TourPlan> findByBranchCode(String branchCode);

	List<TourPlan> findByEmpId(String empId);

	List<TourPlan> findByEmpIdAndStatusIgnoreCase(String empId, String status);

	List<TourPlan> findByRefNo(String tourRef);

	List<TourPlan> findByCreatedByAndStatusIgnoreCase(String createdBy, String tourStatus);

	List<TourPlan> findByCreatedBy(String createdBy);

	List<TourPlan> findByStatusIgnoreCase(String tourStatus);

	Optional<TourPlan> findByRefNoAndCreatedBy(String trim, String trim2);

	Page<TourPlan> findByStatusIgnoreCase(String status, Pageable pageable);

}
