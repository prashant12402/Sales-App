package com.doritech.api.DigiApp.Entity;

import java.util.Date;
import java.util.List;

import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class VisitingTaskEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String taskNumber;
	private String taskName;
	private String assignTo;
	private String userName;
	private Date assignDate;
	private String taskStatus;
	private Date taskAssignAt;
	private String taskAssignBy;
	@UpdateTimestamp
	private String taskUpdatedAt;

	@OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<VisitingBranchEntity> branches;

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

	public Date getTaskAssignAt() {
		return taskAssignAt;
	}

	public void setTaskAssignAt(Date taskAssignAt) {
		this.taskAssignAt = taskAssignAt;
	}

	public String getTaskAssignBy() {
		return taskAssignBy;
	}

	public void setTaskAssignBy(String taskAssignBy) {
		this.taskAssignBy = taskAssignBy;
	}

	public String getTaskUpdatedAt() {
		return taskUpdatedAt;
	}

	public void setTaskUpdatedAt(String taskUpdatedAt) {
		this.taskUpdatedAt = taskUpdatedAt;
	}

	public List<VisitingBranchEntity> getBranches() {
		return branches;
	}

	public void setBranches(List<VisitingBranchEntity> branches) {
		this.branches = branches;
	}

	
}
