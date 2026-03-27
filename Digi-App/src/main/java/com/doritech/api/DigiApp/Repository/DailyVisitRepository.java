package com.doritech.api.DigiApp.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.doritech.api.DigiApp.Entity.DailyVisit;

public interface DailyVisitRepository extends JpaRepository<DailyVisit, Long> {

	@Query("SELECT d FROM DailyVisit d WHERE d.emdId IN :empIds")
	Page<DailyVisit> findByEmpIdIn(@Param("empIds") List<String> empIds, Pageable pageable);

	Optional<DailyVisit> findByTourVisitId(String tourVisitId);

	@Query("SELECT d FROM DailyVisit d WHERE d.createdBy = :createdBy AND d.status = 'Approved' AND CAST(d.visitTime AS date) = :visitDate")
	List<DailyVisit> findApprovedByVisitDateAndCreatedBy(@Param("visitDate") LocalDate visitDate,
			@Param("createdBy") String createdBy);

	@Query("SELECT d FROM DailyVisit d WHERE d.createdBy = :createdBy")
	Page<DailyVisit> findByCreatedBy(@Param("createdBy") String createdBy, Pageable pageable);

	List<DailyVisit> findAllByTourVisitId(String tourVisitId);

	List<DailyVisit> findAllByVisitTimeBetween(LocalDateTime startDateTime, LocalDateTime endDateTime);

	List<DailyVisit> findAllByCreatedByAndVisitTimeBetween(String empId, LocalDateTime startDateTime,
			LocalDateTime endDateTime);

	/*
	 * @Query(value = """ SELECT DISTINCT d.* FROM daily_visit d LEFT JOIN
	 * expense_tracker_entity e ON d.tour_visit_id = e.tour_visit_id WHERE
	 * (:expenseStatus IS NULL OR LOWER(e.expense_status) = LOWER(:expenseStatus))
	 * ORDER BY d.visit_time DESC """, nativeQuery = true) Page<DailyVisit>
	 * findAllByExpenseStatusNative(@Param("expenseStatus") String expenseStatus,
	 * Pageable pageable);
	 */

	Page<DailyVisit> findByStatusIgnoreCase(String trim, Pageable pageable);

	@Query("SELECT dv FROM DailyVisit dv JOIN ExpenseTrackerEntity et ON dv.tourVisitId = et.tourVisitId "
			+ "WHERE (:status IS NULL OR et.expenseStatus = :status) "
			+ "AND (:createdBy IS NULL OR dv.createdBy = :createdBy) "
			+ "AND (:startDate IS NULL OR FUNCTION('DATE', dv.visitTime) >= :startDate) "
			+ "AND (:endDate IS NULL OR FUNCTION('DATE', dv.visitTime) <= :endDate)")
	Page<DailyVisit> findAllWithFilters(@Param("status") String status, @Param("createdBy") String createdBy,
			@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, Pageable pageable);

	Long countByStatusAndCreatedBy(String string, String empId);

	Optional<DailyVisit> findByTourVisitIdAndCreatedBy(String latestTourVisitId, String empId);

	Optional<DailyVisit> findOneByTourVisitId(String tourVisitId);

	Optional<DailyVisit> findFirstByStatus(String string);

	@Query(value = """
			SELECT d.*
			FROM daily_visit d
			INNER JOIN expense_tracker_entity e ON d.tour_visit_id = e.tour_visit_id
			WHERE (:expenseStatus IS NULL OR LOWER(e.expense_status) = LOWER(:expenseStatus))
			ORDER BY d.visit_time DESC
			""", countQuery = """
			SELECT COUNT(*)
			FROM daily_visit d
			INNER JOIN expense_tracker_entity e ON d.tour_visit_id = e.tour_visit_id
			WHERE (:expenseStatus IS NULL OR LOWER(e.expense_status) = LOWER(:expenseStatus))
			""", nativeQuery = true)
	Page<DailyVisit> findAllWithOrWithoutExpenseStatus(@Param("expenseStatus") String expenseStatus, Pageable pageable);

	List<DailyVisit> findByStatus(String string);

	List<DailyVisit> findByCreatedByAndVisitTimeBetween(String empId, LocalDateTime startDate, LocalDateTime endDate);

	List<DailyVisit> findByTourVisitIdIn(List<String> tourVisitIds);

	@Query(value = "SELECT DISTINCT DATE(visit_time) FROM daily_visit ORDER BY DATE(visit_time) DESC", nativeQuery = true)
	List<java.sql.Date> findAllDistinctVisitDates();

	@Query("SELECT d FROM DailyVisit d WHERE d.visitTime BETWEEN :start AND :end")
	List<DailyVisit> getVisitsByDate(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
