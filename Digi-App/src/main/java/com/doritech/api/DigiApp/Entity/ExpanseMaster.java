package com.doritech.api.DigiApp.Entity;

import java.util.Date;

import org.hibernate.annotations.CurrentTimestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;
@Data
@Entity
public class ExpanseMaster {
	@Id
	@GeneratedValue
	
	private Long id;
	
	private String grade;
	
	private String hotelprice;
	@CurrentTimestamp
	private Date createAt;
	


}
