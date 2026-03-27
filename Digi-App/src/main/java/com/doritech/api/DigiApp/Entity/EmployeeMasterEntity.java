package com.doritech.api.DigiApp.Entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "employee_master")
public class EmployeeMasterEntity {

	@Id
	@Column(name = "emp_id")
	private String empId;

	@Column(name = "emp_role")
	private String empRole;

	@Column(name = "emp_name")
	private String empName;

	@Column(name = "emp_pan")
	private String empPan;

	@Column(name = "address")
	private String address;

	@Column(name = "postal_address")
	private String postalAddress;
	@Column(name = "base_address")
	private String baseAddress;

	@Column(name = "pin")
	private String pin;

	@Column(name = "grade")
	private String grade;

	@Column(name = "country")
	private String country;

	@Column(name = "mobile")
	private String mobile;

	@Column(name = "email")
	private String email;
	
	@Column(name = "tenderImpId")
	private  String tenderImpId;

	@Column(name = "status")
	private String status;

	@Column(name = "branch")
	private String branch;

	@Column(name = "login_flag")
	private String loginFlag;

	@Column(name = "password")
	private String password;
	@Column(name = "reset_password_date")
	private LocalDate resetPasswordDate;

	@OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonIgnore
	private List<EmployeeAttendanceEntity> attendanceRecords = new ArrayList<>();

	public String getEmpId() {
		return empId;
	}

	public void setEmpId(String empId) {
		this.empId = empId;
	}

	public String getEmpRole() {
		return empRole;
	}

	public void setEmpRole(String empRole) {
		this.empRole = empRole;
	}

	public String getEmpName() {
		return empName;
	}

	public void setEmpName(String empName) {
		this.empName = empName;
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

	public String getPostalAddress() {
		return postalAddress;
	}

	public void setPostalAddress(String postalAddress) {
		this.postalAddress = postalAddress;
	}

	public String getPin() {
		return pin;
	}

	public void setPin(String pin) {
		this.pin = pin;
	}

	public String getGrade() {
		return grade;
	}

	public void setGrade(String grade) {
		this.grade = grade;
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

	public String getLoginFlag() {
		return loginFlag;
	}

	public void setLoginFlag(String loginFlag) {
		this.loginFlag = loginFlag;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public List<EmployeeAttendanceEntity> getAttendanceRecords() {
		return attendanceRecords;
	}

	public void setAttendanceRecords(List<EmployeeAttendanceEntity> attendanceRecords) {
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

	public LocalDate getResetPasswordDate() {
		return resetPasswordDate;
	}

	public void setResetPasswordDate(LocalDate resetPasswordDate) {
		this.resetPasswordDate = resetPasswordDate;
	}

}
