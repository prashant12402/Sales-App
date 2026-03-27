package com.doritech.api.DigiApp.DTO;

import java.time.LocalDate;
import java.util.List;

public class TourPlanDTO {

	private String refNo;
	private LocalDate weekStart;
	private LocalDate weekEnd;
	private String createdBy;
	private LocalDate createdAt;
	private String updateBy;
	private LocalDate updateAt;
	private String branchCode;
	private String status;
	private String fundRequest;
	private Boolean hotelStay;
	private String approvalRemark;
	private String empId;
	private List<TourVisitDTO> visits;

	public String getRefNo() {
		return refNo;
	}

	public void setRefNo(String refNo) {
		this.refNo = refNo;
	}

	public LocalDate getWeekStart() {
		return weekStart;
	}

	public void setWeekStart(LocalDate weekStart) {
		this.weekStart = weekStart;
	}

	public LocalDate getWeekEnd() {
		return weekEnd;
	}

	public void setWeekEnd(LocalDate weekEnd) {
		this.weekEnd = weekEnd;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public LocalDate getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDate createdAt) {
		this.createdAt = createdAt;
	}

	public String getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(String updateBy) {
		this.updateBy = updateBy;
	}

	public LocalDate getUpdateAt() {
		return updateAt;
	}

	public void setUpdateAt(LocalDate updateAt) {
		this.updateAt = updateAt;
	}

	public String getBranchCode() {
		return branchCode;
	}

	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getEmpId() {
		return empId;
	}

	public void setEmpId(String empId) {
		this.empId = empId;
	}

	public List<TourVisitDTO> getVisits() {
		return visits;
	}

	public void setVisits(List<TourVisitDTO> visits) {
		this.visits = visits;
	}

	public String getApprovalRemark() {
		return approvalRemark;
	}

	public void setApprovalRemark(String approvalRemark) {
		this.approvalRemark = approvalRemark;
	}

	public String getFundRequest() {
		return fundRequest;
	}

	public void setFundRequest(String fundRequest) {
		this.fundRequest = fundRequest;
	}

	public Boolean getHotelStay() {
		return hotelStay;
	}

	public void setHotelStay(Boolean hotelStay) {
		this.hotelStay = hotelStay;
	}

}
