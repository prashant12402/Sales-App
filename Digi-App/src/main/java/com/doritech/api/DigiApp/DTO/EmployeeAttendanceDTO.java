package com.doritech.api.DigiApp.DTO;

import java.time.LocalDateTime;

public class EmployeeAttendanceDTO {
	 private String empId; 

    private String attendanceStatus;
    private String attendanceLocation;
    private LocalDateTime attendanceCreationAt;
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
	public String getEmpId() {
		return empId;
	}
	public void setEmpId(String empId) {
		this.empId = empId;
	}

   
}
