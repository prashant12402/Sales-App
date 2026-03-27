package com.doritech.api.DigiApp.Entity;

import java.time.LocalDate;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class TemporaryVisitPlan {

	@Id
	private String refNo;

	private LocalDate weekStart;
	private LocalDate weekEnd;
	private String createdBy;

	@CreationTimestamp
	private LocalDate createdAt;

	private String updateBy;

	@UpdateTimestamp
	private LocalDate updateAt;

	private String branchCode;
	private String fundRequest;
	private Boolean travel;
	private Boolean accommodation;
	private Boolean meals;
	private Boolean miscellaneous;
	private Boolean hotelStay;
	private String status;
	private String approvalRemark;
	private String empId;

	@OneToMany(mappedBy = "tourPlan", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<TemporaryTourVisit> visits;

	// --- Getters and Setters ---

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

	public List<TemporaryTourVisit> getVisits() {
		return visits;
	}

	public void setVisits(List<TemporaryTourVisit> visits) {
		this.visits = visits;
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

	public Boolean getTravel() {
		return travel;
	}

	public void setTravel(Boolean travel) {
		this.travel = travel;
	}

	public Boolean getAccommodation() {
		return accommodation;
	}

	public void setAccommodation(Boolean accommodation) {
		this.accommodation = accommodation;
	}

	public Boolean getMeals() {
		return meals;
	}

	public void setMeals(Boolean meals) {
		this.meals = meals;
	}

	public Boolean getMiscellaneous() {
		return miscellaneous;
	}

	public void setMiscellaneous(Boolean miscellaneous) {
		this.miscellaneous = miscellaneous;
	}

	public Boolean getHotelStay() {
		return hotelStay;
	}

	public void setHotelStay(Boolean hotelStay) {
		this.hotelStay = hotelStay;
	}

	public void setEmpId(String empId) {
		this.empId = empId;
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

}
