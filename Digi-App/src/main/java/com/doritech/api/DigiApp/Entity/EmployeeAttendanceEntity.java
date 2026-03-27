package com.doritech.api.DigiApp.Entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "employee_attendance")
public class EmployeeAttendanceEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "attendance_status")
	private String attendanceStatus;

	@Column(name = "attendance_location")
	private String attendanceLocation;

	@Column(name = "attendance_creation_at")
	private LocalDateTime attendanceCreationAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "emp_id", referencedColumnName = "emp_id")
	private EmployeeMasterEntity employee;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getAttendanceStatus() {
		return attendanceStatus;
	}

	public void setAttendanceStatus(String attendanceStatus) {
		this.attendanceStatus = attendanceStatus;
	}

	public String getAttendanceLocation() {
		return attendanceLocation;
	}

	public void setAttendanceLocation(String attendanceLocation) {
		this.attendanceLocation = attendanceLocation;
	}

	public LocalDateTime getAttendanceCreationAt() {
		return attendanceCreationAt;
	}

	public void setAttendanceCreationAt(LocalDateTime attendanceCreationAt) {
		this.attendanceCreationAt = attendanceCreationAt;
	}

	public EmployeeMasterEntity getEmployee() {
		return employee;
	}

	public void setEmployee(EmployeeMasterEntity employee) {
		this.employee = employee;
	}

}
