package com.doritech.api.DigiApp.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.DTO.ExpenseTrackerDTO;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Repository.TransportRepository;
import com.doritech.api.DigiApp.Service.ExpenseTrackerService;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;

@CrossOrigin(allowedHeaders = "*")
@RestController
public class ExpenseController {
	@Autowired
	TransportRepository transportRepository;
	@Autowired
	private ExpenseTrackerService expenseService;

	@PostMapping(value = "save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity saveExpense(@RequestPart("expenseData") String expenseDataJson,
			@RequestPart(value = "travelExpenseBillFile", required = false) MultipartFile travelExpenseBillFile,
			@RequestPart(value = "otherExpenseBillFile", required = false) MultipartFile otherExpenseBillFile,
			HttpSession session) throws Exception {

		ObjectMapper mapper = new ObjectMapper();
		ExpenseTrackerDTO expenseTrackerDTO = mapper.readValue(expenseDataJson, ExpenseTrackerDTO.class);

		return expenseService.saveExpense(expenseTrackerDTO, travelExpenseBillFile, otherExpenseBillFile, session);
	}

	@GetMapping("getHotelExpenseByEmployeeGrade")
	public ResponseEntity getHotelExpenseByEmployeeGrade(HttpSession session) {
		return expenseService.getHotelExpenseByEmployeeGrade(session);
	}

	@GetMapping("getExpenseByTravellingModeAndDistance")
	public ResponseEntity getExpenseByTravellingModeAndDistance(@RequestParam String travelMode,
			@RequestParam double totalDistanceKm) {
		return expenseService.calculateExpense(travelMode, totalDistanceKm);
	}

	@GetMapping("getExpenseForAdminOrManager")
	public ResponseEntity getExpensesForLoggedInUser(HttpSession session, @RequestParam String tourVisitId) {

		return expenseService.getExpensesForLoggedInUser(session, tourVisitId);
	}

	@GetMapping("getExpensesForEmployee")
	public ResponseEntity getExpensesForEmployee(HttpSession session,
			@RequestParam(required = false) String tourVisitId) {
		return expenseService.getExpensesForEmployee(session, tourVisitId);
	}

	@GetMapping("expensesTravelFile/{id}")
	public ResponseEntity getTravelExpenseFile(@PathVariable Long id) {
		return expenseService.getTravelExpenseFile(id);
	}

	@GetMapping("OtherExpensesFile/{id}")
	public ResponseEntity getOtherExpenseFile(@PathVariable Long id) {
		return expenseService.getOtherExpenseFile(id);
	}

	@PostMapping("updateExpenseStatusByTourVisitId")
	public ResponseEntity updateExpenseStatusByTourVisitId(@RequestParam String tourVisitId,
			@RequestParam String expenseStatus, @RequestParam String approvalRemark) {
		return expenseService.updateExpenseStatusByTourVisitId(tourVisitId, expenseStatus, approvalRemark);
	}

	@PostMapping("updateExpenseStatusForPaymentByTourVisitId")
	public ResponseEntity updateExpenseStatusForPaymentByTourVisitId(@RequestParam List<String> tourVisitIdList,
			HttpSession session) {
		return expenseService.updateExpenseStatusForPaymentByTourVisitId(tourVisitIdList, session);
	}

	@GetMapping("getEmployeeNameByEmpId")
	public ResponseEntity getEmployeeNameByEmpId(@RequestParam String empId) {

		return expenseService.getEmployeeNameByEmpId(empId);
	}

}
