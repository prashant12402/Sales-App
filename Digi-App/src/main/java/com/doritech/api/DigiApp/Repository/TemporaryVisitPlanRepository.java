package com.doritech.api.DigiApp.Repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doritech.api.DigiApp.Entity.TemporaryVisitPlan;

@Repository
public interface TemporaryVisitPlanRepository extends JpaRepository<TemporaryVisitPlan, String> {
	List<TemporaryVisitPlan> findByEmpIdAndWeekStartGreaterThanEqualAndWeekEndLessThanEqual(String empId,
			LocalDate weekStart, LocalDate weekEnd);

	List<TemporaryVisitPlan> findByEmpIdAndWeekStartAndWeekEnd(String empId, LocalDate weekStart, LocalDate weekEnd);

}
