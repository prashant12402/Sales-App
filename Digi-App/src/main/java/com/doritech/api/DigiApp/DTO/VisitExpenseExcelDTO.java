package com.doritech.api.DigiApp.DTO;

import java.time.LocalDateTime;
import java.util.List;

public class VisitExpenseExcelDTO {

    // ================= DailyVisit =================
    private String tourVisitId;
    private LocalDateTime visitTime;
    private String salesperson;
    private String zoneName;
    private String visitType;
    private String orgName;
    private String organizationAddress;
    private String contactPerson;
    private String clientType;
    private String purpose;
    private String outcome;
    private String journeyType;
    private String distance;
    private String totalDistance;
    private Double onwardRouteCost;
    private Double returnRouteCost;
    private String visitStatus;

    // ================= ExpenseTracker =================
    private String branch;
    private String travelMode;
    private Double totalDistanceKm;
    private Double totalFixRouteCost;
    private Double travelExpense;
    private Double otherExpense;
    private Double totalExpense;
    private String expenseStatus;
    private String approvalRemark;
    private String paymentDoneBy;
    private LocalDateTime paymentDoneAt;
    private LocalDateTime expenseCreatedAt;

    // ================= OtherExpense =================
    private List<String> otherExpenseDescriptions;

    // ================= Getters & Setters =================

    public String getTourVisitId() {
        return tourVisitId != null ? tourVisitId : "NA";
    }

    public void setTourVisitId(String tourVisitId) {
        this.tourVisitId = tourVisitId;
    }

    public LocalDateTime getVisitTime() {
        return visitTime;
    }

    public void setVisitTime(LocalDateTime visitTime) {
        this.visitTime = visitTime;
    }

    public String getSalesperson() {
        return salesperson != null ? salesperson : "NA";
    }

    public void setSalesperson(String salesperson) {
        this.salesperson = salesperson;
    }

    public String getZoneName() {
        return zoneName != null ? zoneName : "NA";
    }

    public void setZoneName(String zoneName) {
        this.zoneName = zoneName;
    }

    public String getVisitType() {
        return visitType != null ? visitType : "NA";
    }

    public void setVisitType(String visitType) {
        this.visitType = visitType;
    }

    public String getOrgName() {
        return orgName != null ? orgName : "NA";
    }

    public void setOrgName(String orgName) {
        this.orgName = orgName;
    }

    public String getOrganizationAddress() {
        return organizationAddress != null ? organizationAddress : "NA";
    }

    public void setOrganizationAddress(String organizationAddress) {
        this.organizationAddress = organizationAddress;
    }

    public String getContactPerson() {
        return contactPerson != null ? contactPerson : "NA";
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getClientType() {
        return clientType != null ? clientType : "NA";
    }

    public void setClientType(String clientType) {
        this.clientType = clientType;
    }

    public String getPurpose() {
        return purpose != null ? purpose : "NA";
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public String getOutcome() {
        return outcome != null ? outcome : "NA";
    }

    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    public String getJourneyType() {
        return journeyType != null ? journeyType : "NA";
    }

    public void setJourneyType(String journeyType) {
        this.journeyType = journeyType;
    }

    public String getDistance() {
        return distance != null ? distance : "NA";
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public String getTotalDistance() {
        return totalDistance != null ? totalDistance : "NA";
    }

    public void setTotalDistance(String totalDistance) {
        this.totalDistance = totalDistance;
    }

    public Double getOnwardRouteCost() {
        return onwardRouteCost != null ? onwardRouteCost : 0.0;
    }

    public void setOnwardRouteCost(Double onwardRouteCost) {
        this.onwardRouteCost = onwardRouteCost;
    }

    public Double getReturnRouteCost() {
        return returnRouteCost != null ? returnRouteCost : 0.0;
    }

    public void setReturnRouteCost(Double returnRouteCost) {
        this.returnRouteCost = returnRouteCost;
    }

    public String getVisitStatus() {
        return visitStatus != null ? visitStatus : "NA";
    }

    public void setVisitStatus(String visitStatus) {
        this.visitStatus = visitStatus;
    }

    public String getBranch() {
        return branch != null ? branch : "NA";
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public String getTravelMode() {
        return travelMode != null ? travelMode : "NA";
    }

    public void setTravelMode(String travelMode) {
        this.travelMode = travelMode;
    }

    public Double getTotalDistanceKm() {
        return totalDistanceKm != null ? totalDistanceKm : 0.0;
    }

    public void setTotalDistanceKm(Double totalDistanceKm) {
        this.totalDistanceKm = totalDistanceKm;
    }

    public Double getTotalFixRouteCost() {
        return totalFixRouteCost != null ? totalFixRouteCost : 0.0;
    }

    public void setTotalFixRouteCost(Double totalFixRouteCost) {
        this.totalFixRouteCost = totalFixRouteCost;
    }

    public Double getTravelExpense() {
        return travelExpense != null ? travelExpense : 0.0;
    }

    public void setTravelExpense(Double travelExpense) {
        this.travelExpense = travelExpense;
    }

    public Double getOtherExpense() {
        return otherExpense != null ? otherExpense : 0.0;
    }

    public void setOtherExpense(Double otherExpense) {
        this.otherExpense = otherExpense;
    }

    public Double getTotalExpense() {
        return totalExpense != null ? totalExpense : 0.0;
    }

    public void setTotalExpense(Double totalExpense) {
        this.totalExpense = totalExpense;
    }

    public String getExpenseStatus() {
        return expenseStatus != null ? expenseStatus : "NA";
    }

    public void setExpenseStatus(String expenseStatus) {
        this.expenseStatus = expenseStatus;
    }

    public String getApprovalRemark() {
        return approvalRemark != null ? approvalRemark : "NA";
    }

    public void setApprovalRemark(String approvalRemark) {
        this.approvalRemark = approvalRemark;
    }

    public String getPaymentDoneBy() {
        return paymentDoneBy != null ? paymentDoneBy : "NA";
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

    public LocalDateTime getExpenseCreatedAt() {
        return expenseCreatedAt;
    }

    public void setExpenseCreatedAt(LocalDateTime expenseCreatedAt) {
        this.expenseCreatedAt = expenseCreatedAt;
    }

    public List<String> getOtherExpenseDescriptions() {
        return otherExpenseDescriptions;
    }

    public void setOtherExpenseDescriptions(List<String> otherExpenseDescriptions) {
        this.otherExpenseDescriptions = otherExpenseDescriptions;
    }
}
