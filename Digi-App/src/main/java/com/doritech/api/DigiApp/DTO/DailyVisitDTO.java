package com.doritech.api.DigiApp.DTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DailyVisitDTO {
	private String tourVisitId;
	private Long id;
	private LocalDateTime visitTime;
	private String distance;
	private String salesperson;
	private String visitType;
	private String orgName;
	private String zoneName;
	private Double onwardRouteCost;
	private Double returnRouteCost;
	private String closingLocation;
	private String closingDistance;
	private LocalDate tourClosingDate;
	private String totalDistance;
	private String journeyType;
	private String returnVisitStatus;
	private String contactPerson;
	private String clientType;
	private String cityType;
	private String purpose;
	private String organizationAddress;
	private String location;
	private String outcome;
	private String RejectRemark;
	private List<String> productsDiscussed;
	private Boolean estimateGiven;
	private Boolean orderBooked;
	private Double orderValue;
	private String tasks;
	private String emdId;
	private String createdBy;
	private LocalDate createdAt;
	private String status;
	private LocalDate followUpDate;
	private String fundRequest;
	private String remarks;
	private Boolean hotelStay;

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

	private List<VisitImageDTO> images;

	private byte[] visitFileData;
	private String visitFileName;
	private String visitFilePath;
	private String visitFileType;

	public String getTourVisitId() {
		return tourVisitId;
	}

	public void setTourVisitId(String tourVisitId) {
		this.tourVisitId = tourVisitId;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDateTime getVisitTime() {
		return visitTime;
	}

	public void setVisitTime(LocalDateTime visitTime) {
		this.visitTime = visitTime;
	}

	public String getSalesperson() {
		return salesperson;
	}

	public void setSalesperson(String salesperson) {
		this.salesperson = salesperson;
	}

	public String getVisitType() {
		return visitType;
	}

	public void setVisitType(String visitType) {
		this.visitType = visitType;
	}

	public String getOrgName() {
		return orgName;
	}

	public void setOrgName(String orgName) {
		this.orgName = orgName;
	}

	public String getContactPerson() {
		return contactPerson;
	}

	public void setContactPerson(String contactPerson) {
		this.contactPerson = contactPerson;
	}

	public String getClientType() {
		return clientType;
	}

	public void setClientType(String clientType) {
		this.clientType = clientType;
	}

	public String getPurpose() {
		return purpose;
	}

	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getOutcome() {
		return outcome;
	}

	public void setOutcome(String outcome) {
		this.outcome = outcome;
	}

	public List<String> getProductsDiscussed() {
		return productsDiscussed;
	}

	public void setProductsDiscussed(List<String> productsDiscussed) {
		this.productsDiscussed = productsDiscussed;
	}

	public Boolean getEstimateGiven() {
		return estimateGiven;
	}

	public void setEstimateGiven(Boolean estimateGiven) {
		this.estimateGiven = estimateGiven;
	}

	public Boolean getOrderBooked() {
		return orderBooked;
	}

	public void setOrderBooked(Boolean orderBooked) {
		this.orderBooked = orderBooked;
	}

	public Double getOrderValue() {
		return orderValue;
	}

	public void setOrderValue(Double orderValue) {
		this.orderValue = orderValue;
	}

	public String getTasks() {
		return tasks;
	}

	public void setTasks(String tasks) {
		this.tasks = tasks;
	}

	public LocalDate getFollowUpDate() {
		return followUpDate;
	}

	public void setFollowUpDate(LocalDate followUpDate) {
		this.followUpDate = followUpDate;
	}

	public List<VisitImageDTO> getImages() {
		return images;
	}

	public void setImages(List<VisitImageDTO> images) {
		this.images = images;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public byte[] getVisitFileData() {
		return visitFileData;
	}

	public void setVisitFileData(byte[] visitFileData) {
		this.visitFileData = visitFileData;
	}

	public String getVisitFileName() {
		return visitFileName;
	}

	public void setVisitFileName(String visitFileName) {
		this.visitFileName = visitFileName;
	}

	public String getVisitFileType() {
		return visitFileType;
	}

	public void setVisitFileType(String visitFileType) {
		this.visitFileType = visitFileType;
	}

	public String getVisitFilePath() {
		return visitFilePath;
	}

	public void setVisitFilePath(String visitFilePath) {
		this.visitFilePath = visitFilePath;
	}

	public String getEmdId() {
		return emdId;
	}

	public void setEmdId(String emdId) {
		this.emdId = emdId;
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

	public String getDistance() {
		return distance;
	}

	public void setDistance(String distance) {
		this.distance = distance;
	}

	public String getOrganizationAddress() {
		return organizationAddress;
	}

	public void setOrganizationAddress(String organizationAddress) {
		this.organizationAddress = organizationAddress;
	}

	public String getCityType() {
		return cityType;
	}

	public void setCityType(String cityType) {
		this.cityType = cityType;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getZoneName() {
		return zoneName;
	}

	public void setZoneName(String zoneName) {
		this.zoneName = zoneName;
	}

	public String getRejectRemark() {
		return RejectRemark;
	}

	public void setRejectRemark(String rejectRemark) {
		RejectRemark = rejectRemark;
	}

	public String getJourneyType() {
		return journeyType;
	}

	public void setJourneyType(String journeyType) {
		this.journeyType = journeyType;
	}

	public String getClosingLocation() {
		return closingLocation;
	}

	public void setClosingLocation(String closingLocation) {
		this.closingLocation = closingLocation;
	}

	public String getClosingDistance() {
		return closingDistance;
	}

	public void setClosingDistance(String closingDistance) {
		this.closingDistance = closingDistance;
	}

	public String getTotalDistance() {
		return totalDistance;
	}

	public void setTotalDistance(String totalDistance) {
		this.totalDistance = totalDistance;
	}

	public Double getOnwardRouteCost() {
		return onwardRouteCost;
	}

	public void setOnwardRouteCost(Double onwardRouteCost) {
		this.onwardRouteCost = onwardRouteCost;
	}

	public Double getReturnRouteCost() {
		return returnRouteCost;
	}

	public void setReturnRouteCost(Double returnRouteCost) {
		this.returnRouteCost = returnRouteCost;
	}

	public String getReturnVisitStatus() {
		return returnVisitStatus;
	}

	public void setReturnVisitStatus(String returnVisitStatus) {
		this.returnVisitStatus = returnVisitStatus;
	}

	public LocalDate getTourClosingDate() {
		return tourClosingDate;
	}
	public void setTourClosingDate(LocalDate tourClosingDate) {
		this.tourClosingDate = tourClosingDate;
	}

}
