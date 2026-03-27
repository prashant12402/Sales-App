package com.doritech.api.DigiApp.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.doritech.api.DigiApp.DTO.DailyVisitDTO;
import com.doritech.api.DigiApp.DTO.ExpenseTrackerDTO;
import com.doritech.api.DigiApp.DTO.OtherExpenseDTO;
import com.doritech.api.DigiApp.DTO.TourPlanDTO;
import com.doritech.api.DigiApp.DTO.TourVisitDTO;
import com.doritech.api.DigiApp.Entity.DailyVisit;
import com.doritech.api.DigiApp.Entity.EmployeeAttendanceEntity;
import com.doritech.api.DigiApp.Entity.EmployeeMasterEntity;
import com.doritech.api.DigiApp.Entity.ExpenseTrackerEntity;
import com.doritech.api.DigiApp.Entity.MailParamEntity;
import com.doritech.api.DigiApp.Entity.OtherExpenseEntity;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Entity.TemporaryTourVisit;
import com.doritech.api.DigiApp.Entity.TemporaryVisitPlan;
import com.doritech.api.DigiApp.Entity.TourPlan;
import com.doritech.api.DigiApp.Entity.TourVisit;
import com.doritech.api.DigiApp.Repository.BranchMasterRepository;
import com.doritech.api.DigiApp.Repository.DailyVisitRepository;
import com.doritech.api.DigiApp.Repository.EmployeeAttendanceRepository;
import com.doritech.api.DigiApp.Repository.EmployeeMasterRepository;
import com.doritech.api.DigiApp.Repository.ExpenseTrackerRepository;
import com.doritech.api.DigiApp.Repository.MailParamRepository;
import com.doritech.api.DigiApp.Repository.TemporaryTourVisitRepository;
import com.doritech.api.DigiApp.Repository.TemporaryVisitPlanRepository;
import com.doritech.api.DigiApp.Repository.TourPlanRepository;
import com.doritech.api.DigiApp.Repository.TourVisitRepository;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpSession;

@Service
public class TourPlanService {

	@Autowired
	private TourPlanRepository planRepository;

	@Autowired
	private TourVisitRepository visitRepository;
	@Autowired
	private MailService mailService;
	@Autowired
	private MailParamRepository mailParamRepository;

	@Autowired
	private TemporaryTourVisitRepository temporaryTourVisitRepository;
	@Autowired
	private TemporaryVisitPlanRepository temporaryVisitPlanRepository;
	@Autowired
	private DailyVisitRepository dailyVisitRepository;
	@Autowired
	private BranchMasterRepository branchMasterRepository;
	@Autowired
	private EmployeeMasterRepository employeeMasterRepository;
	@Autowired
	private ExpenseTrackerRepository expenseTrackerRepository;
	@Autowired
	private TourVisitRepository tourVisitRepository;
	@Autowired
	private EmployeeAttendanceRepository attendanceRepo;
	@Autowired
	private RouteExpensesService routeExpensesService;

	public ResponseEntity risedTourPlanRequest(TourPlanDTO dto, HttpSession session) {
		try {
			String empId = String.valueOf(session.getAttribute("empId"));
			if (empId == null || empId.equals("null")) {
				return new ResponseEntity("Unauthorized: empId missing in session", 401, null);
			}

			List<TemporaryVisitPlan> existingPlans = temporaryVisitPlanRepository
					.findByEmpIdAndWeekStartAndWeekEnd(empId, dto.getWeekStart(), dto.getWeekEnd());
			if (!existingPlans.isEmpty()) {
				temporaryVisitPlanRepository.deleteAll(existingPlans);
			}

			TourPlan plan = new TourPlan();
			String generatedRefNo = "REF"
					+ LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
			plan.setRefNo(generatedRefNo);
			plan.setWeekStart(dto.getWeekStart());
			plan.setWeekEnd(dto.getWeekEnd());
			plan.setFundRequest(dto.getFundRequest());
			plan.setHotelStay(dto.getHotelStay());
			plan.setStatus("Pending");

			plan.setEmpId(empId);
			plan.setCreatedBy(empId);

			EmployeeMasterEntity employee = employeeMasterRepository.findByEmpId(empId);
			if (employee != null) {
				plan.setBranchCode(employee.getBranch());
			}

			TourPlan savedPlan = planRepository.save(plan);
			AtomicInteger counter = new AtomicInteger(1);
			if (dto.getVisits() != null) {
				List<TourVisit> visits = dto.getVisits().stream().map(v -> {
					TourVisit visit = new TourVisit();
					visit.setVisitDate(v.getVisitDate());
					visit.setCity(v.getCity());
					visit.setClientName(v.getClientName());
					visit.setZoneName(v.getZoneName());
					visit.setClientType(v.getClientType());
					visit.setVisitType(v.getVisitType());
					visit.setPurpose(v.getPurpose());
					visit.setRemarks(v.getRemarks());
					visit.setCreatedBy(empId);
					visit.setVisitStatus("Pending");
					visit.setTourPlan(savedPlan);
					String visitId = String.format("%s-%02d", generatedRefNo, counter.getAndIncrement());
					visit.setTourVisitId(visitId);

					return visit;
				}).collect(Collectors.toList());

				visitRepository.saveAll(visits);
			}

			return new ResponseEntity("Tour Plan saved successfully", 200, dto);
		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity("Error while saving Tour Plan: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getById(String refNo) {
		try {
			Optional<TourPlan> optional = planRepository.findById(refNo);
			if (optional.isPresent()) {
				return new ResponseEntity("Tour Plan fetched successfully", 200, convertToDTO(optional.get()));
			} else {
				return new ResponseEntity("Tour Plan not found", 404, null);
			}
		} catch (Exception e) {
			return new ResponseEntity("Error fetching Tour Plan: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getAll() {
		try {
			List<TourPlanDTO> plans = planRepository.findAll().stream().map(this::convertToDTO)
					.collect(Collectors.toList());

			return new ResponseEntity("All Tour Plans fetched", 200, plans);
		} catch (Exception e) {
			return new ResponseEntity("Error fetching Tour Plans: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity update(String refNo, TourPlanDTO dto, HttpSession session) {
		try {
			Optional<TourPlan> optional = planRepository.findById(refNo);
			if (optional.isPresent()) {
				TourPlan plan = optional.get();
				plan.setWeekStart(dto.getWeekStart());
				plan.setWeekEnd(dto.getWeekEnd());
				dto.setFundRequest(plan.getFundRequest());
				dto.setHotelStay(plan.getHotelStay());
				plan.setStatus("Pending");
				String empId = String.valueOf(session.getAttribute("emdId"));
				plan.setUpdateBy(empId);
				EmployeeMasterEntity employee = employeeMasterRepository.findByEmpId(empId);
				if (employee != null) {
					plan.setBranchCode(employee.getBranch());
				}

				plan.getVisits().clear();

				if (dto.getVisits() != null) {
					List<TourVisit> newVisits = dto.getVisits().stream().map(v -> {
						TourVisit visit = new TourVisit();
						visit.setVisitDate(v.getVisitDate());
						visit.setCity(v.getCity());
						visit.setClientName(v.getClientName());
						visit.setZoneName(v.getZoneName());
						visit.setClientType(v.getClientType());
						visit.setVisitType(v.getVisitType());
						visit.setPurpose(v.getPurpose());
						visit.setRemarks(v.getRemarks());
						visit.setTourPlan(plan);
						return visit;
					}).collect(Collectors.toList());

					plan.getVisits().addAll(newVisits);
				}

				TourPlan updated = planRepository.save(plan);
				return new ResponseEntity("Tour Plan updated", 200, convertToDTO(updated));
			} else {
				return new ResponseEntity("Tour Plan not found", 404, null);
			}
		} catch (Exception e) {
			return new ResponseEntity("Error updating Tour Plan: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity delete(String refNo) {
		try {
			Optional<TourPlan> planOpt = planRepository.findById(refNo);
			if (planOpt.isPresent()) {
				planRepository.delete(planOpt.get());
				return new ResponseEntity("Tour Plan deleted successfully", 200, null);
			} else {
				return new ResponseEntity("Tour Plan not found", 404, null);
			}
		} catch (Exception e) {
			return new ResponseEntity("Error deleting Tour Plan: " + e.getMessage(), 500, null);
		}
	}

	private TourPlanDTO convertToDTO(TourPlan plan) {
		TourPlanDTO dto = new TourPlanDTO();
		dto.setRefNo(plan.getRefNo());
		dto.setWeekStart(plan.getWeekStart());
		dto.setWeekEnd(plan.getWeekEnd());
		dto.setStatus(plan.getStatus());
		dto.setFundRequest(plan.getFundRequest());
		dto.setHotelStay(plan.getHotelStay());

		dto.setCreatedAt(plan.getCreatedAt());
		dto.setUpdateAt(plan.getUpdateAt());
		dto.setCreatedBy(plan.getCreatedBy());
		dto.setUpdateBy(plan.getUpdateBy());

		if (plan.getVisits() != null) {
			List<TourVisitDTO> visitDTOs = plan.getVisits().stream().map(visit -> {
				TourVisitDTO vDto = new TourVisitDTO();
				vDto.setId(visit.getId());
				vDto.setVisitDate(visit.getVisitDate());
				vDto.setCity(visit.getCity());
				vDto.setClientName(visit.getClientName());
				vDto.setZoneName(visit.getZoneName());
				vDto.setAdminRemark(visit.getAdminRemark());
				vDto.setClientType(visit.getClientType());
				vDto.setVisitStatus(visit.getVisitStatus());
				vDto.setVisitType(visit.getVisitType());
				vDto.setPurpose(visit.getPurpose());
				vDto.setTourVisitId(visit.getTourVisitId());
				vDto.setRemarks(visit.getRemarks());
				vDto.setTourPlanRefNo(plan.getRefNo());
				return vDto;
			}).collect(Collectors.toList());

			dto.setVisits(visitDTOs);
		}

		return dto;
	}

	public ResponseEntity getPendingTourPlans() {
		try {
			List<TourPlan> pendingPlans = planRepository.findByWeekEndGreaterThanEqual(LocalDate.now());

			if (pendingPlans.isEmpty()) {
				return new ResponseEntity("No pending tour plans found", 204, null);
			}

			List<TourPlanDTO> dtoList = pendingPlans.stream().map(this::convertToDTO).collect(Collectors.toList());

			return new ResponseEntity("Pending tour plans fetched successfully", 200, dtoList);

		} catch (Exception e) {
			return new ResponseEntity("Error fetching pending tour plans: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getTourPlansForAdminByStatus(String status, int page, int size, HttpSession session) {
		try {
			String empId = String.valueOf(session.getAttribute("empId"));

			if (empId == null || empId.isEmpty() || "null".equalsIgnoreCase(empId)) {
				return new ResponseEntity("Session expired or empId not found", 401, null);
			}

			EmployeeMasterEntity admin = employeeMasterRepository.findByEmpId(empId);
			if (admin == null) {
				return new ResponseEntity("Employee not found", 404, null);
			}

			if (!"admin".equalsIgnoreCase(admin.getEmpRole())) {
				return new ResponseEntity("Access denied: Only admins can view this data", 403, null);
			}

			Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
			Page<TourPlan> tourPlansPage;

			if (status == null || status.isEmpty()) {
				tourPlansPage = planRepository.findAll(pageable);
			} else {
				tourPlansPage = planRepository.findByStatusIgnoreCase(status, pageable);
			}

			List<TourPlanDTO> dtoList = new ArrayList<>();
			for (TourPlan plan : tourPlansPage.getContent()) {
				TourPlanDTO dto = convertToDTO(plan);

				if (plan.getCreatedBy() != null) {
					EmployeeMasterEntity creator = employeeMasterRepository.findByEmpId(plan.getCreatedBy());
					if (creator != null) {
						dto.setCreatedBy(creator.getEmpName());
					}
				}

				dtoList.add(dto);
			}

			Map<String, Object> payload = new HashMap<>();
			payload.put("data", dtoList);
			payload.put("currentPage", tourPlansPage.getNumber());
			payload.put("totalItems", tourPlansPage.getTotalElements());
			payload.put("totalPages", tourPlansPage.getTotalPages());

			return new ResponseEntity("Tour plans fetched successfully", 200, payload);

		} catch (Exception e) {
			return new ResponseEntity("Error fetching tour plans: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity updateTourPlanStatus(TourPlanDTO dto) {
		try {
			Optional<TourPlan> optionalTourPlan = planRepository.findById(dto.getRefNo());

			if (optionalTourPlan.isEmpty()) {
				return new ResponseEntity("TourPlan not found", 404, null);
			}

			TourPlan tourPlan = optionalTourPlan.get();
			tourPlan.setApprovalRemark(dto.getApprovalRemark());

			if ("Approved".equalsIgnoreCase(dto.getStatus())) {
				for (TourVisit visit : tourPlan.getVisits()) {
					if ("Pending".equalsIgnoreCase(visit.getVisitStatus())) {
						visit.setVisitStatus("Approved");
					}
				}

				boolean anyPending = tourPlan.getVisits().stream()
						.anyMatch(v -> "Pending".equalsIgnoreCase(v.getVisitStatus()));

				if (!anyPending) {
					tourPlan.setStatus("Approved");
				}

			} else if ("Rejected".equalsIgnoreCase(dto.getStatus())) {
				for (TourVisit visit : tourPlan.getVisits()) {
					visit.setVisitStatus("Rejected");
				}
				tourPlan.setStatus("Rejected");
			}

			planRepository.save(tourPlan);

			if ("Approved".equalsIgnoreCase(dto.getStatus()) || "Rejected".equalsIgnoreCase(dto.getStatus())) {
				CompletableFuture.runAsync(() -> {
					try {
						Optional<EmployeeMasterEntity> empOpt = employeeMasterRepository
								.findById(tourPlan.getCreatedBy());

						if (empOpt.isPresent()) {
							EmployeeMasterEntity emp = empOpt.get();
							String email = emp.getEmail();
							String empName = emp.getEmpName();
							String subject = "Tour Plan " + dto.getStatus() + ": " + dto.getRefNo();
							String htmlBody = buildHtmlMail(empName, tourPlan);

							mailService.sendHtmlEmail(email, subject, htmlBody);

							List<MailParamEntity> additionalRecipients = mailParamRepository.findAll();
							for (MailParamEntity recipient : additionalRecipients) {
								String name = recipient.getName();
								String recipientEmail = recipient.getEmail();
								String recipientSubject = "Tour Plan " + dto.getStatus() + ": " + dto.getRefNo();
								String recipientHtmlBody = buildHtmlMailForOthers(name, empName, tourPlan,
										dto.getStatus());

								mailService.sendHtmlEmail(recipientEmail, recipientSubject, recipientHtmlBody);
							}
						}
					} catch (Exception e) {
						e.printStackTrace();
						System.err.println("Error sending tour plan status emails.");
					}
				});
			}

			return new ResponseEntity("TourPlan and related visits updated successfully", 200, null);
		} catch (Exception ex) {
			ex.printStackTrace();
			return new ResponseEntity("An error occurred while updating the TourPlan", 500, null);
		}
	}

	private String buildHtmlMail(String empName, TourPlan tourPlan) {
		String statusColor = "Approved".equalsIgnoreCase(tourPlan.getStatus()) ? "#4CAF50" : "#F44336";

		StringBuilder sb = new StringBuilder();
		sb.append("<!DOCTYPE html><html><head><style>")
				.append("body { font-family: 'Segoe UI', sans-serif; background-color: #f9f9f9; padding: 20px; }")
				.append(".container { background: #ffffff; padding: 20px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }")
				.append("h2 { color: #333333; }")
				.append("table { width: 100%; border-collapse: collapse; margin-top: 20px; }")
				.append("th, td { padding: 10px; border: 1px solid #ddd; text-align: left; }")
				.append("th { background-color: #f2f2f2; }").append(".status { font-weight: bold; color: ")
				.append(statusColor).append("; }").append("</style></head><body><div class='container'>")
				.append("<h2>Tour Plan Status Update</h2>").append("<p>Dear <strong>").append(empName)
				.append("</strong>,</p>").append("<p>Your tour plan has been updated as follows:</p><table>")
				.append("<tr><th>Reference No</th><td>").append(tourPlan.getRefNo()).append("</td></tr>")
				.append("<tr><th>Week Start</th><td>").append(tourPlan.getWeekStart()).append("</td></tr>")
				.append("<tr><th>Week End</th><td>").append(tourPlan.getWeekEnd()).append("</td></tr>")
				.append("<tr><th>Status</th><td class='status'>").append(tourPlan.getStatus()).append("</td></tr>")
				.append("<tr><th>Approval Remark</th><td>").append(tourPlan.getApprovalRemark()).append("</td></tr>")
				.append("<tr><th>Fund Request</th><td>").append(tourPlan.getFundRequest()).append("</td></tr>")
				.append("</table><br/><h3>Visit Details</h3><table>")
				.append("<tr><th>Date</th><th>City</th><th>Client</th><th>Type</th><th>Purpose</th><th>Status</th><th>Remarks</th></tr>");

		for (TourVisit visit : tourPlan.getVisits()) {
			sb.append("<tr>").append("<td>").append(visit.getVisitDate()).append("</td>").append("<td>")
					.append(visit.getCity()).append("</td>").append("<td>").append(visit.getClientName())
					.append("</td>").append("<td>").append(visit.getVisitType()).append("</td>").append("<td>")
					.append(visit.getPurpose()).append("</td>").append("<td>").append(visit.getVisitStatus())
					.append("</td>").append("<td>").append(visit.getRemarks()).append("</td>").append("</tr>");
		}

		sb.append("</table><p style='margin-top: 20px;'>Best Regards,<br/>Digital India Team</p></div></body></html>");
		return sb.toString();
	}

	private String buildHtmlMailForOthers(String name, String empName, TourPlan tourPlan, String status) {
		String statusColor = "Approved".equalsIgnoreCase(status) ? "#4CAF50" : "#F44336";

		StringBuilder sb = new StringBuilder();
		sb.append("<!DOCTYPE html><html><head><style>")
				.append("body { font-family: 'Segoe UI', sans-serif; background-color: #f9f9f9; padding: 20px; }")
				.append(".container { background: #ffffff; padding: 20px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }")
				.append("h2 { color: #333333; }")
				.append("table { width: 100%; border-collapse: collapse; margin-top: 20px; }")
				.append("th, td { padding: 10px; border: 1px solid #ddd; text-align: left; }")
				.append("th { background-color: #f2f2f2; }").append(".status { font-weight: bold; color: ")
				.append(statusColor).append("; }").append(".greeting { font-weight: bold; margin-bottom: 15px; }")
				.append("</style></head><body><div class='container'>").append("<p class='greeting'>Dear ").append(name)
				.append(",</p>").append("<p>The tour plan submitted by <strong>").append(empName)
				.append("</strong> has been <span class='status'>").append(status).append("</span>.</p>")
				.append("<h3>Tour Plan Details</h3><table>").append("<tr><th>Reference No</th><td>")
				.append(tourPlan.getRefNo()).append("</td></tr>").append("<tr><th>Week Start</th><td>")
				.append(tourPlan.getWeekStart()).append("</td></tr>").append("<tr><th>Week End</th><td>")
				.append(tourPlan.getWeekEnd()).append("</td></tr>").append("<tr><th>Status</th><td class='status'>")
				.append(tourPlan.getStatus()).append("</td></tr>").append("<tr><th>Approval Remark</th><td>")
				.append(tourPlan.getApprovalRemark()).append("</td></tr>").append("<tr><th>Fund Request</th><td>")
				.append(tourPlan.getFundRequest()).append("</td></tr>")
				.append("</table><br/><h3>Visit Details</h3><table>")
				.append("<tr><th>Date</th><th>City</th><th>Client</th><th>Type</th><th>Purpose</th><th>Status</th><th>Remarks</th></tr>");

		for (TourVisit visit : tourPlan.getVisits()) {
			sb.append("<tr>").append("<td>").append(visit.getVisitDate()).append("</td>").append("<td>")
					.append(visit.getCity()).append("</td>").append("<td>").append(visit.getClientName())
					.append("</td>").append("<td>").append(visit.getVisitType()).append("</td>").append("<td>")
					.append(visit.getPurpose()).append("</td>").append("<td>").append(visit.getVisitStatus())
					.append("</td>").append("<td>").append(visit.getRemarks()).append("</td>").append("</tr>");
		}

		sb.append("</table><p style='margin-top: 20px;'>Best Regards,<br/>Digital India Team</p></div></body></html>");
		return sb.toString();
	}

	public ResponseEntity getTourPlanByEmpId(String empId) {
		try {
			List<TourPlan> tourPlanHistory = planRepository.findByEmpId(empId);

			String message = (tourPlanHistory == null || tourPlanHistory.isEmpty())
					? "No tour plans found for this employee"
					: "Tour plans fetched successfully";

			int statusCode = (tourPlanHistory == null || tourPlanHistory.isEmpty()) ? 204 : 200;

			// Convert to DTO
			List<TourPlanDTO> tourPlanDTOs = (tourPlanHistory == null) ? List.of()
					: tourPlanHistory.stream().map(plan -> {
						TourPlanDTO dto = new TourPlanDTO();
						dto.setRefNo(plan.getRefNo());
						dto.setWeekStart(plan.getWeekStart());
						dto.setWeekEnd(plan.getWeekEnd());
						dto.setFundRequest(plan.getFundRequest());
						dto.setHotelStay(plan.getHotelStay());
						dto.setCreatedBy(plan.getCreatedBy());
						dto.setCreatedAt(plan.getCreatedAt());
						dto.setUpdateBy(plan.getUpdateBy());
						dto.setUpdateAt(plan.getUpdateAt());
						dto.setBranchCode(plan.getBranchCode());
						dto.setStatus(plan.getStatus());

						List<TourVisitDTO> visitDTOs = plan.getVisits() != null
								? plan.getVisits().stream().map(visit -> {
									TourVisitDTO vDto = new TourVisitDTO();
									vDto.setId(visit.getId());
									vDto.setVisitDate(visit.getVisitDate());
									vDto.setCity(visit.getCity());
									vDto.setClientName(visit.getClientName());
									vDto.setZoneName(visit.getZoneName());
									vDto.setClientType(visit.getClientType());
									vDto.setVisitType(visit.getVisitType());
									vDto.setPurpose(visit.getPurpose());

									vDto.setRemarks(visit.getRemarks());
									vDto.setTourPlanRefNo(plan.getRefNo());
									return vDto;
								}).toList()
								: List.of();

						dto.setVisits(visitDTOs);
						return dto;
					}).toList();

			return new ResponseEntity(message, statusCode, tourPlanDTOs);

		} catch (

		Exception e) {
			e.printStackTrace();
			return new ResponseEntity("An error occurred while fetching tour plans: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity saveAnotherPlanByEmpd(String empId, TourPlanDTO dto) {
		try {
			if (empId == null || empId.isEmpty()) {
				return new ResponseEntity("Invalid empId", 400, null);
			}

			if (dto.getVisits() == null || dto.getVisits().isEmpty()) {
				return new ResponseEntity("No visit data provided", 400, null);
			}

			TourVisitDTO visitDTO = dto.getVisits().get(0);

			TourVisit visit = new TourVisit();
			visit.setVisitDate(visitDTO.getVisitDate());
			visit.setCity(visitDTO.getCity());
			visit.setClientName(visitDTO.getClientName());
			visit.setZoneName(visitDTO.getZoneName());
			visit.setClientType(visitDTO.getClientType());
			visit.setVisitType(visitDTO.getVisitType());
			visit.setPurpose(visitDTO.getPurpose());
			visit.setRemarks(visitDTO.getRemarks());

			List<TourPlan> plans = planRepository.findByEmpId(empId);
			if (plans.isEmpty()) {
				return new ResponseEntity("No TourPlan found for empId: " + empId, 404, null);
			}

			TourPlan plan = plans.get(0);
			visit.setTourPlan(plan);

			TourVisit savedVisit = visitRepository.save(visit);

			return new ResponseEntity("TourVisit saved successfully", 200, savedVisit);

		} catch (Exception e) {
			return new ResponseEntity("Error saving TourVisit: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity risedTemporaryTourPlanRequest(TourPlanDTO dto, HttpSession session) {
		try {
			TemporaryVisitPlan plan = new TemporaryVisitPlan();
			String generatedRefNo = "TMP"
					+ LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
			plan.setRefNo(generatedRefNo);
			plan.setWeekStart(dto.getWeekStart());
			plan.setWeekEnd(dto.getWeekEnd());
			plan.setFundRequest(dto.getFundRequest());
			plan.setHotelStay(dto.getHotelStay());
			plan.setStatus("Pending");

			String empId = String.valueOf(session.getAttribute("empId"));
			plan.setEmpId(empId);
			plan.setCreatedBy(empId);

			EmployeeMasterEntity employee = employeeMasterRepository.findByEmpId(empId);
			if (employee != null) {
				plan.setBranchCode(employee.getBranch());
			}

			TemporaryVisitPlan savedPlan = temporaryVisitPlanRepository.save(plan);

			if (dto.getVisits() != null) {
				List<TemporaryTourVisit> visits = dto.getVisits().stream().map(v -> {
					TemporaryTourVisit visit = new TemporaryTourVisit();
					visit.setVisitDate(v.getVisitDate());
					visit.setCity(v.getCity());
					visit.setClientName(v.getClientName());
					visit.setZoneName(v.getZoneName());
					visit.setClientType(v.getClientType());
					visit.setVisitType(v.getVisitType());
					visit.setPurpose(v.getPurpose());
					visit.setRemarks(v.getRemarks());
					visit.setTourPlan(savedPlan);
					return visit;
				}).collect(Collectors.toList());

				temporaryTourVisitRepository.saveAll(visits);
			}

			return new ResponseEntity("Temporary Tour Plan saved successfully", 200, dto);
		} catch (Exception e) {
			return new ResponseEntity("Error while saving Temporary Tour Plan: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getTemporaryTourPlanByWeek(String weekStartStr, String weekEndStr, HttpSession session) {
		try {
			String empId = String.valueOf(session.getAttribute("empId"));
			if (empId == null || empId.equals("null")) {
				return new ResponseEntity("Unauthorized: empId missing in session", 401, null);
			}

			LocalDate weekStart = LocalDate.parse(weekStartStr);
			LocalDate weekEnd = LocalDate.parse(weekEndStr);

			List<TemporaryVisitPlan> plans = temporaryVisitPlanRepository
					.findByEmpIdAndWeekStartGreaterThanEqualAndWeekEndLessThanEqual(empId, weekStart, weekEnd);

			if (plans.isEmpty()) {
				return new ResponseEntity("No temporary tour plans found for given date range.", 404, null);
			}

			return new ResponseEntity("Tour plans fetched successfully", 200, plans);
		} catch (Exception e) {
			return new ResponseEntity("Error fetching tour plans: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getTourPlansForEmployee(String status, HttpSession session) {
		try {

			String empId = (String) session.getAttribute("empId");

			if (empId == null) {
				return new ResponseEntity("Session expired or not logged in", 401, null);
			}
			EmployeeMasterEntity employee = employeeMasterRepository.findByEmpId(empId);
			if (employee == null) {
				return new ResponseEntity("Employee not found", 404, null);
			}

			if (!"employee".equalsIgnoreCase(employee.getEmpRole())) {
				return new ResponseEntity("Access Denied: Only employees can access this data", 403, null);
			}
			List<TourPlan> tourPlans;
			if (status == null || status.isBlank() || "all".equalsIgnoreCase(status.trim())) {
				tourPlans = planRepository.findByEmpId(empId);
			} else {
				String normalizedStatus = status.trim().toLowerCase();
				if (!normalizedStatus.equals("approved") && !normalizedStatus.equals("pending")
						&& !normalizedStatus.equals("rejected") && !normalizedStatus.equals("completed")
						&& !normalizedStatus.equals("partial completed") && !normalizedStatus.equals("on hold")) {
					return new ResponseEntity(
							"Invalid status value. Allowed: Approved, Pending, Rejected, Completed, Partial Completed, or 'all'",
							400, null);
				}

				tourPlans = planRepository.findByEmpIdAndStatusIgnoreCase(empId, status.trim());
			}

			List<TourPlan> filteredPlans = tourPlans.stream().filter(plan -> {
				String normalizedPlanStatus = plan.getStatus().trim().toLowerCase();
				return normalizedPlanStatus.equals("approved") || normalizedPlanStatus.equals("completed")
						|| normalizedPlanStatus.equals("pending") || normalizedPlanStatus.equals("rejected")
						|| normalizedPlanStatus.equals("partial completed") || !normalizedPlanStatus.equals("On Hold");
			}).map(plan -> {
				List<TourVisit> approvedOrCompletedVisits = plan.getVisits().stream().filter(visit -> {
					String normalizedVisitStatus = visit.getVisitStatus().trim().toLowerCase();
					return normalizedVisitStatus.equals("approved") || normalizedVisitStatus.equals("completed")
							|| normalizedVisitStatus.equals("pending") || normalizedVisitStatus.equals("rejected")
							|| normalizedVisitStatus.equals("partial completed")
							|| !normalizedVisitStatus.equals("On Hold");
				}).collect(Collectors.toList());

				plan.setVisits(approvedOrCompletedVisits);

				return plan;
			}).filter(plan -> !plan.getVisits().isEmpty()).collect(Collectors.toList());

			if (filteredPlans.isEmpty()) {
				return new ResponseEntity("No tour plans with approved, completed, or pending visits found", 204,
						filteredPlans);
			}

			return new ResponseEntity("Tour plans fetched successfully", 200, filteredPlans);

		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity("Internal Server Error: " + e.getMessage(), 500, null);
		}
	}

	public com.doritech.api.DigiApp.Entity.ResponseEntity getTourVisitByVisitDateForEmployee(LocalDate visitDate,
			HttpSession session) {
		try {
			String sessionEmpId = (String) session.getAttribute("empId");

			if (sessionEmpId == null) {
				return new com.doritech.api.DigiApp.Entity.ResponseEntity("Session expired or not logged in", 401,
						null);
			}

			Optional<EmployeeMasterEntity> employeeOpt = employeeMasterRepository.findById(sessionEmpId);
			if (employeeOpt.isEmpty()) {
				return new com.doritech.api.DigiApp.Entity.ResponseEntity("Employee not found", 404, null);
			}

			EmployeeMasterEntity employee = employeeOpt.get();

			if (!"employee".equalsIgnoreCase(employee.getEmpRole())) {
				return new com.doritech.api.DigiApp.Entity.ResponseEntity("Unauthorized access. Role must be employee.",
						403, null);
			}
			List<DailyVisit> dailyVisits = dailyVisitRepository.findApprovedByVisitDateAndCreatedBy(visitDate,
					sessionEmpId);

			if (dailyVisits.isEmpty()) {
				return new com.doritech.api.DigiApp.Entity.ResponseEntity("No daily visits found for the given date",
						204, null);
			}

			List<DailyVisitDTO> visitDTOs = dailyVisits.stream().map(dv -> {
				DailyVisitDTO dto = new DailyVisitDTO();
				dto.setId(dv.getId());
				dto.setTourVisitId(dv.getTourVisitId());
				dto.setVisitTime(dv.getVisitTime());
				dto.setDistance(dv.getDistance());
				dto.setSalesperson(dv.getSalesperson());
				dto.setVisitType(dv.getVisitType());
				dto.setJourneyType(dv.getJourneyType());
				dto.setOrgName(dv.getOrgName());
				dto.setZoneName(dv.getZoneName());
				dto.setOnwardRouteCost(dv.getOnwardRouteCost());
				dto.setReturnRouteCost(dv.getReturnRouteCost());
				dto.setTotalDistance(dv.getTotalDistance());
				dto.setContactPerson(dv.getContactPerson());
				dto.setClientType(dv.getClientType());
				dto.setPurpose(dv.getPurpose());
				dto.setLocation(dv.getLocation());
				dto.setOutcome(dv.getOutcome());
				dto.setProductsDiscussed(dv.getProductsDiscussed());
				dto.setEstimateGiven(dv.getEstimateGiven());
				dto.setOrderBooked(dv.getOrderBooked());
				dto.setOrderValue(dv.getOrderValue());
				dto.setTasks(dv.getTasks());
				dto.setFollowUpDate(dv.getFollowUpDate());
				dto.setCreatedBy(dv.getCreatedBy());
				dto.setCreatedAt(dv.getCreatedAt());
				dto.setStatus(dv.getStatus());
				dto.setVisitFileData(dv.getVisitFileData());
				dto.setVisitFileName(dv.getVisitFileName());
				dto.setVisitFilePath(dv.getVisitFilePath());
				dto.setVisitFileType(dv.getVisitFileType());
				dto.setOrganizationAddress(dv.getOrganizationAddress());
				dto.setEmdId(dv.getEmdId());

				return dto;
			}).collect(Collectors.toList());

			return new com.doritech.api.DigiApp.Entity.ResponseEntity("Daily visits fetched successfully", 200,
					visitDTOs);

		} catch (Exception e) {
			e.printStackTrace();
			return new com.doritech.api.DigiApp.Entity.ResponseEntity("Internal server error: " + e.getMessage(), 500,
					null);
		}
	}

	public ResponseEntity saveMailParam(MailParamEntity mailParamEntity) {
		try {
			MailParamEntity savedEntity = mailParamRepository.save(mailParamEntity);
			return new ResponseEntity("Saved successfully", HttpStatus.OK.value(), savedEntity);
		} catch (Exception e) {
			return new ResponseEntity("Error while saving", HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
		}
	}

	public Map<String, Object> getFilteredDailyVisitReport(String emdId, String visitStatus, LocalDate fromDate,
			LocalDate toDate, LocalDate visitDate) {

		Map<String, Object> result = new LinkedHashMap<>();

		List<DailyVisit> allVisits = dailyVisitRepository.findAll();
		List<DailyVisit> filteredDailyVisits = new ArrayList<>();

		for (DailyVisit dv : allVisits) {
			if (emdId != null && !emdId.equalsIgnoreCase(dv.getCreatedBy())) {
				continue;
			}
			if (visitStatus != null && !visitStatus.equalsIgnoreCase(dv.getStatus())) {
				continue;
			}

			LocalDate actualDate = dv.getVisitTime().toLocalDate();
			if (visitDate != null) {
				if (!actualDate.equals(visitDate)) {
					continue;
				}
			} else {
				boolean afterFrom = (fromDate == null || !actualDate.isBefore(fromDate));
				boolean beforeTo = (toDate == null || !actualDate.isAfter(toDate));
				if (!afterFrom || !beforeTo) {
					continue;
				}
			}

			filteredDailyVisits.add(dv);
		}

		if (filteredDailyVisits.isEmpty()) {
			return result;
		}

		List<DailyVisitDTO> dailyVisitDTOs = new ArrayList<>();
		List<String> tourVisitIds = new ArrayList<>();

		for (DailyVisit dv : filteredDailyVisits) {
			dailyVisitDTOs.add(convertToDailyVisitDTO(dv));
			String tourVisitId = dv.getTourVisitId();
			if (tourVisitId != null && !tourVisitIds.contains(tourVisitId)) {
				tourVisitIds.add(tourVisitId);
			}
		}

		List<ExpenseTrackerDTO> expenseDTOs = new ArrayList<>();
		for (String id : tourVisitIds) {
			List<ExpenseTrackerEntity> expenses = expenseTrackerRepository.findByTourVisitId(id);
			for (ExpenseTrackerEntity exp : expenses) {
				expenseDTOs.add(convertToExpenseTrackerDTO(exp));
			}
		}

		result.put("dailyVisits", dailyVisitDTOs);
		result.put("expenses", expenseDTOs);

		return result;
	}

	private DailyVisitDTO convertToDailyVisitDTO(DailyVisit dv) {
		DailyVisitDTO dto = new DailyVisitDTO();
		dto.setId(dv.getId());
		dto.setTourVisitId(dv.getTourVisitId());
		dto.setVisitTime(dv.getVisitTime());
		dto.setSalesperson(dv.getSalesperson());
		dto.setZoneName(dv.getZoneName());
		dto.setOrganizationAddress(dv.getOrganizationAddress());
		dto.setOrgName(dv.getOrgName());
		dto.setContactPerson(dv.getContactPerson());
		dto.setClientType(dv.getClientType());
		dto.setPurpose(dv.getPurpose());
		dto.setLocation(dv.getLocation());
		dto.setOutcome(dv.getOutcome());
		if (dv.getCreatedBy() != null) {
			EmployeeMasterEntity emp = employeeMasterRepository.findByEmpId(dv.getCreatedBy());
			if (emp != null) {
				dto.setCreatedBy((emp.getEmpName()));
			}
		}

		dto.setCreatedAt(dv.getCreatedAt());
		dto.setStatus(dv.getStatus());
		dto.setProductsDiscussed(dv.getProductsDiscussed());
		dto.setEstimateGiven(dv.getEstimateGiven());
		dto.setOrderBooked(dv.getOrderBooked());
		dto.setOrderValue(dv.getOrderValue());
		dto.setTasks(dv.getTasks());
		dto.setFollowUpDate(dv.getFollowUpDate());
		dto.setVisitFileName(dv.getVisitFileName());
		dto.setVisitFilePath(dv.getVisitFilePath());
		dto.setVisitFileType(dv.getVisitFileType());
		return dto;
	}

	private ExpenseTrackerDTO convertToExpenseTrackerDTO(ExpenseTrackerEntity exp) {
		ExpenseTrackerDTO dto = new ExpenseTrackerDTO();
		dto.setId(exp.getId());
		dto.setTourVisitId(exp.getTourVisitId());
		dto.setBranch(exp.getBranch());
		dto.setVisitType(exp.getVisitType());
		dto.setTravelMode(exp.getTravelMode());
		dto.setTotalDistanceKm(exp.getTotalDistanceKm());
		dto.setTravelExpense(exp.getTravelExpense());
		dto.setJourneyType(exp.getJourneyType());
		dto.setExpenseStatus(exp.getExpenseStatus());
		dto.setOtherExpense(exp.getOtherExpense());
		dto.setTotalExpense(exp.getTotalExpense());
		dto.setLocation(exp.getLocation());

		// Map otherExpenses if present
		if (exp.getOtherExpenses() != null) {
			List<OtherExpenseDTO> otherExpenseDTOs = exp.getOtherExpenses().stream().map(this::convertToOtherExpenseDTO)
					.collect(Collectors.toList());
			dto.setOtherExpenses(otherExpenseDTOs);
		}

		return dto;
	}

	private OtherExpenseDTO convertToOtherExpenseDTO(OtherExpenseEntity oe) {
		OtherExpenseDTO dto = new OtherExpenseDTO();
		dto.setId(oe.getId());
		dto.setDescription(oe.getDescription());
		dto.setOtherExpenseBillFileName(oe.getOtherExpenseBillFileName());
		dto.setOtherExpenseBillFilePath(oe.getOtherExpenseBillFilePath());
		dto.setOtherExpenseBillFileType(oe.getOtherExpenseBillFileType());
		dto.setOtherExpenseBillFileData(oe.getOtherExpenseBillFileData());
		return dto;
	}

	public ResponseEntity getAllExpenseCountByDateRange(LocalDate fromDate, LocalDate toDate, HttpSession session) {
		String empId = (String) session.getAttribute("empId");
		EmployeeMasterEntity emp = employeeMasterRepository.findByEmpId(empId);

		String role = emp.getEmpRole();

		List<DailyVisit> dailyVisits = new ArrayList<>();
		LocalDateTime startDateTime = fromDate.atStartOfDay();
		LocalDateTime endDateTime = toDate.atTime(23, 59, 59);

		if ("Admin".equalsIgnoreCase(role)) {
			dailyVisits = dailyVisitRepository.findAllByVisitTimeBetween(startDateTime, endDateTime);
		} else {
			dailyVisits = dailyVisitRepository.findAllByCreatedByAndVisitTimeBetween(empId, startDateTime, endDateTime);
		}

		List<String> tourVisitIds = new ArrayList<>();
		for (DailyVisit visit : dailyVisits) {
			if (visit.getTourVisitId() != null && !tourVisitIds.contains(visit.getTourVisitId())) {
				tourVisitIds.add(visit.getTourVisitId());
			}
		}

		List<ExpenseTrackerEntity> expenses = new ArrayList<>();
		if (!tourVisitIds.isEmpty()) {
			expenses = expenseTrackerRepository.findByTourVisitIdIn(tourVisitIds);
		}

		double totalExpense = 0.0;
		for (ExpenseTrackerEntity expense : expenses) {
			if (expense.getTotalExpense() != null) {
				totalExpense += expense.getTotalExpense();
			}
		}

		return new ResponseEntity("Success", 200, totalExpense);
	}

	public ResponseEntity updateTourVisitStatus(TourVisitDTO dto) {
		try {
			Optional<TourVisit> optionalVisit = tourVisitRepository
					.findByTourVisitIdAndTourPlanRefNo(dto.getTourVisitId(), dto.getTourPlanRefNo());

			if (optionalVisit.isEmpty()) {
				return new ResponseEntity("TourVisit not found", 404, null);
			}

			TourVisit visit = optionalVisit.get();

			visit.setVisitStatus(dto.getVisitStatus());
			visit.setAdminRemark(dto.getAdminRemark());

			tourVisitRepository.save(visit);

			if ("Approved".equalsIgnoreCase(dto.getVisitStatus())
					|| "Rejected".equalsIgnoreCase(dto.getVisitStatus())) {
				CompletableFuture.runAsync(() -> {
					try {
						Optional<EmployeeMasterEntity> empOpt = employeeMasterRepository.findById(visit.getCreatedBy());

						if (empOpt.isPresent()) {
							EmployeeMasterEntity emp = empOpt.get();
							String email = emp.getEmail();
							String empName = emp.getEmpName();
							String subject = "Tour Visit " + dto.getVisitStatus() + ": " + visit.getTourVisitId();
							String htmlBody = buildHtmlMailForVisit(empName, visit, dto.getVisitStatus());

							mailService.sendHtmlEmail(email, subject, htmlBody);
							System.out.println("Email sent to: " + email);
						}

						List<MailParamEntity> additionalRecipients = mailParamRepository.findAll();
						for (MailParamEntity recipient : additionalRecipients) {
							String name = recipient.getName();
							String email = recipient.getEmail();
							String subject = "Tour Visit " + dto.getVisitStatus() + ": " + visit.getTourVisitId();
							String htmlBody = buildHtmlMailForOthersVisit(name, visit, dto.getVisitStatus());

							mailService.sendHtmlEmail(email, subject, htmlBody);
							System.out.println("Additional email sent to: " + email);
						}
					} catch (Exception e) {
						e.printStackTrace();
						System.err.println("Error sending tour visit status emails.");
					}
				});
			}

			return new ResponseEntity("TourVisit updated successfully", 200, null);
		} catch (Exception ex) {
			ex.printStackTrace();
			return new ResponseEntity("An error occurred while updating the TourVisit", 500, null);
		}
	}

	private String buildHtmlMailForVisit(String empName, TourVisit visit, String status) {
		String statusColor = "Approved".equalsIgnoreCase(status) ? "#4CAF50" : "#F44336";

		StringBuilder sb = new StringBuilder();
		sb.append("<!DOCTYPE html><html><head><style>")
				.append("body { font-family: 'Segoe UI', sans-serif; background-color: #f9f9f9; padding: 20px; }")
				.append(".container { background: #ffffff; padding: 20px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }")
				.append("h2 { color: #333333; }")
				.append("table { width: 100%; border-collapse: collapse; margin-top: 20px; }")
				.append("th, td { padding: 10px; border: 1px solid #ddd; text-align: left; }")
				.append("th { background-color: #f2f2f2; }").append(".status { font-weight: bold; color: ")
				.append(statusColor).append("; }").append("</style></head><body>").append("<div class='container'>")
				.append("<h2>Tour Visit Status Update</h2>").append("<p>Dear <strong>").append(empName)
				.append("</strong>,</p>").append("<p>Your tour visit has been updated as follows:</p>")
				.append("<table>").append("<tr><th>Visit ID</th><td>").append(visit.getTourVisitId())
				.append("</td></tr>").append("<tr><th>Date</th><td>").append(visit.getVisitDate()).append("</td></tr>")
				.append("<tr><th>City</th><td>").append(visit.getCity()).append("</td></tr>")
				.append("<tr><th>Client</th><td>").append(visit.getClientName()).append("</td></tr>")
				.append("<tr><th>Status</th><td class='status'>").append(status).append("</td></tr>")
				.append("<tr><th>Admin Remark</th><td>")
				.append(visit.getAdminRemark() == null ? "-" : visit.getAdminRemark()).append("</td></tr>")
				.append("</table>").append("<p style='margin-top: 20px;'>Best Regards,<br/>Digital India Team</p>")
				.append("</div></body></html>");

		return sb.toString();
	}

	private String buildHtmlMailForOthersVisit(String name, TourVisit visit, String status) {
		String statusColor = "Approved".equalsIgnoreCase(status) ? "#28a745" : "#dc3545";

		StringBuilder sb = new StringBuilder();
		sb.append("<!DOCTYPE html><html><head><style>")
				.append("body { font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 30px; }")
				.append(".email-container { background-color: #ffffff; padding: 25px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1); max-width: 600px; margin: auto; }")
				.append("h1 { color: #333333; font-size: 24px; }").append("p { font-size: 16px; color: #555555; }")
				.append("table { width: 100%; border-collapse: collapse; margin-top: 20px; }")
				.append("th, td { padding: 12px 15px; border: 1px solid #ddd; text-align: left; }")
				.append("th { background-color: #f9f9f9; }").append(".status { font-weight: bold; color: ")
				.append(statusColor).append("; }").append("</style></head><body>")
				.append("<div class='email-container'>").append("<p>Dear ").append(name).append(",</p>")
				.append("<p>We would like to inform you that the following <strong>Tour Visit</strong> has been <span class='status'>")
				.append(status).append("</span>.</p>").append("<h2>Visit Details</h2>").append("<table>")
				.append("<tr><th>Visit ID</th><td>").append(visit.getTourVisitId()).append("</td></tr>")
				.append("<tr><th>Date</th><td>").append(visit.getVisitDate()).append("</td></tr>")
				.append("<tr><th>City</th><td>").append(visit.getCity()).append("</td></tr>")
				.append("<tr><th>Client</th><td>").append(visit.getClientName()).append("</td></tr>")
				.append("<tr><th>Visit Type</th><td>").append(visit.getVisitType()).append("</td></tr>")
				.append("<tr><th>Purpose</th><td>").append(visit.getPurpose()).append("</td></tr>")
				.append("<tr><th>Status</th><td class='status'>").append(status).append("</td></tr>")
				.append("<tr><th>Admin Remark</th><td>")
				.append(visit.getAdminRemark() == null ? "-" : visit.getAdminRemark()).append("</td></tr>")
				.append("</table>")
				.append("<p>If you have any questions or need further information, please feel free to reach out.</p>")
				.append("<p>Best regards,<br/>Digital India Team</p>").append("</div></body></html>");

		return sb.toString();
	}

	public ResponseEntity getLocationBasedOnTourPlanRef(String empId, String refNo) {
		try {
			if (empId == null || empId.trim().isEmpty() || refNo == null || refNo.trim().isEmpty()) {
				return new ResponseEntity("empId and refNo are required", 400, null);
			}

			Optional<TourPlan> tourPlanOpt = planRepository.findByRefNoAndCreatedBy(refNo.trim(), empId.trim());

			if (tourPlanOpt.isEmpty()) {
				return new ResponseEntity("No TourPlan found for given refNo and empId", 404, null);
			}

			TourPlan tourPlan = tourPlanOpt.get();
			String status = tourPlan.getStatus();

			if ("Approved".equalsIgnoreCase(status)) {
				return getLatestAttendanceLocation(empId);
			} else if ("Partial Completed".equalsIgnoreCase(status)) {
				List<TourVisit> visits = tourVisitRepository.findByTourPlan_RefNo(refNo.trim());

				TourVisit latestCompletedVisit = null;
				for (TourVisit visit : visits) {
					if ("Completed".equalsIgnoreCase(visit.getVisitStatus())) {
						if (latestCompletedVisit == null
								|| visit.getUpdatedAt().isAfter(latestCompletedVisit.getUpdatedAt())) {
							latestCompletedVisit = visit;
						}
					}
				}

				if (latestCompletedVisit != null) {
					String tourVisitId = latestCompletedVisit.getTourVisitId();

					Optional<DailyVisit> dailyVisitOpt = dailyVisitRepository.findByTourVisitIdAndCreatedBy(tourVisitId,
							empId.trim());

					if (dailyVisitOpt.isPresent()) {
						return new ResponseEntity("Latest location from completed visit fetched successfully", 200,
								dailyVisitOpt.get().getLocation());
					} else {
						return new ResponseEntity("No DailyVisit found for latest completed TourVisit", 404, null);
					}
				} else {
					return new ResponseEntity("No completed TourVisit found under this TourPlan", 404, null);
				}
			} else {
				return new ResponseEntity("TourPlan status is neither 'Approved' nor 'Partial Completed'", 400, null);
			}

		} catch (Exception e) {
			return new ResponseEntity("Error occurred: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getLatestAttendanceLocation(String empId) {
		try {
			if (empId == null || empId.trim().isEmpty()) {
				return new ResponseEntity("Employee ID is required", 400, null);
			}

			LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
			LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);

			Optional<EmployeeAttendanceEntity> attendanceOpt = attendanceRepo.findLatestTodayAttendance(empId.trim(),
					"In Visit", startOfDay, endOfDay);

			if (attendanceOpt.isPresent()) {
				return new ResponseEntity("Location found", 200, attendanceOpt.get().getAttendanceLocation());
			} else {
				return new ResponseEntity("No location found for today", 404, null);
			}

		} catch (Exception e) {
			return new ResponseEntity("Error: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getLatestOnTourAndInVisitLocations(String empId) {
		try {
			if (empId == null || empId.trim().isEmpty()) {
				return new ResponseEntity("Employee ID must not be empty", 400, null);
			}

			Optional<EmployeeAttendanceEntity> onTourAttendanceOpt = attendanceRepo.findLatestAttendanceByStatus(empId,
					"On Tour");
			Optional<EmployeeAttendanceEntity> stayAttendanceOpt = attendanceRepo.findLatestAttendanceByStatus(empId,
					"In Visit");

			String startLocation = onTourAttendanceOpt.map(EmployeeAttendanceEntity::getAttendanceLocation)
					.orElse(null);
			String endLocation = stayAttendanceOpt.map(EmployeeAttendanceEntity::getAttendanceLocation).orElse(null);

			Map<String, String> responsePayload = new HashMap<>();
			responsePayload.put("startLocation", startLocation);
			responsePayload.put("endLocation", endLocation);

			return new ResponseEntity("Fetched latest attendance locations", 200, responsePayload);
		} catch (Exception e) {
			return new ResponseEntity("Failed to fetch attendance locations: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getLatestInVisitAndCloseTourLocations(String empId) {
		try {
			if (empId == null || empId.trim().isEmpty()) {
				return new ResponseEntity("Employee ID must not be empty", 400, null);
			}

			Optional<EmployeeAttendanceEntity> inVisitAttendanceOpt = attendanceRepo.findLatestAttendanceByStatus(empId,
					"In Visit");

			Optional<EmployeeAttendanceEntity> closeTourAttendanceOpt = attendanceRepo
					.findLatestAttendanceByStatusForToday(empId, "Tour Closed");

			String startLocation = inVisitAttendanceOpt.map(EmployeeAttendanceEntity::getAttendanceLocation)
					.orElse(null);
			String endLocation = closeTourAttendanceOpt.map(EmployeeAttendanceEntity::getAttendanceLocation)
					.orElse(null);

			Map<String, String> responsePayload = new HashMap<>();
			responsePayload.put("startLocation", startLocation);
			responsePayload.put("endLocation", endLocation);

			return new ResponseEntity("Fetched latest attendance locations", 200, responsePayload);
		} catch (Exception e) {
			return new ResponseEntity("Failed to fetch attendance locations: " + e.getMessage(), 500, null);
		}
	}

	// ✅ Runs every day at 10:00 AM
	//@Scheduled(cron = "0 0 10 * * *")
	public ResponseEntity finalizeTourIfEligible() {
		try { 
			List<DailyVisit> dailyVisits = dailyVisitRepository.findByStatus("On Hold");
			if (dailyVisits.isEmpty()) {
				return new ResponseEntity("No On Hold visits found", 404, new HashMap<>());
			}

			for (DailyVisit dailyVisit : dailyVisits) {
				String empId = dailyVisit.getCreatedBy();
				LocalDate closingDate = dailyVisit.getTourClosingDate();
				String tourVisitId = dailyVisit.getTourVisitId();

				Optional<TourVisit> optionalTourVisit = tourVisitRepository.findByTourVisitId(tourVisitId);
				if (optionalTourVisit.isEmpty()) {
					return new ResponseEntity("TourVisit not found", 404, new HashMap<>());
				}

				TourVisit tourVisit = optionalTourVisit.get();
				TourPlan tourPlan = tourVisit.getTourPlan();
				if (tourPlan == null) {
					return new ResponseEntity("Associated TourPlan not found", 404, new HashMap<>());
				}

				Optional<EmployeeAttendanceEntity> startAttendanceOpt = attendanceRepo
						.findLatestAttendanceByStatus(empId, "In Visit");
				LocalDateTime closingDateTime = closingDate.atStartOfDay();
				Optional<EmployeeAttendanceEntity> endAttendanceOpt = attendanceRepo
						.findLatestAttendanceAfterDate(empId, "Tour Closed", closingDateTime);

				Optional<EmployeeMasterEntity> empOpt = employeeMasterRepository.findById(empId);
				if (empOpt.isEmpty()) {
					return new ResponseEntity("Employee not found", 404, new HashMap<>());
				}
				EmployeeMasterEntity employee = empOpt.get();

				if (endAttendanceOpt.isEmpty()) {
					String htmlBody = """
							<html>
							<body style="font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 20px;">
							    <div style="max-width: 600px; margin: auto; background-color: #ffffff; padding: 25px; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,0.1);">
							        <h2 style="color: #2e6da4;">🚩 Tour Closure Reminder</h2>
							        <p style="font-size: 15px; color: #333;">
							            Dear <strong>%s</strong>,
							        </p>
							        <p style="font-size: 15px; color: #333;">
							            This is a reminder to close your tour by ensuring that attendance is punched at the base/postal location.
							        </p>
							        <table style="width: 100%%; border-collapse: collapse; margin-top: 20px; font-size: 14px;">
							            <tr>
							                <td style="padding: 8px; font-weight: bold;">Tour Ref No:</td>
							                <td style="padding: 8px;">%s</td>
							            </tr>
							            <tr>
							                <td style="padding: 8px; font-weight: bold;">Tour Visit ID:</td>
							                <td style="padding: 8px;">%s</td>
							            </tr>
							            <tr>
							                <td style="padding: 8px; font-weight: bold;">Week Start Date:</td>
							                <td style="padding: 8px;">%s</td>
							            </tr>
							            <tr>
							                <td style="padding: 8px; font-weight: bold;">Week End Date:</td>
							                <td style="padding: 8px;">%s</td>
							            </tr>
							            <tr>
							                <td style="padding: 8px; font-weight: bold;">Tour Closing Date:</td>
							                <td style="padding: 8px;">%s</td>
							            </tr>
							        </table>

							        <p style="margin-top: 25px; font-size: 14px; color: #555;">
							            Please complete the closure to proceed with further approvals and reporting.
							        </p>
							        <p style="font-size: 14px; color: #999;">This is an automated message. Do not reply to this email.</p>

							        <p style="font-size: 15px; color: #2e6da4;">Regards,<br>Digitals India </p>
							    </div>
							</body>
							</html>
							"""
							.formatted(employee.getEmpName(), tourPlan.getRefNo(), dailyVisit.getTourVisitId(),
									tourPlan.getWeekStart().toString(), tourPlan.getWeekEnd().toString(),
									dailyVisit.getTourClosingDate().toString());

					mailService.sendHtmlEmail(employee.getEmail(), "Reminder: Tour Closure Pending", htmlBody);
					return new ResponseEntity("Attendance missing on closing date. Reminder email sent.", 202,
							new HashMap<>());
				}

				String startLocation = startAttendanceOpt.map(EmployeeAttendanceEntity::getAttendanceLocation)
						.orElse(null);
				String endLocation = endAttendanceOpt.map(EmployeeAttendanceEntity::getAttendanceLocation).orElse(null);

				if (startLocation == null || endLocation == null) {
					return new ResponseEntity("Start or End location is missing in attendance", 400, new HashMap<>());
				}

				String postalAddress = employee.getPostalAddress();

				if (!isAddressApproximatelySame(endLocation, postalAddress)) {
					return new ResponseEntity("End location and postal address do not match closely", 409,
							new HashMap<>());
				}

				// Call the service to get the route cost
				ResponseEntity costResponse = routeExpensesService.getCostByLocations(startLocation, endLocation);

				// Check the response status code and payload
				if (costResponse.getStatusCode().equals(200) && costResponse.getPayload() != null) {
					// Extract the cost from the payload (assuming it is a Double)
					Double routeCost = (Double) costResponse.getPayload();

					dailyVisit.setStatus("Pending");
					dailyVisit.setClosingLocation(endLocation);
					dailyVisit.setReturnRouteCost(routeCost);
					dailyVisitRepository.save(dailyVisit);

					tourVisit.setVisitStatus("Completed");
					tourVisitRepository.save(tourVisit);

					tourPlan.setStatus("Completed");
					planRepository.save(tourPlan);

					return new ResponseEntity("Tour closed and all entities updated", 200, new HashMap<>());
				} else {
					return new ResponseEntity("Failed to fetch route cost", 400, new HashMap<>());
				}
			}

		} catch (Exception e) {
			return new ResponseEntity("An error occurred: " + e.getMessage(), 500, new HashMap<>());
		}

		return new ResponseEntity("No action taken", 204, new HashMap<>());
	}

	private boolean isAddressApproximatelySame(String addr1, String addr2) {
		if (addr1 == null || addr2 == null)
			return false;

		addr1 = addr1.replaceAll("(?i)digitals india security products pvt.? ltd.?\\.?\\s*", "");
		addr2 = addr2.replaceAll("(?i)digitals india security products pvt.? ltd.?\\.?\\s*", "");

		String norm1 = addr1.replaceAll("[^a-zA-Z0-9 ]", " ").toLowerCase().replaceAll("\\s+", " ").trim();
		String norm2 = addr2.replaceAll("[^a-zA-Z0-9 ]", " ").toLowerCase().replaceAll("\\s+", " ").trim();

		Set<String> words1 = new HashSet<>(Arrays.asList(norm1.split(" ")));
		Set<String> words2 = new HashSet<>(Arrays.asList(norm2.split(" ")));

		words1.retainAll(words2);

		return words1.size() >= 3;
	}

	public ResponseEntity notifyTourNotClosed(String clientName, String whoSaid, String reason, String status) {
		List<MailParamEntity> recipients = mailParamRepository.findAll();

		if (recipients == null || recipients.isEmpty()) {
			return new ResponseEntity("No email recipients found.", 404, null);
		}

		for (MailParamEntity recipient : recipients) {
			String html = generateEmailTemplate(recipient.getName(), clientName, whoSaid, reason, status);
			try {
				mailService.sendHtmlEmail(recipient.getEmail(), "Client Update Notification", html);
			} catch (MessagingException e) {
				e.printStackTrace();
				return new ResponseEntity("Failed to send email to: " + recipient.getEmail(), 500, null);
			} catch (Exception e) {
				e.printStackTrace();
				return new ResponseEntity("Unexpected error occurred while sending email to: " + recipient.getEmail(),
						500, null);
			}
		}

		return new ResponseEntity("Emails sent successfully!", 200, recipients);
	}

	private String generateEmailTemplate(String recipientName, String clientName, String whoSaid, String reason,
			String status) {
		return "<html>" + "<body style='font-family: Arial, sans-serif;'>"
				+ "<div style='padding:20px; border:1px solid #ccc; border-radius:8px; background:#f9f9f9; max-width:600px; margin:auto;'>"
				+ "<h2 style='color:#4CAF50;'>Dear " + recipientName + ",</h2>"

				+ "<table style='width:100%; border-collapse:collapse;'>"
				+ "<tr><td style='padding:8px; border:1px solid #ddd;'>Client Name:</td><td style='padding:8px; border:1px solid #ddd;'>"
				+ clientName + "</td></tr>"
				+ "<tr><td style='padding:8px; border:1px solid #ddd;'>Who Said:</td><td style='padding:8px; border:1px solid #ddd;'>"
				+ whoSaid + "</td></tr>"
				+ "<tr><td style='padding:8px; border:1px solid #ddd;'>Reason:</td><td style='padding:8px; border:1px solid #ddd;'>"
				+ reason + "</td></tr>"
				+ "<tr><td style='padding:8px; border:1px solid #ddd;'>Status:</td><td style='padding:8px; border:1px solid #ddd;'>"
				+ status + "</td></tr>" + "</table>" + "<br><p style='color:#888;'>Thank you,<br/>Digitals India </p>"
				+ "</div>" + "</body>" + "</html>";
	}

}
