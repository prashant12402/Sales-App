package com.doritech.api.DigiApp.DTO;

import java.util.Date;
import java.util.List;

public class TaskDTO {

	private Long id;
	private String taskNumber;
	private String taskName;
	private String assignTo;
	private String userName;
	private Date assignDate;
	private String taskStatus;
	private Date taskCreatedAt;
	private String createdBy;

	private List<TaskDetailsDTO> taskDetails;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTaskNumber() {
		return taskNumber;
	}

	public void setTaskNumber(String taskNumber) {
		this.taskNumber = taskNumber;
	}

	public String getTaskName() {
		return taskName;
	}

	public void setTaskName(String taskName) {
		this.taskName = taskName;
	}

	public String getAssignTo() {
		return assignTo;
	}

	public void setAssignTo(String assignTo) {
		this.assignTo = assignTo;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public Date getAssignDate() {
		return assignDate;
	}

	public void setAssignDate(Date assignDate) {
		this.assignDate = assignDate;
	}

	public String getTaskStatus() {
		return taskStatus;
	}

	public void setTaskStatus(String taskStatus) {
		this.taskStatus = taskStatus;
	}

	public Date getTaskCreatedAt() {
		return taskCreatedAt;
	}

	public void setTaskCreatedAt(Date taskCreatedAt) {
		this.taskCreatedAt = taskCreatedAt;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public List<TaskDetailsDTO> getTaskDetails() {
		return taskDetails;
	}

	public void setTaskDetails(List<TaskDetailsDTO> taskDetails) {
		this.taskDetails = taskDetails;
	}

}
