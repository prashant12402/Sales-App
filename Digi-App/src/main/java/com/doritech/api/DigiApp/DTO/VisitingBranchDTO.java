package com.doritech.api.DigiApp.DTO;

import java.util.Date;
import java.util.List;

public class VisitingBranchDTO {

	private Long id;
	private String startLocation;
	private String endLocation;
	private String modeOfTransport;
	private Double km;
	private Double totalPrice;
	private String branchName;
	private String branchCode;
	private String branchAddress;
	private String zoneName;
	private String branchStatus;
	private List<String> comments;
	private List<String> questions;

	private Date branchCreatedAt;
	private String branchCreatedBy;
	private Date branchUpdateAt;
	private String branchUpdatedBy;
	private String fileData;
	private String filePath;
	private String fileName;
	private String fileType;
	private Long taskId;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getStartLocation() {
		return startLocation;
	}

	public void setStartLocation(String startLocation) {
		this.startLocation = startLocation;
	}

	public String getEndLocation() {
		return endLocation;
	}

	public void setEndLocation(String endLocation) {
		this.endLocation = endLocation;
	}

	public String getModeOfTransport() {
		return modeOfTransport;
	}

	public void setModeOfTransport(String modeOfTransport) {
		this.modeOfTransport = modeOfTransport;
	}

	public Double getKm() {
		return km;
	}

	public void setKm(Double km) {
		this.km = km;
	}

	public Double getTotalPrice() {
		return totalPrice;
	}

	public void setTotalPrice(Double totalPrice) {
		this.totalPrice = totalPrice;
	}

	public String getBranchName() {
		return branchName;
	}

	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}

	public String getBranchCode() {
		return branchCode;
	}

	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}

	public String getBranchAddress() {
		return branchAddress;
	}

	public void setBranchAddress(String branchAddress) {
		this.branchAddress = branchAddress;
	}

	public String getBranchStatus() {
		return branchStatus;
	}

	public void setBranchStatus(String branchStatus) {
		this.branchStatus = branchStatus;
	}

	public Date getBranchCreatedAt() {
		return branchCreatedAt;
	}

	public void setBranchCreatedAt(Date branchCreatedAt) {
		this.branchCreatedAt = branchCreatedAt;
	}

	public String getBranchCreatedBy() {
		return branchCreatedBy;
	}

	public void setBranchCreatedBy(String branchCreatedBy) {
		this.branchCreatedBy = branchCreatedBy;
	}

	public Date getBranchUpdateAt() {
		return branchUpdateAt;
	}

	public void setBranchUpdateAt(Date branchUpdateAt) {
		this.branchUpdateAt = branchUpdateAt;
	}

	public String getBranchUpdatedBy() {
		return branchUpdatedBy;
	}

	public void setBranchUpdatedBy(String branchUpdatedBy) {
		this.branchUpdatedBy = branchUpdatedBy;
	}

	public String getFileData() {
		return fileData;
	}

	public void setFileData(String fileData) {
		this.fileData = fileData;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFileType() {
		return fileType;
	}

	public void setFileType(String fileType) {
		this.fileType = fileType;
	}

	public Long getTaskId() {
		return taskId;
	}

	public void setTaskId(Long taskId) {
		this.taskId = taskId;
	}

	public List<String> getComments() {
		return comments;
	}

	public void setComments(List<String> comments) {
		this.comments = comments;
	}

	public List<String> getQuestions() {
		return questions;
	}

	public void setQuestions(List<String> questions) {
		this.questions = questions;
	}

	public String getZoneName() {
		return zoneName;
	}

	public void setZoneName(String zoneName) {
		this.zoneName = zoneName;
	}

}
