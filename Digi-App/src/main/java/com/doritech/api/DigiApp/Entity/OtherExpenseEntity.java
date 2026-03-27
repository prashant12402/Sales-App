package com.doritech.api.DigiApp.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "other_expense")
public class OtherExpenseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String description;
	private String otherExpenseBillFileName;
	private String otherExpenseBillFilePath;
	private String otherExpenseBillFileType;

	@Lob
	private String otherExpenseBillFileData;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "expense_tracker_id", nullable = false)
	 @JsonIgnore
	private ExpenseTrackerEntity expenseTracker;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getOtherExpenseBillFileName() {
		return otherExpenseBillFileName;
	}

	public void setOtherExpenseBillFileName(String otherExpenseBillFileName) {
		this.otherExpenseBillFileName = otherExpenseBillFileName;
	}

	public String getOtherExpenseBillFilePath() {
		return otherExpenseBillFilePath;
	}

	public void setOtherExpenseBillFilePath(String otherExpenseBillFilePath) {
		this.otherExpenseBillFilePath = otherExpenseBillFilePath;
	}

	public String getOtherExpenseBillFileType() {
		return otherExpenseBillFileType;
	}

	public void setOtherExpenseBillFileType(String otherExpenseBillFileType) {
		this.otherExpenseBillFileType = otherExpenseBillFileType;
	}

	public String getOtherExpenseBillFileData() {
		return otherExpenseBillFileData;
	}

	public void setOtherExpenseBillFileData(String otherExpenseBillFileData) {
		this.otherExpenseBillFileData = otherExpenseBillFileData;
	}

	public ExpenseTrackerEntity getExpenseTracker() {
		return expenseTracker;
	}

	public void setExpenseTracker(ExpenseTrackerEntity expenseTracker) {
		this.expenseTracker = expenseTracker;
	}
	

}
