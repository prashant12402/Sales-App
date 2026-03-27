package com.doritech.api.DigiApp.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.doritech.api.DigiApp.Entity.EmployeeAttendanceEntity;

public interface EmployeeAttendanceRepository extends JpaRepository<EmployeeAttendanceEntity, Long> {

	List<EmployeeAttendanceEntity> findByEmployee_EmpIdAndAttendanceCreationAtBetween(String empId,
			LocalDateTime startOfDay, LocalDateTime endOfDay);

	@Query(value = "SELECT * FROM employee_attendance a WHERE a.emp_id = :empId AND a.attendance_status = :status AND a.attendance_creation_at BETWEEN :start AND :end ORDER BY a.attendance_creation_at DESC LIMIT 1", nativeQuery = true)
	Optional<EmployeeAttendanceEntity> findLatestTodayAttendance(String empId, String status, LocalDateTime start,
			LocalDateTime end);

	@Query(value = "SELECT * FROM employee_attendance a WHERE a.emp_id = :empId AND a.attendance_status = :status ORDER BY a.attendance_creation_at DESC LIMIT 1", nativeQuery = true)
	Optional<EmployeeAttendanceEntity> findLatestAttendanceByStatus(@Param("empId") String empId,
			@Param("status") String status);

	@Query("SELECT e FROM EmployeeAttendanceEntity e " + "WHERE e.employee.empId = :empId "
			+ "AND e.attendanceStatus = :status " + "AND DATE(e.attendanceCreationAt) = CURRENT_DATE "
			+ "ORDER BY e.attendanceCreationAt DESC")
	Optional<EmployeeAttendanceEntity> findLatestAttendanceByStatusForToday(@Param("empId") String empId,
			@Param("status") String status);

	@Query("SELECT a FROM EmployeeAttendanceEntity a "
			+ "WHERE a.employee.empId = :empId AND a.attendanceStatus = :status "
			+ "AND a.attendanceCreationAt >= :dateTime " + "ORDER BY a.attendanceCreationAt DESC")
	Optional<EmployeeAttendanceEntity> findLatestAttendanceAfterDate(@Param("empId") String empId,
			@Param("status") String status, @Param("dateTime") LocalDateTime dateTime);

	@Query("SELECT a FROM EmployeeAttendanceEntity a JOIN FETCH a.employee e WHERE a.attendanceCreationAt BETWEEN :start AND :end")
	List<EmployeeAttendanceEntity> findByAttendanceCreationAtBetween(
	        @Param("start") LocalDateTime start,
	        @Param("end") LocalDateTime end);

}
