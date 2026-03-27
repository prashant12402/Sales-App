package com.doritech.api.DigiApp.Controller;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.doritech.api.DigiApp.DTO.TourPlanDTO;
import com.doritech.api.DigiApp.DTO.TourVisitDTO;
import com.doritech.api.DigiApp.Entity.MailParamEntity;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Service.TourPlanService;

import jakarta.servlet.http.HttpSession;

@CrossOrigin(allowedHeaders = "*")
@RestController
public class TourPlanController {
	@Autowired
	private TourPlanService planService;

	@PostMapping("savePlan")
	public ResponseEntity risedTourPlanRequest(@RequestBody TourPlanDTO dto, HttpSession session) {
		return planService.risedTourPlanRequest(dto, session);
	}

	@GetMapping("getPlanByRef/{refNo}")
	public ResponseEntity getPlanByRef(@PathVariable String refNo) {
		return planService.getById(refNo);
	}

	@GetMapping("getAllPlans")
	public ResponseEntity getAllPlans() {
		return planService.getAll();
	}

	@PutMapping("updatePlan/{refNo}")
	public ResponseEntity updatePlan(@PathVariable String refNo, @RequestBody TourPlanDTO dto, HttpSession session) {
		return planService.update(refNo, dto, session);
	}

	@DeleteMapping("deletePlan/{refNo}")
	public ResponseEntity deletePlan(@PathVariable String refNo) {
		return planService.delete(refNo);
	}

	@GetMapping("pending")
	public ResponseEntity getPendingTourPlans() {
		return planService.getPendingTourPlans();
	}

	@GetMapping("getTourPlansForAdminByStatus")
	public ResponseEntity getTourPlansForAdminByStatus(
	        @RequestParam(required = false) String status,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        HttpSession session) {
	    return planService.getTourPlansForAdminByStatus(status, page, size, session);
	}


	@PutMapping("updateTourPlanStatus")
	public ResponseEntity updateTourPlanStatus(@RequestBody TourPlanDTO dto) {
		return planService.updateTourPlanStatus(dto);
	}

	@PutMapping("updateTourVisitStatus")
	public ResponseEntity updateTourVisitStatus(@RequestBody TourVisitDTO dto) {
		return planService.updateTourVisitStatus(dto);
	}

	@GetMapping("/getTourPlanByEmpId")
	public ResponseEntity getTourPlanByEmpId(@RequestParam String empId) {
		return planService.getTourPlanByEmpId(empId);
	}

	@PostMapping("saveAnotherPlanByEmpd")
	public ResponseEntity saveAnotherPlanByEmpd(@RequestParam String emdId, @RequestBody TourPlanDTO dto) {
		return planService.saveAnotherPlanByEmpd(emdId, dto);
	}

	@PostMapping("TemporarySavePlan")
	public ResponseEntity risedTemporaryTourPlanRequest(@RequestBody TourPlanDTO dto, HttpSession session) {
		return planService.risedTemporaryTourPlanRequest(dto, session);
	}

	@GetMapping("fetchTemporaryTourPlanByWeek")
	public ResponseEntity fetchTemporaryTourPlanByWeek(@RequestParam("weekStart") String weekStartStr,
			@RequestParam("weekEnd") String weekEndStr, HttpSession session) {
		return planService.getTemporaryTourPlanByWeek(weekStartStr, weekEndStr, session);
	}

	@GetMapping("getTourPlansForEmployee")
	public ResponseEntity getTourPlansForEmployee(@RequestParam(required = false) String status, HttpSession session) {
		return planService.getTourPlansForEmployee(status, session);
	}

	@GetMapping("getDailyVisitByVisitDateForEmployee")
	public ResponseEntity getDailyVisitByVisitDateForEmployee(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate visitDate, HttpSession session) {
		return planService.getTourVisitByVisitDateForEmployee(visitDate, session);
	}

	@PostMapping("saveMailParam")
	public ResponseEntity saveMailParam(@RequestBody MailParamEntity mailParamEntity) {
		return planService.saveMailParam(mailParamEntity);
	}

	@GetMapping("getComprehensiveVisitReport")
	public ResponseEntity getComprehensiveVisitReport(@RequestParam(required = false) String emdId,
			@RequestParam(required = false) String visitStatus,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate visitDate) {
		try {
			Map<String, Object> responseData = planService.getFilteredDailyVisitReport(emdId, visitStatus, fromDate,
					toDate, visitDate);

			if (responseData.isEmpty()) {
				return new ResponseEntity("No data found matching the criteria", 404, null);
			}

			return new ResponseEntity("Data retrieved successfully", 200, responseData);
		} catch (Exception e) {
			return new ResponseEntity("Error fetching data: " + e.getMessage(), 500, null);
		}
	}

	@GetMapping("/getAllExpenseCountByDateRange")
	public ResponseEntity getAllExpenseCountByDateRange(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate, HttpSession session) {
		return planService.getAllExpenseCountByDateRange(fromDate, toDate, session);
	}

	@GetMapping("latestLocationFromVisit/{empId}/{refNo}")
	public ResponseEntity getLatestLocationFromTourPlan(@PathVariable String empId, @PathVariable String refNo) {
		if (empId == null || empId.trim().isEmpty() || refNo == null || refNo.trim().isEmpty()) {
			return new ResponseEntity("Employee ID and Tour Plan Ref No must not be empty", 400, null);
		}
		return planService.getLocationBasedOnTourPlanRef(empId.trim(), refNo.trim());
	}

	@GetMapping("getLatestOnTourAndInVisitLocations/{empId}")
	public ResponseEntity getLatestOnTourAndInVisitLocations(@PathVariable String empId) {
		return planService.getLatestOnTourAndInVisitLocations(empId);
	}

	@GetMapping("getLatestInVisitAndCloseTourLocations/{empId}")
	public ResponseEntity getLatestInVisitAndCloseTourLocations(@PathVariable String empId) {
		return planService.getLatestInVisitAndCloseTourLocations(empId);
	}

	@GetMapping("finalize-tour")
	public ResponseEntity finalizeTour() {
		return planService.finalizeTourIfEligible();
	}

	@PostMapping("notifyTourNotClosed")
	public ResponseEntity notifyTourNotClosed(@RequestParam String clientName, @RequestParam String whoSaid,
			@RequestParam String reason, @RequestParam String status) {
		return planService.notifyTourNotClosed(clientName, whoSaid, reason, status);
	}
}
