package com.doritech.api.DigiApp.DTO;

import java.util.List;

public class EmployeeMasterDTO {

	private String empId;
	private String empName;
	private String empRole;
	private String empPan;
	private String address;
	private String grade;
	private String pin;
	private  String tenderImpId;
	private String country;
	private String mobile;
	private String email;
	private String status;
	private String branch;
	private String postalAddress;
	private String baseAddress;
	private String password;
	private String loginFlag;

	private List<EmployeeAttendanceDTO> attendanceRecords;

	public String getEmpId() {
		return empId;
	}

	public void setEmpId(String empId) {
		this.empId = empId;
	}

	public String getEmpName() {
		return empName;
	}

	public void setEmpName(String empName) {
		this.empName = empName;
	}

	public String getEmpRole() {
		return empRole;
	}

	public void setEmpRole(String empRole) {
		this.empRole = empRole;
	}

	public String getEmpPan() {
		return empPan;
	}

	public void setEmpPan(String empPan) {
		this.empPan = empPan;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getGrade() {
		return grade;
	}

	public void setGrade(String grade) {
		this.grade = grade;
	}

	public String getPin() {
		return pin;
	}

	public void setPin(String pin) {
		this.pin = pin;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getBranch() {
		return branch;
	}

	public void setBranch(String branch) {
		this.branch = branch;
	}

	public String getPostalAddress() {
		return postalAddress;
	}

	public void setPostalAddress(String postalAddress) {
		this.postalAddress = postalAddress;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getLoginFlag() {
		return loginFlag;
	}

	public void setLoginFlag(String loginFlag) {
		this.loginFlag = loginFlag;
	}

	public List<EmployeeAttendanceDTO> getAttendanceRecords() {
		return attendanceRecords;
	}

	public void setAttendanceRecords(List<EmployeeAttendanceDTO> attendanceRecords) {
		this.attendanceRecords = attendanceRecords;
	}

	public String getBaseAddress() {
		return baseAddress;
	}

	public void setBaseAddress(String baseAddress) {
		this.baseAddress = baseAddress;
	}

	public String getTenderImpId() {
		return tenderImpId;
	}

	public void setTenderImpId(String tenderImpId) {
		this.tenderImpId = tenderImpId;
	}

}
