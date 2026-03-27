package com.doritech.api.DigiApp.Repository;

import com.doritech.api.DigiApp.Entity.TourPlan;
import com.doritech.api.DigiApp.Entity.TourVisit;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TourVisitRepository extends JpaRepository<TourVisit, Long> {

	Optional<TourVisit> findByTourVisitId(String tourVisitId);

	List<TourVisit> findByTourPlanRefNo(String tourPlanRefNo);

	int countByTourPlanRefNo(String newRefNo);

	List<TourVisit> findByTourPlanIn(List<TourPlan> tourPlans);

	Optional<TourVisit> findByTourVisitIdAndTourPlanRefNo(String tourVisitId, String tourPlanRefNo);

	List<TourVisit> findByTourPlan_RefNo(String trim);

	


	
}
