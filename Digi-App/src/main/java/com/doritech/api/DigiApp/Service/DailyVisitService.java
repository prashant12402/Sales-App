package com.doritech.api.DigiApp.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.doritech.api.DigiApp.DTO.DailyVisitDTO;
import com.doritech.api.DigiApp.DTO.VisitExpenseExcelDTO;
import com.doritech.api.DigiApp.DTO.VisitImageDTO;
import com.doritech.api.DigiApp.Entity.DailyVisit;
import com.doritech.api.DigiApp.Entity.EmployeeMasterEntity;
import com.doritech.api.DigiApp.Entity.ExpenseTrackerEntity;
import com.doritech.api.DigiApp.Entity.MailParamEntity;
import com.doritech.api.DigiApp.Entity.OtherExpenseEntity;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Entity.TourPlan;
import com.doritech.api.DigiApp.Entity.TourVisit;
import com.doritech.api.DigiApp.Entity.VisitImage;
import com.doritech.api.DigiApp.Repository.DailyVisitRepository;
import com.doritech.api.DigiApp.Repository.EmployeeMasterRepository;
import com.doritech.api.DigiApp.Repository.ExpenseTrackerRepository;
import com.doritech.api.DigiApp.Repository.MailParamRepository;
import com.doritech.api.DigiApp.Repository.TourPlanRepository;
import com.doritech.api.DigiApp.Repository.TourVisitRepository;

import jakarta.servlet.http.HttpSession;

@Service
public class DailyVisitService {

	@Autowired
	private DailyVisitRepository dailyVisitRepository;
	@Autowired
	private TourPlanRepository tourPlanRepository;
	@Autowired
	private TourVisitRepository tourVisitRepository;
	@Autowired
	private EmployeeMasterRepository employeeMasterRepository;
	@Autowired
	private MailService mailService;
	@Autowired
	private MailParamRepository mailParamRepository;

	@Autowired
	private ExpenseTrackerRepository expenseTrackerRepository;

	@Value("${file.upload-dir}")
	private String baseUploadDir;

	@Async
	public void saveDailyVisitAsync(DailyVisitDTO dto, List<byte[]> imageBytesList, List<String> imageOriginalNames,
			List<String> imageContentTypes, byte[] visitFileBytes, String visitFileOriginalName,
			String visitFileContentType, String empId) {

		String imageUploadDir = "images";
		String fileUploadDir = "visitfiles";
		Path imagePath = Paths.get(baseUploadDir, imageUploadDir);
		Path filePath = Paths.get(baseUploadDir, fileUploadDir);

		try {
			Files.createDirectories(imagePath);
			Files.createDirectories(filePath);

			Optional<TourVisit> tourVisitOpt = tourVisitRepository.findByTourVisitId(dto.getTourVisitId());

			DailyVisit dailyVisit = new DailyVisit();
			dailyVisit.setTourVisitId(dto.getTourVisitId());
			dailyVisit.setVisitTime(dto.getVisitTime());
			dailyVisit.setSalesperson(dto.getSalesperson());
			dailyVisit.setVisitType(dto.getVisitType());
			dailyVisit.setOrganizationAddress(dto.getOrganizationAddress());
			dailyVisit.setOrgName(dto.getOrgName());
			dailyVisit.setZoneName(dto.getZoneName());
			dailyVisit.setTourClosingDate(dto.getTourClosingDate());
			dailyVisit.setEmdId(empId);
			dailyVisit.setCreatedBy(empId);
			dailyVisit.setContactPerson(dto.getContactPerson());
			dailyVisit.setClosingDistance(dto.getClosingDistance());
			dailyVisit.setReturnVisitStatus(dto.getReturnVisitStatus());
			dailyVisit.setJourneyType(dto.getJourneyType());
			dailyVisit.setClientType(dto.getClientType());
			dailyVisit.setDistance(dto.getDistance());
			dailyVisit.setOnwardRouteCost(dto.getOnwardRouteCost());
			dailyVisit.setReturnRouteCost(dto.getReturnRouteCost());
			dailyVisit.setClosingLocation(dto.getClosingLocation());
			dailyVisit.setTotalDistance(dto.getTotalDistance());
			dailyVisit.setPurpose(dto.getPurpose());
			dailyVisit.setLocation(dto.getLocation());
			dailyVisit.setOutcome(dto.getOutcome());
			dailyVisit.setProductsDiscussed(dto.getProductsDiscussed());
			dailyVisit.setEstimateGiven(dto.getEstimateGiven());
			dailyVisit.setOrderBooked(dto.getOrderBooked());
			dailyVisit.setOrderValue(dto.getOrderValue());
			dailyVisit.setTasks(dto.getTasks());
			dailyVisit.setFollowUpDate(dto.getFollowUpDate());

			if ("Yes".equalsIgnoreCase(dto.getReturnVisitStatus())) {
				dailyVisit.setStatus("On Hold");
			} else {
				dailyVisit.setStatus("Pending");
			}

			List<VisitImage> visitImages = new ArrayList<>();
			for (int i = 0; i < imageBytesList.size(); i++) {
				String origName = imageOriginalNames.get(i);
				String extension = origName != null && origName.contains(".")
						? origName.substring(origName.lastIndexOf("."))
						: "";
				String baseName = origName != null ? origName.substring(0, origName.lastIndexOf(".")) : "image";
				String uniqueFilename = baseName + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
				Path fileSavePath = imagePath.resolve(uniqueFilename);
				Files.write(fileSavePath, imageBytesList.get(i));

				String relativeImagePath = Paths.get(imageUploadDir, uniqueFilename).toString().replace("\\", "/");

				VisitImage visitImage = new VisitImage();
				visitImage.setImageName(uniqueFilename);
				visitImage.setImagePath(relativeImagePath);
				visitImage.setImageType(imageContentTypes.get(i));
				visitImage.setImageData(null);
				visitImage.setDailyVisit(dailyVisit);
				visitImages.add(visitImage);
			}

			// Save visitFile
			if (visitFileBytes != null && visitFileOriginalName != null) {
				String extension = visitFileOriginalName.substring(visitFileOriginalName.lastIndexOf("."));
				String uniqueFilename = UUID.randomUUID().toString() + extension;
				Path visitFileSavePath = filePath.resolve(uniqueFilename);
				Files.write(visitFileSavePath, visitFileBytes);

				String relativeVisitFilePath = Paths.get(fileUploadDir, uniqueFilename).toString().replace("\\", "/");

				dailyVisit.setVisitFileName(uniqueFilename);
				dailyVisit.setVisitFilePath(relativeVisitFilePath);
				dailyVisit.setVisitFileType(visitFileContentType);
			}

			dailyVisit.setImages(visitImages);
			DailyVisit savedVisit = dailyVisitRepository.save(dailyVisit);

			if (tourVisitOpt.isPresent()) {
				TourVisit tourVisit = tourVisitOpt.get();

				if ("Yes".equalsIgnoreCase(dto.getReturnVisitStatus())) {
					tourVisit.setVisitStatus("On Hold");
				} else {
					tourVisit.setVisitStatus("Completed");
				}
				tourVisitRepository.save(tourVisit);

				TourPlan tourPlan = tourVisit.getTourPlan();
				List<TourVisit> tourVisits = tourVisitRepository.findByTourPlanRefNo(tourPlan.getRefNo());

				boolean hasApproved = false;
				boolean allCompletedOrRejected = true;

				for (TourVisit v : tourVisits) {
					String status = v.getVisitStatus();
					if ("Approved".equalsIgnoreCase(status)) {
						hasApproved = true;
						allCompletedOrRejected = false;
					}
					if (!status.equalsIgnoreCase("Completed") && !status.equalsIgnoreCase("Rejected")
							&& !status.equalsIgnoreCase("Approved")) {
						allCompletedOrRejected = false;
					}
				}

				if ("Yes".equalsIgnoreCase(dto.getReturnVisitStatus())) {
					tourPlan.setStatus("On Hold");
				} else {
					if (hasApproved) {
						tourPlan.setStatus("Partial Completed");
					} else if (allCompletedOrRejected) {
						tourPlan.setStatus("Completed");
					}
				}

				tourPlanRepository.save(tourPlan);
			}

			if (dto.getFollowUpDate() != null) {
				createFollowUpTourPlanAndVisit(dto, empId);
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void createFollowUpTourPlanAndVisit(DailyVisitDTO dto, String empId) {
		if (dto.getFollowUpDate() == null)
			return;

		Optional<TourVisit> existingVisitOpt = tourVisitRepository.findByTourVisitId(dto.getTourVisitId());
		String newRefNo = "REF" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));

		TourPlan newPlan = new TourPlan();
		newPlan.setRefNo(newRefNo);
		newPlan.setWeekStart(dto.getFollowUpDate());
		newPlan.setWeekEnd(dto.getFollowUpDate());
		newPlan.setCreatedAt(LocalDate.now());
		newPlan.setCreatedBy(empId);
		newPlan.setEmpId(empId);
		newPlan.setStatus("Pending");
		newPlan.setUpdateAt(LocalDate.now());
		newPlan.setUpdateBy(empId);
		newPlan.setFundRequest(dto.getFundRequest());
		newPlan.setHotelStay(dto.getHotelStay());

		if (existingVisitOpt.isPresent()) {
			TourVisit old = existingVisitOpt.get();
			newPlan.setEmpId(old.getTourPlan().getEmpId());
			newPlan.setBranchCode(old.getTourPlan().getBranchCode());
		}

		tourPlanRepository.save(newPlan);

		TourVisit newVisit = new TourVisit();
		newVisit.setTourPlan(newPlan);
		newVisit.setVisitDate(dto.getFollowUpDate());
		newVisit.setTourVisitId(newRefNo + "-01");
		newVisit.setCity(dto.getOrganizationAddress());
		newVisit.setClientName(dto.getOrgName());
		newVisit.setZoneName(dto.getZoneName());
		newVisit.setClientType(dto.getClientType());
		newVisit.setVisitType(dto.getVisitType());
		newVisit.setPurpose(dto.getPurpose());
		newVisit.setRemarks(dto.getRemarks());
		newVisit.setVisitStatus("Pending");
		newVisit.setCreatedBy(empId);

		tourVisitRepository.save(newVisit);
	}

	public ResponseEntity getAllDailyVisits(HttpSession session, int page, int size, String status) {
		try {
			String empId = (String) session.getAttribute("empId");
			if (empId == null) {
				return new ResponseEntity("User not logged in", 401, null);
			}

			Optional<EmployeeMasterEntity> optionalEmployee = employeeMasterRepository.findById(empId);
			if (optionalEmployee.isEmpty()) {
				return new ResponseEntity("Employee not found", 404, null);
			}

			EmployeeMasterEntity employee = optionalEmployee.get();
			if (!"ADMIN".equalsIgnoreCase(employee.getEmpRole())) {
				return new ResponseEntity("Access denied. Only admin can view daily visits", 403, null);
			}

			Pageable pageable = PageRequest.of(page, size, Sort.by("visitTime").descending());

			Page<DailyVisit> visitPage = (status == null || status.trim().isEmpty())
					? dailyVisitRepository.findAll(pageable)
					: dailyVisitRepository.findByStatusIgnoreCase(status.trim(), pageable);

			List<DailyVisitDTO> dtoList = visitPage.getContent().stream().filter(visit -> {
				String tourVisitId = visit.getTourVisitId();
				if (tourVisitId == null || tourVisitId.trim().isEmpty()) {
					return true;
				}

				Optional<TourVisit> tourVisitOpt = tourVisitRepository.findByTourVisitId(tourVisitId);
				if (tourVisitOpt.isEmpty()) {
					return true;
				}

				TourVisit tourVisit = tourVisitOpt.get();
				TourPlan tourPlan = tourVisit.getTourPlan();
				return tourPlan != null && "Completed".equalsIgnoreCase(tourPlan.getStatus());
			}).map(visit -> {
				DailyVisitDTO dto = new DailyVisitDTO();
				BeanUtils.copyProperties(visit, dto);
				dto.setVisitFileData(null);
				dto.setImages(null);

				String creatorId = visit.getCreatedBy();
				if (creatorId != null && !creatorId.isEmpty()) {
					Optional<EmployeeMasterEntity> createdByEmp = employeeMasterRepository.findById(creatorId);
					dto.setCreatedBy(createdByEmp.map(EmployeeMasterEntity::getEmpName).orElse(creatorId));
				} else {
					dto.setCreatedBy(null);
				}

				return dto;
			}).collect(Collectors.toList());

			Map<String, Object> response = new HashMap<>();
			response.put("visits", dtoList);
			response.put("currentPage", visitPage.getNumber());
			response.put("totalItems", visitPage.getTotalElements());
			response.put("totalPages", visitPage.getTotalPages());

			return new ResponseEntity("Daily visits fetched successfully", 200, response);

		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity("Error fetching daily visits", 500, null);
		}
	}

	public ResponseEntity getVisitFileById(Long id) {
		try {
			Optional<DailyVisit> visitOpt = dailyVisitRepository.findById(id);
			if (visitOpt.isEmpty()) {
				return new ResponseEntity("Visit not found", 404, null);
			}

			DailyVisit visit = visitOpt.get();
			if (visit.getVisitFilePath() == null) {
				return new ResponseEntity("No file available", 204, null);
			}

			Path filePath = Paths.get(baseUploadDir, visit.getVisitFilePath());
			byte[] fileBytes = Files.readAllBytes(filePath);
			String base64 = Base64.getEncoder().encodeToString(fileBytes);

			Map<String, Object> fileData = new HashMap<>();
			fileData.put("fileName", visit.getVisitFileName());
			fileData.put("fileType", visit.getVisitFileType());
			fileData.put("fileData", base64);

			return new ResponseEntity("Visit file fetched successfully", 200, fileData);
		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity("Error reading visit file", 500, null);
		}
	}

	public ResponseEntity getVisitImagesByVisitId(Long visitId) {
		try {
			Optional<DailyVisit> visitOpt = dailyVisitRepository.findById(visitId);
			if (visitOpt.isEmpty()) {
				return new ResponseEntity("Visit not found", 404, null);
			}

			List<VisitImageDTO> imageDTOs = new ArrayList<>();
			for (VisitImage image : visitOpt.get().getImages()) {
				VisitImageDTO dto = new VisitImageDTO();
				BeanUtils.copyProperties(image, dto);

				if (image.getImagePath() != null) {
					try {
						Path imagePath = Paths.get(baseUploadDir, image.getImagePath());
						byte[] bytes = Files.readAllBytes(imagePath);
						String base64 = Base64.getEncoder().encodeToString(bytes);
						dto.setImageData(base64);
					} catch (Exception e) {
						e.printStackTrace();
						dto.setImageData(null);
					}
				}

				imageDTOs.add(dto);
			}

			return new ResponseEntity("Images fetched successfully", 200, imageDTOs);
		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity("Error fetching visit images", 500, null);
		}
	}

	public ResponseEntity getAllDailyVisitsForEmployee(HttpSession session, int page, int size) {
		try {
			String empId = (String) session.getAttribute("empId");
			if (empId == null) {
				return new ResponseEntity("User not logged in", 401, null);
			}

			Optional<EmployeeMasterEntity> optionalEmployee = employeeMasterRepository.findById(empId);
			if (optionalEmployee.isEmpty()) {
				return new ResponseEntity("Employee not found", 404, null);
			}

			EmployeeMasterEntity employee = optionalEmployee.get();

			if (!"EMPLOYEE".equalsIgnoreCase(employee.getEmpRole())) {
				return new ResponseEntity("Access denied. Only EMPLOYEE role is allowed", 403, null);
			}

			Pageable pageable = PageRequest.of(page, size, Sort.by("visitTime").descending());
			Page<DailyVisit> visitPage = dailyVisitRepository.findByCreatedBy(empId, pageable);

			List<DailyVisitDTO> dtoList = visitPage.getContent().stream().map(visit -> {
				DailyVisitDTO dto = new DailyVisitDTO();
				BeanUtils.copyProperties(visit, dto);
				dto.setVisitFileData(null);
				dto.setImages(null);
				dto.setCreatedBy(employee.getEmpName());
				return dto;
			}).collect(Collectors.toList());

			Map<String, Object> responseData = new HashMap<>();
			responseData.put("visits", dtoList);
			responseData.put("currentPage", visitPage.getNumber());
			responseData.put("totalItems", visitPage.getTotalElements());
			responseData.put("totalPages", visitPage.getTotalPages());

			return new ResponseEntity("Daily visits fetched successfully", 200, responseData);

		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity("An error occurred while fetching daily visits", 500, null);
		}
	}

	public ResponseEntity updateDailyVisitStatusByTourVisitId(String tourVisitId, String status,
			String rejectedRemark) {
		List<DailyVisit> visits = dailyVisitRepository.findAllByTourVisitId(tourVisitId);

		if (visits.isEmpty()) {
			return new ResponseEntity("No visits found for tourVisitId: " + tourVisitId, 404, null);
		}

		for (DailyVisit visit : visits) {
			visit.setStatus(status);
			visit.setRejectRemark(rejectedRemark);
		}
		dailyVisitRepository.saveAll(visits);

		for (DailyVisit visit : visits) {
			String creatorId = visit.getCreatedBy();
			if (creatorId == null || creatorId.isEmpty())
				continue;

			try {
				EmployeeMasterEntity employee = employeeMasterRepository.findByEmpId(creatorId);
				if (employee == null)
					continue;

				String email = employee.getEmail();
				String name = employee.getEmpName();

				String orgName = visit.getOrgName() != null ? visit.getOrgName() : "N/A";
				String zoneName = visit.getZoneName() != null ? visit.getZoneName() : "N/A";
				String orgAddress = visit.getOrganizationAddress() != null ? visit.getOrganizationAddress() : "N/A";
				LocalDate visitDate = visit.getVisitTime() != null ? visit.getVisitTime().toLocalDate() : null;

				String emailBody = buildEmailBody(name, tourVisitId, status, rejectedRemark, orgName, zoneName,
						orgAddress, visitDate);

				mailService.sendHtmlEmail(email, "Daily Visit Status Updated", emailBody);
			} catch (Exception e) {
			}
		}

		List<MailParamEntity> mailParams = mailParamRepository.findAll();
		for (MailParamEntity mailParam : mailParams) {
			try {
				String email = mailParam.getEmail();
				String name = mailParam.getName();

				for (DailyVisit visit : visits) {
					String creatorId = visit.getCreatedBy();
					String empName = "N/A";
					if (creatorId != null && !creatorId.isEmpty()) {
						EmployeeMasterEntity emp = employeeMasterRepository.findByEmpId(creatorId);
						if (emp != null) {
							empName = emp.getEmpName();
						}
					}

					String orgName = visit.getOrgName() != null ? visit.getOrgName() : "N/A";
					String zoneName = visit.getZoneName() != null ? visit.getZoneName() : "N/A";
					String orgAddress = visit.getOrganizationAddress() != null ? visit.getOrganizationAddress() : "N/A";
					LocalDate visitDate = visit.getVisitTime() != null ? visit.getVisitTime().toLocalDate() : null;

					String emailBody = buildExternalEmailBody(name, tourVisitId, status, rejectedRemark, orgName,
							zoneName, orgAddress, visitDate, empName);

					mailService.sendHtmlEmail(email, "Daily Visit Status Updated", emailBody);
				}
			} catch (Exception e) {
			}
		}

		List<DailyVisitDTO> responseList = new ArrayList<>();
		for (DailyVisit visit : visits) {
			DailyVisitDTO dto = new DailyVisitDTO();
			dto.setTourVisitId(visit.getTourVisitId());
			dto.setVisitTime(visit.getVisitTime());
			dto.setStatus(visit.getStatus());
			dto.setRejectRemark(visit.getRejectRemark());
			responseList.add(dto);
		}

		return new ResponseEntity("Status updated and emails sent.", 200, responseList);
	}

	private String buildEmailBody(String name, String tourVisitId, String status, String rejectedRemark, String orgName,
			String zoneName, String orgAddress, LocalDate visitDate) {
		String formattedDate = visitDate != null ? visitDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")) : "N/A";

		return "<html><body>" + "<h3>Dear " + name + ",</h3>"
				+ "<p>Your daily visit status has been updated. Details:</p>" + "<table border='1'>"
				+ "<tr><td>Tour Visit ID</td><td>" + tourVisitId + "</td></tr>" + "<tr><td>Organization</td><td>"
				+ orgName + "</td></tr>" + "<tr><td>Zone</td><td>" + zoneName + "</td></tr>"
				+ "<tr><td>Address</td><td>" + orgAddress + "</td></tr>" + "<tr><td>Visit Date</td><td>" + formattedDate
				+ "</td></tr>" + "<tr><td>Status</td><td>" + status + "</td></tr>" + "<tr><td>Remark</td><td>"
				+ (rejectedRemark != null ? rejectedRemark : "N/A") + "</td></tr>" + "</table>"
				+ "<p>Regards,<br/>DigiApp Team</p>" + "</body></html>";
	}

	private String buildExternalEmailBody(String recipientName, String tourVisitId, String status,
			String rejectedRemark, String orgName, String zoneName, String orgAddress, LocalDate visitDate,
			String empName) {
		String formattedDate = visitDate != null ? visitDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")) : "N/A";

		return "<html><body>" + "<h3>Dear " + recipientName + ",</h3>"
				+ "<p>This is to inform you that the status of a daily visit has been updated.</p>"
				+ "<table border='1'>" + "<tr><td><b>Employee Name</b></td><td>" + empName + "</td></tr>"
				+ "<tr><td><b>Tour Visit ID</b></td><td>" + tourVisitId + "</td></tr>"
				+ "<tr><td><b>Organization</b></td><td>" + orgName + "</td></tr>" + "<tr><td><b>Zone</b></td><td>"
				+ zoneName + "</td></tr>" + "<tr><td><b>Address</b></td><td>" + orgAddress + "</td></tr>"
				+ "<tr><td><b>Visit Date</b></td><td>" + formattedDate + "</td></tr>" + "<tr><td><b>Status</b></td><td>"
				+ status + "</td></tr>" + "<tr><td><b>Remark</b></td><td>"
				+ (rejectedRemark != null ? rejectedRemark : "N/A") + "</td></tr>" + "</table>"
				+ "<p>Regards,<br/>DigiApp Team</p>" + "</body></html>";
	}

	public ResponseEntity getAllDailyVisitsBasedOnExpense(HttpSession session, int page, int size, String status) {
		try {
			String empId = (String) session.getAttribute("empId");
			if (empId == null) {
				return new ResponseEntity("User not logged in", 401, null);
			}

			Optional<EmployeeMasterEntity> optionalEmployee = employeeMasterRepository.findById(empId);
			if (optionalEmployee.isEmpty()) {
				return new ResponseEntity("Employee not found", 404, null);
			}

			EmployeeMasterEntity employee = optionalEmployee.get();
			if (!"ADMIN".equalsIgnoreCase(employee.getEmpRole())) {
				return new ResponseEntity("Access denied. Only admin can view daily visits", 403, null);
			}

			Pageable pageable = PageRequest.of(page, size);

			Page<DailyVisit> visitPage = dailyVisitRepository.findAllWithOrWithoutExpenseStatus(
					(status == null || status.trim().isEmpty()) ? null : status.trim(), pageable);

			List<DailyVisitDTO> dtoList = visitPage.getContent().stream().map(visit -> {
				DailyVisitDTO dto = new DailyVisitDTO();
				BeanUtils.copyProperties(visit, dto);
				dto.setVisitFileData(null);
				dto.setImages(null);

				String createdById = visit.getCreatedBy();
				Optional<EmployeeMasterEntity> createdByEmployee = employeeMasterRepository.findById(createdById);
				if (createdByEmployee.isPresent()) {
					dto.setCreatedBy(createdByEmployee.get().getEmpName());
				} else {
					dto.setCreatedBy(createdById);
				}

				return dto;
			}).collect(Collectors.toList());

			Map<String, Object> response = new HashMap<>();
			response.put("visits", dtoList);
			response.put("currentPage", visitPage.getNumber());
			response.put("totalItems", visitPage.getTotalElements());
			response.put("totalPages", visitPage.getTotalPages());

			return new ResponseEntity("Daily visits fetched successfully", 200, response);

		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity("Error fetching daily visits", 500, null);
		}
	}

	public ResponseEntity getAllDailyVisitsBasedOnExpense(HttpSession session, int page, int size, String status,
			String createdBy, LocalDate startDate, LocalDate endDate) {

		try {
			String empId = (String) session.getAttribute("empId");
			if (empId == null) {
				return new ResponseEntity("User not logged in", 401, null);
			}

			Optional<EmployeeMasterEntity> optionalEmployee = employeeMasterRepository.findById(empId);
			if (optionalEmployee.isEmpty()) {
				return new ResponseEntity("Employee not found", 404, null);
			}

			EmployeeMasterEntity employee = optionalEmployee.get();
			if (!"ADMIN".equalsIgnoreCase(employee.getEmpRole())) {
				return new ResponseEntity("Access denied. Only admin can view daily visits", 403, null);
			}

			Pageable pageable = PageRequest.of(page, size, Sort.by("visitTime").descending());

			Page<DailyVisit> visitPage = dailyVisitRepository.findAllWithFilters(status != null ? status.trim() : null,
					createdBy != null ? createdBy.trim() : null, startDate, endDate, pageable);

			List<DailyVisitDTO> dtoList = visitPage.getContent().stream().map(visit -> {
				DailyVisitDTO dto = new DailyVisitDTO();
				BeanUtils.copyProperties(visit, dto);
				dto.setVisitFileData(null);
				dto.setImages(null);

				String createdById = visit.getCreatedBy();
				Optional<EmployeeMasterEntity> createdByEmployee = employeeMasterRepository.findById(createdById);
				if (createdByEmployee.isPresent()) {
					dto.setCreatedBy(createdByEmployee.get().getEmpName());
				} else {
					dto.setCreatedBy(createdById);
				}

				return dto;
			}).collect(Collectors.toList());

			Map<String, Object> response = new HashMap<>();
			response.put("visits", dtoList);
			response.put("currentPage", visitPage.getNumber());
			response.put("totalItems", visitPage.getTotalElements());
			response.put("totalPages", visitPage.getTotalPages());

			return new ResponseEntity("Daily visits fetched successfully", 200, response);

		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity("Error fetching daily visits", 500, null);
		}
	}

	public ResponseEntity getVisitsByExpenseStatus(HttpSession session, int page, int size, String status,
			String createdBy, LocalDate startDate, LocalDate endDate) {

		try {
			String empId = (String) session.getAttribute("empId");
			if (empId == null) {
				return new ResponseEntity("User not logged in", 401, null);
			}

			Optional<EmployeeMasterEntity> optionalEmployee = employeeMasterRepository.findById(empId);
			if (optionalEmployee.isEmpty()) {
				return new ResponseEntity("Employee not found", 404, null);
			}

			EmployeeMasterEntity employee = optionalEmployee.get();
			if (!"ADMIN".equalsIgnoreCase(employee.getEmpRole())) {
				return new ResponseEntity("Access denied. Only admin can view daily visits", 403, null);
			}

			Pageable pageable = PageRequest.of(page, size, Sort.by("visitTime").descending());

			Page<DailyVisit> visitPage = dailyVisitRepository.findAllWithFilters(status != null ? status.trim() : null,
					createdBy != null ? createdBy.trim() : null, startDate, endDate, pageable);

			List<DailyVisitDTO> dtoList = visitPage.getContent().stream().map(visit -> {
				DailyVisitDTO dto = new DailyVisitDTO();
				BeanUtils.copyProperties(visit, dto);
				dto.setVisitFileData(null);
				dto.setImages(null);

				String createdById = visit.getCreatedBy();
				Optional<EmployeeMasterEntity> createdByEmployee = employeeMasterRepository.findById(createdById);
				if (createdByEmployee.isPresent()) {
					dto.setCreatedBy(createdByEmployee.get().getEmpName());
				} else {
					dto.setCreatedBy(createdById);
				}

				return dto;
			}).collect(Collectors.toList());

			Map<String, Object> response = new HashMap<>();
			response.put("visits", dtoList);
			response.put("currentPage", visitPage.getNumber());
			response.put("totalItems", visitPage.getTotalElements());
			response.put("totalPages", visitPage.getTotalPages());

			return new ResponseEntity("Daily visits fetched successfully", 200, response);

		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity("Error fetching daily visits", 500, null);
		}
	}

	public ResponseEntity getStatusCountsForLoggedInEmployee(HttpSession session) {
		try {
			String empId = (String) session.getAttribute("empId");
			if (empId == null) {
				return new ResponseEntity("Employee ID not found in session", 401, null);
			}

			Map<String, Long> dailyVisitCounts = new HashMap<>();
			dailyVisitCounts.put("Pending", dailyVisitRepository.countByStatusAndCreatedBy("Pending", empId));
			dailyVisitCounts.put("Approved", dailyVisitRepository.countByStatusAndCreatedBy("Approved", empId));
			dailyVisitCounts.put("Rejected", dailyVisitRepository.countByStatusAndCreatedBy("Rejected", empId));
			dailyVisitCounts.put("Completed", dailyVisitRepository.countByStatusAndCreatedBy("Completed", empId));

			Map<String, Long> expenseTrackerCounts = new HashMap<>();
			expenseTrackerCounts.put("Pending",
					expenseTrackerRepository.countByExpenseStatusAndCreatedBy("Pending", empId));
			expenseTrackerCounts.put("Approved",
					expenseTrackerRepository.countByExpenseStatusAndCreatedBy("Approved", empId));
			expenseTrackerCounts.put("Rejected",
					expenseTrackerRepository.countByExpenseStatusAndCreatedBy("Rejected", empId));
			expenseTrackerCounts.put("Paid", expenseTrackerRepository.countByExpenseStatusAndCreatedBy("Paid", empId));

			Map<String, Object> data = new HashMap<>();
			data.put("dailyVisit", dailyVisitCounts);
			data.put("expenseTracker", expenseTrackerCounts);

			return new ResponseEntity("Status counts fetched successfully", 200, data);

		} catch (Exception e) {
			return new ResponseEntity("Error while fetching status counts: " + e.getMessage(), 500, null);
		}
	}

	public void generateExcelForEmployee(String empId, LocalDateTime startDate, LocalDateTime endDate,
			OutputStream outputStream) {
		try {
			List<DailyVisit> visits = dailyVisitRepository.findByCreatedByAndVisitTimeBetween(empId, startDate,
					endDate);

			List<String> tourIds = visits.stream().map(DailyVisit::getTourVisitId).collect(Collectors.toList());

			List<ExpenseTrackerEntity> expenses = expenseTrackerRepository.findByTourVisitIdIn(tourIds);

			Set<String> paymentDoneByIds = expenses.stream().map(ExpenseTrackerEntity::getPaymentDoneBy)
					.filter(Objects::nonNull).collect(Collectors.toSet());

			Map<String, String> empIdNameMap = employeeMasterRepository.findAllById(paymentDoneByIds).stream()
					.collect(Collectors.toMap(EmployeeMasterEntity::getEmpId, EmployeeMasterEntity::getEmpName));

			List<VisitExpenseExcelDTO> dtoList = visits.stream().map(visit -> {
				VisitExpenseExcelDTO dto = new VisitExpenseExcelDTO();
				dto.setTourVisitId(visit.getTourVisitId());
				dto.setVisitTime(visit.getVisitTime());
				dto.setSalesperson(visit.getSalesperson());
				dto.setZoneName(visit.getZoneName());
				dto.setVisitType(visit.getVisitType());
				dto.setOrgName(visit.getOrgName());
				dto.setOrganizationAddress(visit.getOrganizationAddress());
				dto.setContactPerson(visit.getContactPerson());
				dto.setClientType(visit.getClientType());
				dto.setPurpose(visit.getPurpose());
				dto.setOutcome(visit.getOutcome());
				dto.setJourneyType(visit.getJourneyType());
				dto.setDistance(visit.getDistance());
				dto.setTotalDistance(visit.getTotalDistance());
				dto.setOnwardRouteCost(visit.getOnwardRouteCost());
				dto.setReturnRouteCost(visit.getReturnRouteCost());
				dto.setVisitStatus(visit.getStatus());

				ExpenseTrackerEntity expense = expenses.stream()
						.filter(e -> e.getTourVisitId().equals(visit.getTourVisitId())).findFirst().orElse(null);

				if (expense != null) {
					dto.setBranch(expense.getBranch());
					dto.setTravelMode(expense.getTravelMode());
					dto.setTotalDistanceKm(expense.getTotalDistanceKm());
					dto.setTotalFixRouteCost(expense.getTotalFixRouteCost());
					dto.setTravelExpense(expense.getTravelExpense());
					dto.setOtherExpense(expense.getOtherExpense());
					dto.setTotalExpense(expense.getTotalExpense());
					dto.setExpenseStatus(expense.getExpenseStatus());
					dto.setApprovalRemark(expense.getApprovalRemark());

					String empName = empIdNameMap.getOrDefault(expense.getPaymentDoneBy(), "NA");
					dto.setPaymentDoneBy(empName);

					dto.setPaymentDoneAt(expense.getPaymentDoneAt());
					dto.setExpenseCreatedAt(expense.getCreatedAt());

					List<String> otherDescriptions = expense.getOtherExpenses() != null
							? expense.getOtherExpenses().stream().map(OtherExpenseEntity::getDescription)
									.filter(d -> d != null && !d.isEmpty()).collect(Collectors.toList())
							: null;

					dto.setOtherExpenseDescriptions(otherDescriptions);
				}
				return dto;
			}).collect(Collectors.toList());

			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("Visits & Expenses");

			String[] headers = { "Tour Visit ID", "Salesperson", "Org Name", "Organization Address", "Visit Time",
					"Client Type", "Purpose", "Outcome", "Journey Type", "Zone Name", "Distance", "Total Distance",
					"Onward Route Cost", "Return Route Cost", "Visit Status", "Branch", "Travel Mode",
					"Total Distance KM", "Total Fix Route Cost", "Travel Expense", "Other Expense", "Total Expense",
					"Expense Status", "Approval Remark", "Payment Done By", "Payment Done At", "Expense Completed At",
					"Other Expense Description" };

			Row headerRow = sheet.createRow(0);
			for (int i = 0; i < headers.length; i++) {
				headerRow.createCell(i).setCellValue(headers[i]);
			}

			int rowNum = 1;
			for (VisitExpenseExcelDTO dto : dtoList) {
				Row row = sheet.createRow(rowNum++);

				row.createCell(0).setCellValue(dto.getTourVisitId());
				row.createCell(1).setCellValue(dto.getSalesperson());
				row.createCell(2).setCellValue(dto.getOrgName());
				row.createCell(3).setCellValue(dto.getOrganizationAddress());
				row.createCell(4).setCellValue(dto.getVisitTime() != null ? dto.getVisitTime().toString() : "NA");
				row.createCell(5).setCellValue(dto.getClientType());
				row.createCell(6).setCellValue(dto.getPurpose());
				row.createCell(7).setCellValue(dto.getOutcome());
				row.createCell(8).setCellValue(dto.getJourneyType());
				row.createCell(9).setCellValue(dto.getZoneName());
				row.createCell(10).setCellValue(dto.getDistance());
				row.createCell(11).setCellValue(dto.getTotalDistance());
				row.createCell(12).setCellValue(dto.getOnwardRouteCost());
				row.createCell(13).setCellValue(dto.getReturnRouteCost());
				row.createCell(14).setCellValue(dto.getVisitStatus());
				row.createCell(15).setCellValue(dto.getBranch());
				row.createCell(16).setCellValue(dto.getTravelMode());
				row.createCell(17).setCellValue(dto.getTotalDistanceKm());
				row.createCell(18).setCellValue(dto.getTotalFixRouteCost());
				row.createCell(19).setCellValue(dto.getTravelExpense());
				row.createCell(20).setCellValue(dto.getOtherExpense());
				row.createCell(21).setCellValue(dto.getTotalExpense());
				row.createCell(22).setCellValue(dto.getExpenseStatus());
				row.createCell(23).setCellValue(dto.getApprovalRemark());
				row.createCell(24).setCellValue(dto.getPaymentDoneBy());
				row.createCell(25)
						.setCellValue(dto.getPaymentDoneAt() != null ? dto.getPaymentDoneAt().toString() : "NA");
				row.createCell(26)
						.setCellValue(dto.getExpenseCreatedAt() != null ? dto.getExpenseCreatedAt().toString() : "NA");

				String otherDesc = dto.getOtherExpenseDescriptions() != null
						? String.join(", ", dto.getOtherExpenseDescriptions())
						: "NA";

				row.createCell(27).setCellValue(otherDesc);
			}

			for (int i = 0; i < headers.length; i++) {
				sheet.autoSizeColumn(i);
			}

			workbook.write(outputStream);
			workbook.close();

		} catch (Exception e) {
			throw new RuntimeException("Error generating Excel: " + e.getMessage());
		}
	}

	public ResponseEntity visitByDate(LocalDate date) {

		if (date == null) {
			return new ResponseEntity("Date parameter is required", HttpStatus.BAD_REQUEST.value(), null);
		}

		LocalDateTime startOfDay = date.atStartOfDay();
		LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

		List<DailyVisit> visits = dailyVisitRepository.getVisitsByDate(startOfDay, endOfDay);

		if (visits == null || visits.isEmpty()) {
			return new ResponseEntity("No visit found for the given date", HttpStatus.OK.value(),
					Collections.emptyList());
		}

		return new ResponseEntity("Visit by date fetch successful", HttpStatus.OK.value(), visits);
	}

	public ResponseEntity getAllVisitDates() {

		List<java.sql.Date> sqlDates = dailyVisitRepository.findAllDistinctVisitDates();

		if (sqlDates == null || sqlDates.isEmpty()) {
			return new ResponseEntity("No visit dates found", HttpStatus.OK.value(), Collections.emptyList());
		}

		List<LocalDate> visitDates = sqlDates.stream().map(java.sql.Date::toLocalDate).toList();

		return new ResponseEntity("Visit dates fetched successfully", HttpStatus.OK.value(), visitDates);
	}

}