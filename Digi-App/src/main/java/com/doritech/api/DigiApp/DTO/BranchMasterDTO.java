package com.doritech.api.DigiApp.DTO;

public class BranchMasterDTO {
	private String branchCode;
	private String branchName;
	private String address;
	private String officeBranch;
	
	private String city;
	private String pin;
	private String state;
	
	private String employeeName;

	private String clientType;

	private String status;

	private String zoneName;
	private String controllingOffice;
	public String getBranchCode() {
		return branchCode;
	}
	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}
	public String getBranchName() {
		return branchName;
	}
	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getPin() {
		return pin;
	}
	public void setPin(String pin) {
		this.pin = pin;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	
	public String getEmployeeName() {
		return employeeName;
	}
	public void setEmployeeName(String employeeName) {
		this.employeeName = employeeName;
	}
	public String getClientType() {
		return clientType;
	}
	public void setClientType(String clientType) {
		this.clientType = clientType;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getZoneName() {
		return zoneName;
	}
	public void setZoneName(String zoneName) {
		this.zoneName = zoneName;
	}
	public String getControllingOffice() {
		return controllingOffice;
	}
	public void setControllingOffice(String controllingOffice) {
		this.controllingOffice = controllingOffice;
	}
	public String getOfficeBranch() {
		return officeBranch;
	}
	public void setOfficeBranch(String officeBranch) {
		this.officeBranch = officeBranch;
	}
}