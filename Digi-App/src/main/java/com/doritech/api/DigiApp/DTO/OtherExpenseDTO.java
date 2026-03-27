package com.doritech.api.DigiApp.DTO;

public class OtherExpenseDTO {

	private Long id;
	private String description;
	private String otherExpenseBillFileName;
	private String otherExpenseBillFilePath;
	private String otherExpenseBillFileType;
	private String otherExpenseBillFileData;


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
}
