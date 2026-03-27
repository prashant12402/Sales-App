package com.doritech.api.DigiApp.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.DTO.ExpenseTrackerDTO;
import com.doritech.api.DigiApp.DTO.OtherExpenseDTO;
import com.doritech.api.DigiApp.Entity.DailyVisit;
import com.doritech.api.DigiApp.Entity.EmployeeMasterEntity;
import com.doritech.api.DigiApp.Entity.ExpanseMaster;
import com.doritech.api.DigiApp.Entity.ExpenseTrackerEntity;
import com.doritech.api.DigiApp.Entity.MailParamEntity;
import com.doritech.api.DigiApp.Entity.OtherExpenseEntity;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Repository.BranchMasterRepository;
import com.doritech.api.DigiApp.Repository.DailyVisitRepository;
import com.doritech.api.DigiApp.Repository.EmployeeMasterRepository;
import com.doritech.api.DigiApp.Repository.ExpanseMasterRepo;
import com.doritech.api.DigiApp.Repository.ExpenseTrackerRepository;
import com.doritech.api.DigiApp.Repository.MailParamRepository;
import com.doritech.api.DigiApp.Repository.OtherExpenseRepository;
import com.doritech.api.DigiApp.Repository.TransportRepository;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpSession;

@Service
public class ExpenseTrackerService {

	@Autowired
	private ExpenseTrackerRepository expenseTrackerRepository;
	@Autowired
	private TransportRepository transportRepository;
	@Autowired
	private DailyVisitRepository dailyVisitRepository;

	@Autowired
	private OtherExpenseRepository otherExpenseRepository;
	@Autowired
	private EmployeeMasterRepository employeeRepo;
	@Autowired
	private ExpanseMasterRepo expanseRepo;

	@Autowired
	BranchMasterRepository branchMasterRepository;
	@Autowired
	MailService mailService;

	@Autowired
	MailParamRepository mailParamRepository;
	@Value("${file.upload-dir}")
	private String baseUploadDir;

	public ResponseEntity getHotelExpenseByEmployeeGrade(HttpSession session) {
		try {
			String empId = (String) session.getAttribute("empId");

			if (empId == null) {
				return new ResponseEntity("Session expired or not logged in", 401, null);
			}

			EmployeeMasterEntity employee = employeeRepo.findByEmpId(empId);
			if (employee == null) {
				return new ResponseEntity("Employee not found", 404, null);
			}

			if (!"employee".equalsIgnoreCase(employee.getEmpRole())) {
				return new ResponseEntity("Unauthorized role", 403, null);
			}

			String grade = employee.getGrade();
			ExpanseMaster expense = expanseRepo.findByGrade(grade).orElse(null);

			if (expense == null) {
				return new ResponseEntity("No expense found for grade", 404, null);
			}

			return new ResponseEntity("Hotel Price fetched", 200, expense.getHotelprice());

		} catch (Exception e) {
			return new ResponseEntity("Internal Server Error", 500, e.getMessage());
		}
	}

	public ResponseEntity calculateExpense(String travelMode, double totalDistanceKm) {
		try {
			String priceStr = transportRepository.findPriceByTransportName(travelMode);

			if (priceStr == null) {
				return new ResponseEntity("Transport mode not found", 404, null);
			}

			double pricePerKm = Double.parseDouble(priceStr);
			double totalExpense = pricePerKm * totalDistanceKm;

			return new ResponseEntity("Expense calculated successfully", 200, totalExpense);
		} catch (NumberFormatException e) {
			return new ResponseEntity("Invalid price format in database", 500, null);
		} catch (Exception e) {
			return new ResponseEntity("Something went wrong", 500, null);
		}
	}

	@Transactional
	public ResponseEntity saveExpense(ExpenseTrackerDTO dto, MultipartFile travelExpenseBillFile,
			MultipartFile otherExpenseBillFile, HttpSession session) {
		try {
			ExpenseTrackerEntity expenseTracker = new ExpenseTrackerEntity();

			expenseTracker.setTourVisitId(dto.getTourVisitId());
			expenseTracker.setJourneyType(dto.getJourneyType());
			expenseTracker.setBranch(dto.getBranch());
			expenseTracker.setZoneName(dto.getZoneName());
			expenseTracker.setVisitType(dto.getVisitType());
			expenseTracker.setTravelMode(dto.getTravelMode());
			expenseTracker.setTotalDistanceKm(dto.getTotalDistanceKm());
			expenseTracker.setTravelExpense(dto.getTravelExpense());
			expenseTracker.setExpenseStatus("Pending");
			expenseTracker.setOtherExpense(dto.getOtherExpense());
			expenseTracker.setLocation(dto.getLocation());
			expenseTracker.setCreatedBy(String.valueOf(session.getAttribute("empId")));

			if (travelExpenseBillFile != null && !travelExpenseBillFile.isEmpty()) {
				String originalName = travelExpenseBillFile.getOriginalFilename();
				String uniqueName = generateUniqueFileName(originalName);
				String savedPath = saveMultipartFile(travelExpenseBillFile, uniqueName);

				expenseTracker.setTravelExpenseBillFileName(uniqueName);
				expenseTracker.setTravelExpenseBillFilePath(savedPath);
				expenseTracker.setTravelExpenseBillFileType(travelExpenseBillFile.getContentType());
			}

			Double travelExp = dto.getTravelExpense() != null ? dto.getTravelExpense() : 0.0;
			Double otherExp = dto.getOtherExpense() != null ? dto.getOtherExpense() : 0.0;
			Double fixRouteCost = dto.getTotalFixRouteCost() != null ? dto.getTotalFixRouteCost() : 0.0;

			expenseTracker.setTotalFixRouteCost(fixRouteCost);
			expenseTracker.setTotalExpense(travelExp + otherExp + fixRouteCost);

			List<OtherExpenseEntity> otherExpenseEntities = new ArrayList<>();
			if (dto.getOtherExpenses() != null && !dto.getOtherExpenses().isEmpty()) {
				OtherExpenseDTO otherDTO = dto.getOtherExpenses().get(0);

				OtherExpenseEntity otherExpense = new OtherExpenseEntity();
				otherExpense.setDescription(otherDTO.getDescription());

				if (otherExpenseBillFile != null && !otherExpenseBillFile.isEmpty()) {
					String originalOtherName = otherExpenseBillFile.getOriginalFilename();
					String uniqueOtherName = generateUniqueFileName(originalOtherName);
					String savedOtherPath = saveMultipartFile(otherExpenseBillFile, uniqueOtherName);

					otherExpense.setOtherExpenseBillFileName(uniqueOtherName);
					otherExpense.setOtherExpenseBillFilePath(savedOtherPath);
					otherExpense.setOtherExpenseBillFileType(otherExpenseBillFile.getContentType());
				}

				otherExpense.setExpenseTracker(expenseTracker);
				otherExpenseEntities.add(otherExpense);
			}

			expenseTracker.setOtherExpenses(otherExpenseEntities);

			expenseTrackerRepository.save(expenseTracker);
			Optional<DailyVisit> dailyVisitOptional = dailyVisitRepository.findByTourVisitId(dto.getTourVisitId());
			if (dailyVisitOptional.isPresent()) {
				DailyVisit dailyVisit = dailyVisitOptional.get();
				dailyVisit.setStatus("Completed");
				dailyVisitRepository.save(dailyVisit);
			}

			return new ResponseEntity("Expense saved successfully", 200, expenseTracker);

		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity("Failed to save expense: " + e.getMessage(), 500, null);
		}
	}

	private String generateUniqueFileName(String originalName) {
		String extension = "";
		int dotIndex = originalName.lastIndexOf(".");
		if (dotIndex != -1) {
			extension = originalName.substring(dotIndex);
		}
		String baseName = (dotIndex != -1) ? originalName.substring(0, dotIndex) : originalName;
		String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
		return baseName + "_" + timestamp + extension;
	}

	private String saveMultipartFile(MultipartFile file, String fileName) throws Exception {
		Path folderPath = Paths.get(baseUploadDir, "expense");

		if (!Files.exists(folderPath)) {
			Files.createDirectories(folderPath);
		}

		Path fullPath = folderPath.resolve(fileName);
		Files.write(fullPath, file.getBytes());

		return Paths.get("expense", fileName).toString().replace("\\", "/");
	}

	public ResponseEntity getExpensesForLoggedInUser(HttpSession session, String tourVisitId) {
		try {

			String empId = String.valueOf(session.getAttribute("empId"));
			if (empId == null || empId.equals("null")) {
				return new ResponseEntity("User not logged in", 401, null);
			}

			EmployeeMasterEntity emp = employeeRepo.findByEmpId(empId);
			if (emp == null) {
				return new ResponseEntity("Employee not found", 404, null);
			}

			String role = emp.getEmpRole();
			if (!"admin".equalsIgnoreCase(role)) {
				return new ResponseEntity("Access denied: Only admin can see details", 403, null);
			}

			// Only admin: fetch all expenses
			List<ExpenseTrackerEntity> expenses = expenseTrackerRepository.findAll();

			// Optional filtering by tourVisitId
			if (tourVisitId != null && !tourVisitId.isEmpty()) {
				expenses = expenses.stream().filter(e -> tourVisitId.equals(e.getTourVisitId()))
						.collect(Collectors.toList());
			}

			return new ResponseEntity("Success", 200, expenses);

		} catch (Exception e) {
			return new ResponseEntity("Error occurred: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getTravelExpenseFile(Long id) {
		try {
			if (id == null) {
				return new ResponseEntity("ID is required", 400, null);
			}

			Optional<ExpenseTrackerEntity> optional = expenseTrackerRepository.findById(id);
			if (optional.isEmpty()) {
				return new ResponseEntity("Expense not found", 404, null);
			}

			ExpenseTrackerEntity expense = optional.get();
			String relativePath = expense.getTravelExpenseBillFilePath();
			String fileName = expense.getTravelExpenseBillFileName();
			String fileType = expense.getTravelExpenseBillFileType();

			if (relativePath == null || relativePath.trim().isEmpty()) {
				return new ResponseEntity("File path is missing", 404, null);
			}

			Path fullPath = Paths.get(baseUploadDir).resolve(relativePath);
			File file = fullPath.toFile();

			if (!file.exists()) {
				return new ResponseEntity("File not found", 404, null);
			}

			byte[] fileBytes = Files.readAllBytes(file.toPath());
			String base64 = Base64.getEncoder().encodeToString(fileBytes);

			Map<String, Object> fileData = new HashMap<>();
			fileData.put("fileName", fileName);
			fileData.put("fileType", fileType);
			fileData.put("fileContent", base64);

			return new ResponseEntity("Success", 200, fileData);

		} catch (Exception e) {
			return new ResponseEntity("Error reading file: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getOtherExpenseFile(Long id) {
		try {
			if (id == null) {
				return new ResponseEntity("ID is required", 400, null);
			}

			Optional<OtherExpenseEntity> optional = otherExpenseRepository.findById(id);
			if (optional.isEmpty()) {
				return new ResponseEntity("Other expense not found", 404, null);
			}

			OtherExpenseEntity otherExpense = optional.get();
			String relativePath = otherExpense.getOtherExpenseBillFilePath();
			String fileName = otherExpense.getOtherExpenseBillFileName();
			String fileType = otherExpense.getOtherExpenseBillFileType();

			if (relativePath == null || relativePath.trim().isEmpty()) {
				return new ResponseEntity("File path is missing", 404, null);
			}

			Path fullPath = Paths.get(baseUploadDir).resolve(relativePath);
			File file = fullPath.toFile();

			if (!file.exists()) {
				return new ResponseEntity("File not found", 404, null);
			}

			byte[] fileBytes = Files.readAllBytes(file.toPath());
			String base64 = Base64.getEncoder().encodeToString(fileBytes);

			Map<String, Object> fileData = new HashMap<>();
			fileData.put("fileName", fileName);
			fileData.put("fileType", fileType);
			fileData.put("fileContent", base64);

			return new ResponseEntity("Success", 200, fileData);

		} catch (Exception e) {
			return new ResponseEntity("Error reading file: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getExpensesForEmployee(HttpSession session, String tourVisitId) {
		try {
			String empId = String.valueOf(session.getAttribute("empId"));
			if (empId == null || empId.equals("null")) {
				return new ResponseEntity("User not logged in", 401, null);
			}

			EmployeeMasterEntity emp = employeeRepo.findByEmpId(empId);
			if (emp == null) {
				return new ResponseEntity("Employee not found", 404, null);
			}

			List<ExpenseTrackerEntity> expenses = expenseTrackerRepository.findByCreatedBy(empId);

			if (tourVisitId != null && !tourVisitId.isEmpty()) {
				expenses = expenses.stream().filter(e -> tourVisitId.equals(e.getTourVisitId()))
						.collect(Collectors.toList());
			}

			return new ResponseEntity("Success", 200, expenses);

		} catch (Exception e) {
			return new ResponseEntity("Error occurred: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity updateExpenseStatusByTourVisitId(String tourVisitId, String expenseStatus,
			String approvalRemark) {
		Optional<ExpenseTrackerEntity> optionalExpense = expenseTrackerRepository.findFirstByTourVisitId(tourVisitId);
		if (!optionalExpense.isPresent()) {
			return new ResponseEntity("No expense found for tourVisitId: " + tourVisitId, 404, null);
		}
		ExpenseTrackerEntity expense = optionalExpense.get();
		String empId = expense.getCreatedBy();
		EmployeeMasterEntity employee = employeeRepo.findByEmpId(empId);
		if (employee == null) {
			return new ResponseEntity("Employee not found for empId: " + empId, 404, null);
		}
		expense.setExpenseStatus(expenseStatus);
		expense.setApprovalRemark(approvalRemark);
		expenseTrackerRepository.save(expense);

		Optional<DailyVisit> optionalVisit = dailyVisitRepository.findByTourVisitId(tourVisitId);
		String visitDate = "N/A";
		String address = "N/A";
		if (optionalVisit.isPresent()) {
			DailyVisit visit = optionalVisit.get();
			if (visit.getVisitTime() != null) {
				visitDate = visit.getVisitTime().toLocalDate().toString();
			}
			if (visit.getOrganizationAddress() != null) {
				address = visit.getOrganizationAddress();
			}
		}

		Double totalExpense = expense.getTotalExpense();

		try {
			String htmlBody = generateEmployeeExpenseTemplateWithVisitDate(employee, expense, tourVisitId,
					expenseStatus, approvalRemark, visitDate, address, totalExpense);
			mailService.sendHtmlEmail(employee.getEmail(), "Expense Status Update for Tour Visit ID: " + tourVisitId,
					htmlBody);
		} catch (MessagingException e) {
			e.printStackTrace();
			return new ResponseEntity("Expense updated but failed to send email to employee.", 500, null);
		}

		List<MailParamEntity> recipients = mailParamRepository.findAll();
		for (MailParamEntity recipient : recipients) {
			try {
				String infoHtml = generateInformationalEmailTemplate(recipient.getName(), tourVisitId, visitDate,
						expense.getBranch(), expense.getZoneName(), expenseStatus, approvalRemark, address,
						employee.getEmpName(), totalExpense);
				mailService.sendHtmlEmail(recipient.getEmail(),
						"Expense Status Notification: Tour Visit ID " + tourVisitId, infoHtml);
			} catch (MessagingException e) {
				e.printStackTrace();
			}
		}

		return new ResponseEntity("Expense status updated and all emails sent.", 200, null);
	}

	private String generateEmployeeExpenseTemplateWithVisitDate(EmployeeMasterEntity employee,
			ExpenseTrackerEntity expense, String tourVisitId, String expenseStatus, String approvalRemark,
			String visitDate, String address, Double totalExpense) {
		return "<div style=\"font-family: Arial, sans-serif; max-width: 600px; margin: auto; padding: 20px; border: 1px solid #ddd;\">"
				+ "<h2 style=\"color: #2E86C1;\">Expense Status Update</h2>" + "<p>Dear <strong>"
				+ employee.getEmpName() + "</strong>,</p>"
				+ "<p>The status of your expense report for the following Tour Visit has been updated:</p>"
				+ "<table style=\"width: 100%; border-collapse: collapse;\">"
				+ "<tr><td style=\"padding: 10px; border: 1px solid #ddd;\"><strong>Tour Visit ID</strong></td><td style=\"padding: 10px; border: 1px solid #ddd;\">"
				+ tourVisitId + "</td></tr>"
				+ "<tr><td style=\"padding: 10px; border: 1px solid #ddd;\"><strong>Visit Date</strong></td><td style=\"padding: 10px; border: 1px solid #ddd;\">"
				+ visitDate + "</td></tr>"
				+ "<tr><td style=\"padding: 10px; border: 1px solid #ddd;\"><strong>Address</strong></td><td style=\"padding: 10px; border: 1px solid #ddd;\">"
				+ address + "</td></tr>"
				+ "<tr><td style=\"padding: 10px; border: 1px solid #ddd;\"><strong>Branch</strong></td><td style=\"padding: 10px; border: 1px solid #ddd;\">"
				+ expense.getBranch() + "</td></tr>"
				+ "<tr><td style=\"padding: 10px; border: 1px solid #ddd;\"><strong>Zone Name</strong></td><td style=\"padding: 10px; border: 1px solid #ddd;\">"
				+ expense.getZoneName() + "</td></tr>"
				+ "<tr><td style=\"padding: 10px; border: 1px solid #ddd;\"><strong>Expense Status</strong></td><td style=\"padding: 10px; border: 1px solid #ddd;\">"
				+ expenseStatus + "</td></tr>"
				+ "<tr><td style=\"padding: 10px; border: 1px solid #ddd;\"><strong>Approval Remark</strong></td><td style=\"padding: 10px; border: 1px solid #ddd;\">"
				+ approvalRemark + "</td></tr>"
				+ "<tr><td style=\"padding: 10px; border: 1px solid #ddd;\"><strong>Total Expense</strong></td><td style=\"padding: 10px; border: 1px solid #ddd;\">"
				+ totalExpense + "</td></tr>" + "</table>"
				+ "<p>Please review the updated status at your earliest convenience.</p>"
				+ "<p>Thank you,<br><strong>Expense Management Team</strong></p>" + "</div>";
	}

	private String generateInformationalEmailTemplate(String name, String tourVisitId, String visitDate, String branch,
			String zoneName, String expenseStatus, String approvalRemark, String address, String employeeName,
			Double totalExpense) {
		return "<div style=\"font-family: Arial, sans-serif; max-width: 600px; margin: auto; padding: 20px; border: 1px solid #ddd;\">"
				+ "<h2 style=\"color: #117A65;\">Expense Status Notification</h2>" + "<p>Dear <strong>" + name
				+ "</strong>,</p>"
				+ "<p>This is to inform you that the expense status for the following Tour Visit has been updated:</p>"
				+ "<table style=\"width: 100%; border-collapse: collapse;\">"
				+ "<tr><td><strong>Tour Visit ID</strong></td><td>" + tourVisitId + "</td></tr>"
				+ "<tr><td><strong>Employee Name</strong></td><td>" + employeeName + "</td></tr>"
				+ "<tr><td><strong>Visit Date</strong></td><td>" + visitDate + "</td></tr>"
				+ "<tr><td><strong>Address</strong></td><td>" + address + "</td></tr>"
				+ "<tr><td><strong>Branch</strong></td><td>" + branch + "</td></tr>"
				+ "<tr><td><strong>Zone Name</strong></td><td>" + zoneName + "</td></tr>"
				+ "<tr><td><strong>Expense Status</strong></td><td>" + expenseStatus + "</td></tr>"
				+ "<tr><td><strong>Approval Remark</strong></td><td>" + approvalRemark + "</td></tr>"
				+ "<tr><td><strong>Total Expense</strong></td><td>" + totalExpense + "</td></tr>" + "</table>"
				+ "<p>This is an automated notification from the Expense Management System.</p>" + "</div>";
	}

	public ResponseEntity updateExpenseStatusForPaymentByTourVisitId(List<String> tourVisitIdList,
			HttpSession session) {
		try {
			if (tourVisitIdList == null || tourVisitIdList.isEmpty()) {
				return new ResponseEntity("tourVisitIdList is required", 400, null);
			}

			List<String> updatedEntries = new ArrayList<>();
			List<String> failedEmails = new ArrayList<>();
			DateTimeFormatter visitDateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
			DateTimeFormatter paymentDateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");

			List<MailParamEntity> mailParamList = mailParamRepository.findAll();

			for (String tourVisitId : tourVisitIdList) {
				if (tourVisitId == null || tourVisitId.trim().isEmpty())
					continue;

				List<ExpenseTrackerEntity> expenseList = expenseTrackerRepository.findByTourVisitId(tourVisitId);
				if (expenseList == null || expenseList.isEmpty()) {
					updatedEntries.add("tour visit id : " + tourVisitId + ", expense status : Not Found");
					continue;
				}

				for (ExpenseTrackerEntity exp : expenseList) {
					exp.setExpenseStatus("Paid");
					exp.setPaymentDoneAt(LocalDateTime.now());
					exp.setPaymentDoneBy(String.valueOf(session.getAttribute("empId")));
				}
				expenseTrackerRepository.saveAll(expenseList);
				updatedEntries.add("tour visit id : " + tourVisitId + ", expense status : Paid");

				List<DailyVisit> dailyVisits = dailyVisitRepository.findAllByTourVisitId(tourVisitId);
				if (dailyVisits == null || dailyVisits.isEmpty())
					continue;

				String paymentDoneById = expenseList.get(0).getPaymentDoneBy();
				String approvalRemark = expenseList.get(0).getApprovalRemark();
				String paymentDoneDateTime = expenseList.get(0).getPaymentDoneAt() != null
						? expenseList.get(0).getPaymentDoneAt().format(paymentDateTimeFormatter)
						: "N/A";

				String approvedByName = "N/A";
				if (paymentDoneById != null) {
					Optional<EmployeeMasterEntity> approvedByEmp = employeeRepo.findById(paymentDoneById);
					if (approvedByEmp.isPresent()) {
						approvedByName = approvedByEmp.get().getEmpName();
					}
				}

				for (DailyVisit visit : dailyVisits) {
					Optional<EmployeeMasterEntity> employeeOpt = employeeRepo.findById(visit.getCreatedBy());
					if (!employeeOpt.isPresent())
						continue;

					EmployeeMasterEntity emp = employeeOpt.get();
					String visitDate = visit.getVisitTime() != null
							? visit.getVisitTime().toLocalDate().format(visitDateFormatter)
							: "N/A";

					String empEmailBody = "<div style='font-family: Arial, sans-serif;'>" + "<p>Dear <strong>"
							+ emp.getEmpName() + "</strong>,</p>"
							+ "<p>Your expense has been successfully marked as <strong style='color:green;'>Paid</strong>. Below are the details:</p>"
							+ "<table style='border-collapse: collapse; width: 100%; font-size: 14px;'>"
							+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Tour Visit ID</td><td style='border:1px solid #ccc; padding:8px;'>"
							+ tourVisitId + "</td></tr>"
							+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Organization Name</td><td style='border:1px solid #ccc; padding:8px;'>"
							+ visit.getOrgName() + "</td></tr>"
							+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Address</td><td style='border:1px solid #ccc; padding:8px;'>"
							+ visit.getOrganizationAddress() + "</td></tr>"
							+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Zone</td><td style='border:1px solid #ccc; padding:8px;'>"
							+ visit.getZoneName() + "</td></tr>"
							+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Visit Date</td><td style='border:1px solid #ccc; padding:8px;'>"
							+ visitDate + "</td></tr>"
							+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Approval Remark</td><td style='border:1px solid #ccc; padding:8px;'>"
							+ (approvalRemark != null ? approvalRemark : "N/A") + "</td></tr>"
							+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Payment Done By</td><td style='border:1px solid #ccc; padding:8px;'>"
							+ approvedByName + "</td></tr>"
							+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Payment Date & Time</td><td style='border:1px solid #ccc; padding:8px;'>"
							+ paymentDoneDateTime + "</td></tr>"
							+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Status</td><td style='border:1px solid #ccc; padding:8px; color:green;'><strong>Paid</strong></td></tr>"
							+ "</table>" + "<p>If you have any queries, please contact the finance team.</p>"
							+ "<p>Regards,<br><strong>DigiApp Team</strong></p>" + "</div>";

					try {
						mailService.sendHtmlEmail(emp.getEmail(), "Expense Paid - Tour Visit ID: " + tourVisitId,
								empEmailBody);
					} catch (MessagingException e) {
						failedEmails.add("Failed to send to employee: " + emp.getEmail());
					}

					for (MailParamEntity param : mailParamList) {
						String infoMailBody = "<div style='font-family: Arial, sans-serif;'>" + "<p>Dear <strong>"
								+ param.getName() + "</strong>,</p>"
								+ "<p>The following expense has been marked as <strong style='color:green;'>Paid</strong>:</p>"
								+ "<table style='border-collapse: collapse; width: 100%; font-size: 14px;'>"
								+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Employee</td><td style='border:1px solid #ccc; padding:8px;'>"
								+ emp.getEmpName() + "</td></tr>"
								+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Tour Visit ID</td><td style='border:1px solid #ccc; padding:8px;'>"
								+ tourVisitId + "</td></tr>"
								+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Organization</td><td style='border:1px solid #ccc; padding:8px;'>"
								+ visit.getOrgName() + "</td></tr>"
								+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Address</td><td style='border:1px solid #ccc; padding:8px;'>"
								+ visit.getOrganizationAddress() + "</td></tr>"
								+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Zone</td><td style='border:1px solid #ccc; padding:8px;'>"
								+ visit.getZoneName() + "</td></tr>"
								+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Visit Date</td><td style='border:1px solid #ccc; padding:8px;'>"
								+ visitDate + "</td></tr>"
								+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Approval Remark</td><td style='border:1px solid #ccc; padding:8px;'>"
								+ (approvalRemark != null ? approvalRemark : "N/A") + "</td></tr>"
								+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Payment Done By</td><td style='border:1px solid #ccc; padding:8px;'>"
								+ approvedByName + "</td></tr>"
								+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Payment Date & Time</td><td style='border:1px solid #ccc; padding:8px;'>"
								+ paymentDoneDateTime + "</td></tr>"
								+ "<tr><td style='border:1px solid #ccc; padding:8px;'>Status</td><td style='border:1px solid #ccc; padding:8px; color:green;'><strong>Paid</strong></td></tr>"
								+ "</table>" + "<p>This is for your kind information only.</p>"
								+ "<p>Regards,<br><strong>DigiApp System</strong></p>" + "</div>";

						try {
							mailService.sendHtmlEmail(param.getEmail(),
									"Expense Paid Info - Tour Visit ID: " + tourVisitId, infoMailBody);
						} catch (MessagingException e) {
							failedEmails.add("Failed to send to param: " + param.getEmail());
						}
					}
				}
			}

			Map<String, Object> response = new HashMap<>();
			response.put("updatedExpenseEntries", updatedEntries);
			if (!failedEmails.isEmpty()) {
				response.put("failedEmails", failedEmails);
				return new ResponseEntity("Expense updated, but some emails failed", 207, response);
			}

			return new ResponseEntity("Expense status updated and emails sent", 200, response);
		} catch (Exception e) {
			return new ResponseEntity("Internal server error", 500, e.getMessage());
		}
	}

	public ResponseEntity getEmployeeNameByEmpId(String empId) {
		try {
			EmployeeMasterEntity employee = employeeRepo.findByEmpId(empId);

			if (employee != null) {
				return new ResponseEntity("Employee found", 200, employee.getEmpName());
			} else {
				return new ResponseEntity("Employee not found", 404, null);
			}
		} catch (Exception e) {
			return new ResponseEntity("Internal server error: " + e.getMessage(), 500, null);
		}
	}

}
