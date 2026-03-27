package com.doritech.api.DigiApp.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.doritech.api.DigiApp.Entity.ExpanseMaster;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Repository.ExpanseMasterRepo;

@Service
public class ExpenseMasterService {
	@Autowired
	ExpanseMasterRepo expanseMasterRepo;

	public ResponseEntity addGradeExpanse(String grade, String amount) {
		ResponseEntity response = new ResponseEntity();
		Optional<ExpanseMaster> existingExpanse = expanseMasterRepo.findByGrade(grade);
		if (existingExpanse.isPresent()) {
			response.setMessage("Grade already exists");
			response.setStatusCode(HttpStatus.OK.value());

			return response;
		}

		ExpanseMaster expanseMaster = new ExpanseMaster();
		expanseMaster.setGrade(grade);
		expanseMaster.setHotelprice(amount);
		expanseMasterRepo.save(expanseMaster);
		response.setMessage("Grade Add succes");
		response.setStatusCode(HttpStatus.OK.value());

		return response;
	}

	public ResponseEntity updateGradeExpanse(String grade, String amount) throws Exception {
		ResponseEntity response = new ResponseEntity();

		Optional<ExpanseMaster> existingExpanse = expanseMasterRepo.findByGrade(grade);
		if (!existingExpanse.isPresent()) {
			throw new Exception("Grade not found");
		}

		ExpanseMaster expanseMaster = existingExpanse.get();
		expanseMaster.setHotelprice(amount);
		expanseMasterRepo.save(expanseMaster);
		response.setMessage("Grade Add succes");
		response.setStatusCode(HttpStatus.OK.value());

		return response;
	}

	public ResponseEntity deleteGradeExpanse(String grade) throws Exception {

		ResponseEntity response = new ResponseEntity();
		Optional<ExpanseMaster> existingExpanse = expanseMasterRepo.findByGrade(grade);
		if (!existingExpanse.isPresent()) {
			throw new Exception("Grade not found");
		}

		expanseMasterRepo.deleteByGrade(grade);
		response.setMessage("Grade and amount deleted successfully");
		response.setStatusCode(HttpStatus.OK.value());
		return response;
	}

	 public List<String> getGradeList() {
	        return expanseMasterRepo.findDistinctGrades();
	    }

}
