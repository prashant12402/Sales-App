package com.doritech.api.DigiApp.Controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.DTO.DailyVisitDTO;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Service.DailyVisitService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@CrossOrigin(allowedHeaders = "*")
@RestController
public class DailyVisitController {

	@Autowired
	private DailyVisitService dailyVisitService;

	@PostMapping(value = "saveDailyVisit", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
	public ResponseEntity saveDailyVisit(@RequestPart("dailyVisit") DailyVisitDTO dailyVisitDTO,
			@RequestPart(value = "images", required = false) List<MultipartFile> images,
			@RequestPart(value = "visitFile", required = false) MultipartFile visitFile, HttpSession session) {

		List<byte[]> imageBytesList = new ArrayList<>();
		List<String> imageOriginalNames = new ArrayList<>();
		List<String> imageContentTypes = new ArrayList<>();
		if (images != null) {
			for (MultipartFile img : images) {
				if (!img.isEmpty()) {
					try {
						imageBytesList.add(img.getBytes());
						imageOriginalNames.add(img.getOriginalFilename());
						imageContentTypes.add(img.getContentType());
					} catch (IOException ex) {
						ex.printStackTrace();
					}
				}
			}
		}

		byte[] visitFileBytes = null;
		String visitFileOriginalName = null;
		String visitFileContentType = null;
		if (visitFile != null && !visitFile.isEmpty()) {
			try {
				visitFileBytes = visitFile.getBytes();
				visitFileOriginalName = visitFile.getOriginalFilename();
				visitFileContentType = visitFile.getContentType();
			} catch (IOException ex) {
			}
		}
		String empId = String.valueOf(session.getAttribute("empId"));

		dailyVisitService.saveDailyVisitAsync(dailyVisitDTO, imageBytesList, imageOriginalNames, imageContentTypes,
				visitFileBytes, visitFileOriginalName, visitFileContentType, empId);

		ResponseEntity response = new ResponseEntity();
		response.setMessage("Daily visit submission in progress.");
		response.setStatusCode(200);
		response.setPayload(null);
		return response;
	}

	@GetMapping("getAllDailyVisits")
	public ResponseEntity getAllDailyVisits(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String status,
			HttpSession session) {
		return dailyVisitService.getAllDailyVisits(session, page, size, status);
	}

	@GetMapping("getAllDailyVisitsBasedOnExpense")
	public ResponseEntity getAllDailyVisitsBasedOnExpense(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String status,
			HttpSession session) {
		return dailyVisitService.getAllDailyVisitsBasedOnExpense(session, page, size, status);
	}

	@GetMapping("visit-file/{id}")
	public ResponseEntity getVisitFileById(@PathVariable Long id) {
		return dailyVisitService.getVisitFileById(id);
	}

	@GetMapping("visit-selfie/{visitId}")
	public ResponseEntity getVisitImagesByVisitId(@PathVariable Long visitId) {
		return dailyVisitService.getVisitImagesByVisitId(visitId);
	}

	@GetMapping("getAllDailyVisitsForEmployee")
	public ResponseEntity getAllDailyVisitsForEmployee(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, HttpSession session) {
		return dailyVisitService.getAllDailyVisitsForEmployee(session, page, size);
	}

	@PostMapping("updateDailyVisitStatusByTourVisitId")
	public ResponseEntity updateStatusByTourVisitId(@RequestParam String tourVisitId, @RequestParam String status,
			@RequestParam String rejectedRemark) {
		return dailyVisitService.updateDailyVisitStatusByTourVisitId(tourVisitId, status, rejectedRemark);
	}

	@GetMapping("getAllDailyVisitsBasedOnExpenseWithDateRangeAndEmpID")
	public ResponseEntity getAllDailyVisitsBasedOnExpense(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String createdBy,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
			HttpSession session) {

		String status = "Approved";

		return dailyVisitService.getAllDailyVisitsBasedOnExpense(session, page, size, status, createdBy, startDate,
				endDate);
	}

	@GetMapping("getVisitsByExpenseStatus")
	public ResponseEntity getVisitsByExpenseStatus(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String createdBy,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
			HttpSession session) {

		String status = "Paid";
		return dailyVisitService.getVisitsByExpenseStatus(session, page, size, status, createdBy, startDate, endDate);
	}

	@GetMapping("getAllStatusCountForEmployee")
	public ResponseEntity getStatusCounts(HttpSession session) {
		return dailyVisitService.getStatusCountsForLoggedInEmployee(session);
	}

	@GetMapping("employee-visits/download")
	public void downloadEmployeeVisitsExcel(HttpSession session,
			@RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
			@RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
			HttpServletResponse response) throws IOException {

		String empId = (String) session.getAttribute("empId");
		if (empId == null) {
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			return;
		}

		LocalDateTime startDateTime = startDate.atStartOfDay();
		LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

		response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
		response.setHeader("Content-Disposition", "attachment; filename=VisitHistory.xlsx");

		dailyVisitService.generateExcelForEmployee(empId, startDateTime, endDateTime, response.getOutputStream());
	}

	@GetMapping("visit-by-date")
	public ResponseEntity visitByDate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return dailyVisitService.visitByDate(date);
	}

	@GetMapping("/visit-dates")
	public ResponseEntity getAllVisitDates() {
		return dailyVisitService.getAllVisitDates();
	}

}