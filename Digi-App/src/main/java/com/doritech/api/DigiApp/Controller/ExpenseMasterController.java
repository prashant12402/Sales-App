
package com.doritech.api.DigiApp.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Service.ExpenseMasterService;

@RestController
public class ExpenseMasterController {
	@Autowired
	ExpenseMasterService expenseMasterService;

	@PostMapping("addgrade")
	public ResponseEntity addGradeExpanse(@RequestParam String grade, @RequestParam String amount) throws Exception {
		return expenseMasterService.addGradeExpanse(grade, amount);
	}

	@PutMapping("/updategrade")
	public ResponseEntity updateGradeExpanse(@RequestParam String grade, @RequestParam String amount) throws Exception {

		return expenseMasterService.updateGradeExpanse(grade, amount);
	}

	@DeleteMapping("/deletegrade")
	public ResponseEntity deleteGradeExpanse(@RequestParam String grade) throws Exception {
		return expenseMasterService.deleteGradeExpanse(grade);
	}

    @GetMapping("getAllGradeList")
    public ResponseEntity getGrades() {
        List<String> gradeList = expenseMasterService.getGradeList();
        return new ResponseEntity("Grade list fetched successfully", HttpStatus.OK.value(), gradeList);
    }
}
