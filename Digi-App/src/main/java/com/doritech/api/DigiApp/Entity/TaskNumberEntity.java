package com.doritech.api.DigiApp.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;

@Entity
public class TaskNumberEntity {
	@jakarta.persistence.Id
	@GeneratedValue
	public Long Id;
	public String taskNo;

	public Long getId() {
		return Id;
	}

	public void setId(Long id) {
		Id = id;
	}

	public String getTaskNo() {
		return taskNo;
	}

	public void setTaskNo(String taskNo) {
		this.taskNo = taskNo;
	}

}
