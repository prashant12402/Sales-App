package com.doritech.api.DigiApp.Entity;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;

@Entity
public class ExpenseTrackerEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String referenceNumber;
	private String tourVisitId;
	private String branch;
	private String zoneName;
	private String visitType;
	private String travelMode;
	private Double totalFixRouteCost;
	private Double totalDistanceKm;
	private Double travelExpense;
	private String journeyType;
	private String approvalRemark;
	private String createdBy;
	private LocalDateTime paymentDoneAt;
	private String paymentDoneBy;
	@CreationTimestamp
	private LocalDateTime createdAt;

	@Lob
	private String travelExpenseBillFileData;

	private String travelExpenseBillFileName;
	private String travelExpenseBillFilePath;
	private String travelExpenseBillFileType;

	private String expenseStatus;
	private Double otherExpense;
	private Double totalExpense;
	private String location;

	@OneToMany(mappedBy = "expenseTracker", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<OtherExpenseEntity> otherExpenses;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getReferenceNumber() {
		return referenceNumber;
	}

	public void setReferenceNumber(String referenceNumber) {
		this.referenceNumber = referenceNumber;
	}

	public String getTourVisitId() {
		return tourVisitId;
	}

	public void setTourVisitId(String tourVisitId) {
		this.tourVisitId = tourVisitId;
	}

	public String getBranch() {
		return branch;
	}

	public void setBranch(String branch) {
		this.branch = branch;
	}

	public String getVisitType() {
		return visitType;
	}

	public void setVisitType(String visitType) {
		this.visitType = visitType;
	}

	public String getTravelMode() {
		return travelMode;
	}

	public void setTravelMode(String travelMode) {
		this.travelMode = travelMode;
	}

	public Double getTotalDistanceKm() {
		return totalDistanceKm;
	}

	public void setTotalDistanceKm(Double totalDistanceKm) {
		this.totalDistanceKm = totalDistanceKm;
	}

	public Double getTravelExpense() {
		return travelExpense;
	}

	public void setTravelExpense(Double travelExpense) {
		this.travelExpense = travelExpense;
	}

	public String getJourneyType() {
		return journeyType;
	}

	public void setJourneyType(String journeyType) {
		this.journeyType = journeyType;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public String getTravelExpenseBillFileData() {
		return travelExpenseBillFileData;
	}

	public void setTravelExpenseBillFileData(String travelExpenseBillFileData) {
		this.travelExpenseBillFileData = travelExpenseBillFileData;
	}

	public String getTravelExpenseBillFileName() {
		return travelExpenseBillFileName;
	}

	public void setTravelExpenseBillFileName(String travelExpenseBillFileName) {
		this.travelExpenseBillFileName = travelExpenseBillFileName;
	}

	public String getTravelExpenseBillFilePath() {
		return travelExpenseBillFilePath;
	}

	public void setTravelExpenseBillFilePath(String travelExpenseBillFilePath) {
		this.travelExpenseBillFilePath = travelExpenseBillFilePath;
	}

	public String getTravelExpenseBillFileType() {
		return travelExpenseBillFileType;
	}

	public void setTravelExpenseBillFileType(String travelExpenseBillFileType) {
		this.travelExpenseBillFileType = travelExpenseBillFileType;
	}

	public String getExpenseStatus() {
		return expenseStatus;
	}

	public void setExpenseStatus(String expenseStatus) {
		this.expenseStatus = expenseStatus;
	}

	public Double getOtherExpense() {
		return otherExpense;
	}

	public void setOtherExpense(Double otherExpense) {
		this.otherExpense = otherExpense;
	}

	public Double getTotalExpense() {
		return totalExpense;
	}

	public void setTotalExpense(Double totalExpense) {
		this.totalExpense = totalExpense;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public List<OtherExpenseEntity> getOtherExpenses() {
		return otherExpenses;
	}

	public void setOtherExpenses(List<OtherExpenseEntity> otherExpenses) {
		this.otherExpenses = otherExpenses;
	}

	public String getZoneName() {
		return zoneName;
	}

	public void setZoneName(String zoneName) {
		this.zoneName = zoneName;
	}

	public void setPaymentDoneBy(String paymentDoneBy) {
		this.paymentDoneBy = paymentDoneBy;
	}

	public LocalDateTime getPaymentDoneAt() {
		return paymentDoneAt;
	}

	public void setPaymentDoneAt(LocalDateTime paymentDoneAt) {
		this.paymentDoneAt = paymentDoneAt;
	}

	public String getPaymentDoneBy() {
		return paymentDoneBy;
	}

	public String getApprovalRemark() {
		return approvalRemark;
	}

	public void setApprovalRemark(String approvalRemark) {
		this.approvalRemark = approvalRemark;
	}

	public Double getTotalFixRouteCost() {
		return totalFixRouteCost;
	}

	public void setTotalFixRouteCost(Double totalFixRouteCost) {
		this.totalFixRouteCost = totalFixRouteCost;
	}

}
