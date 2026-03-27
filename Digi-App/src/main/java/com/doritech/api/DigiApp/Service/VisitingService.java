package com.doritech.api.DigiApp.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.DTO.VisitingBranchDTO;
import com.doritech.api.DigiApp.DTO.VisitingTaskDTO;
import com.doritech.api.DigiApp.Entity.EmployeeMasterEntity;
import com.doritech.api.DigiApp.Entity.TaskDetails;
import com.doritech.api.DigiApp.Entity.VisitingBranchEntity;
import com.doritech.api.DigiApp.Entity.VisitingTaskEntity;
import com.doritech.api.DigiApp.Repository.BranchMasterRepository;
import com.doritech.api.DigiApp.Repository.EmployeeMasterRepository;
import com.doritech.api.DigiApp.Repository.TaskDetailsRepository;
import com.doritech.api.DigiApp.Repository.TaskRepository;
import com.doritech.api.DigiApp.Repository.VisitingBranchRepository;
import com.doritech.api.DigiApp.Repository.VisitingTaskRepository;

import jakarta.servlet.http.HttpSession;

@Service
public class VisitingService {
	@Autowired
	private VisitingTaskRepository visitingTaskRepository;
	@Autowired
	private BranchMasterRepository branchMasterRepository;
	@Autowired
	private EmployeeMasterRepository employeeMasterRepository;
	@Autowired
	private VisitingBranchRepository visitingBranchRepository;
	@Autowired
	private TransportService transportService;
	@Autowired
	private TaskRepository taskRepository;
	@Autowired
	private TaskDetailsRepository taskDetailsRepository;

	@Value("${file.upload-dir}")
	private String uploadDir;

	public ResponseEntity<Object> saveVisitPlanningWithFiles(VisitingTaskDTO dto, List<MultipartFile> files,
			HttpSession session) {
		if (dto == null || dto.getBranches() == null || dto.getBranches().isEmpty()) {
			return ResponseEntity.badRequest().body("DTO or branch list cannot be null or empty.");
		}

		try {
			VisitingTaskEntity taskEntity = visitingTaskRepository.findByTaskNumber(dto.getTaskNumber())
					.orElseGet(VisitingTaskEntity::new);

			taskEntity.setTaskNumber(dto.getTaskNumber());
			taskEntity.setTaskName(dto.getTaskName());
			taskEntity.setAssignTo(dto.getAssignTo());
			taskEntity.setUserName(dto.getUserName());
			taskEntity.setAssignDate(dto.getAssignDate());
			taskEntity.setTaskAssignAt(dto.getTaskAssignAt());
			taskEntity.setTaskStatus("Pending");
			taskEntity.setTaskAssignBy(dto.getTaskAssignBy());
			taskEntity = visitingTaskRepository.save(taskEntity);

			String empId = (String) session.getAttribute("empId");

			for (int i = 0; i < dto.getBranches().size(); i++) {
				VisitingBranchDTO branchDTO = dto.getBranches().get(i);

				VisitingBranchEntity branch = visitingBranchRepository
						.findByTask_TaskNumberAndBranchCode(dto.getTaskNumber(), branchDTO.getBranchCode())
						.orElseGet(VisitingBranchEntity::new);

				branch.setStartLocation(branchDTO.getStartLocation());
				branch.setEndLocation(branchDTO.getEndLocation());
				branch.setModeOfTransport(branchDTO.getModeOfTransport());
				branch.setBranchName(branchDTO.getBranchName());
				branch.setBranchCode(branchDTO.getBranchCode());
				branch.setBranchAddress(branchDTO.getBranchAddress());
				branch.setZoneName(branchDTO.getZoneName());
				branch.setBranchStatus("Completed");
				branch.setComments(branchDTO.getComments());
				branch.setQuestions(branchDTO.getQuestions());
				branch.setBranchCreatedAt(new Date());
				branch.setBranchCreatedBy(empId);
				branch.setTask(taskEntity);

				if (branchDTO.getKm() != null) {
					double km = branchDTO.getKm();
					double price = transportService.getPriceByTransportName(branchDTO.getModeOfTransport());
					branch.setKm(km);
					branch.setTotalPrice(price * km);
				}

				if (files != null && files.size() > i && !files.get(i).isEmpty()) {
					MultipartFile file = files.get(i);

					// Use the injected path here
					Path uploadDirPath = Paths.get(uploadDir, "Completebranchfile");
					if (!Files.exists(uploadDirPath)) {
						Files.createDirectories(uploadDirPath);
					}

					String name = file.getOriginalFilename();
					int dot = name.lastIndexOf('.');
					String ext = dot > 0 ? name.substring(dot) : "";
					String unique = name.substring(0, dot) + "_" + UUID.randomUUID() + ext;
					Path dest = uploadDirPath.resolve(unique);
					file.transferTo(dest.toFile());

					String relativePath = Paths.get("Completebranchfile", unique).toString();
					branch.setFilePath(relativePath);
					branch.setFileName(name);
					branch.setFileType(file.getContentType());
				}

				visitingBranchRepository.save(branch);

				List<TaskDetails> detailList = taskDetailsRepository
						.findByVisit_TaskNumberAndBranchCode(dto.getTaskNumber(), branchDTO.getBranchCode());
				detailList.forEach(d -> d.setBranchStatus("Completed"));
				taskDetailsRepository.saveAll(detailList);
			}

			List<TaskDetails> allDetails = taskDetailsRepository.findByVisit_TaskNumber(dto.getTaskNumber());
			boolean allCompleted = allDetails.stream().allMatch(d -> "Completed".equalsIgnoreCase(d.getBranchStatus()));
			boolean anyCompleted = allDetails.stream().anyMatch(d -> "Completed".equalsIgnoreCase(d.getBranchStatus()));

			if (allCompleted) {
				taskRepository.findByTaskNumber(dto.getTaskNumber()).ifPresent(visit -> {
					visit.setTaskStatus("Completed");
					taskRepository.save(visit);
				});
				taskEntity.setTaskStatus("Completed");
			} else if (anyCompleted) {
				taskRepository.findByTaskNumber(dto.getTaskNumber()).ifPresent(visit -> {
					visit.setTaskStatus("In-Progress");
					taskRepository.save(visit);
				});
				taskEntity.setTaskStatus("In-Progress");
			}
			visitingTaskRepository.save(taskEntity);

			return ResponseEntity.ok("Branch saved. Task status updated if applicable.");

		} catch (IOException | RuntimeException ex) {
			HttpStatus st = HttpStatus.INTERNAL_SERVER_ERROR;
			return ResponseEntity.status(st).body("Error: " + ex.getMessage());
		}
	}

	public ResponseEntity<Object> getAllCompletedAndInProgressVisitingDetailsForEmployee(String empId,
			String taskStatus) {
		if (empId == null || empId.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Employee not logged in");
		}

		try {
			List<VisitingTaskEntity> tasks = visitingTaskRepository.findByAssignToAndTaskStatus(empId, taskStatus);
			List<VisitingTaskDTO> dtos = new ArrayList<>();

			for (VisitingTaskEntity task : tasks) {
				VisitingTaskDTO tDto = new VisitingTaskDTO();
				tDto.setId(task.getId());
				tDto.setTaskNumber(task.getTaskNumber());
				tDto.setTaskName(task.getTaskName());
				tDto.setAssignTo(task.getAssignTo());
				tDto.setUserName(task.getUserName());
				tDto.setAssignDate(task.getAssignDate());
				tDto.setTaskStatus(task.getTaskStatus());
				tDto.setTaskAssignAt(task.getTaskAssignAt());
				String assignById = task.getTaskAssignBy();
				EmployeeMasterEntity assignByEmp = employeeMasterRepository.findByEmpId(assignById);
				String assignByName = (assignByEmp != null) ? assignByEmp.getEmpName() : assignById;
				tDto.setTaskAssignBy(assignByName);
				tDto.setTaskUpdatedAt(task.getTaskUpdatedAt());

				List<VisitingBranchDTO> blist = new ArrayList<>();
				for (VisitingBranchEntity b : task.getBranches()) {
					if (!"Completed".equalsIgnoreCase(b.getBranchStatus())) {
						continue;
					}

					VisitingBranchDTO bDto = new VisitingBranchDTO();
					bDto.setId(b.getId());
					bDto.setStartLocation(b.getStartLocation());
					bDto.setEndLocation(b.getEndLocation());
					bDto.setModeOfTransport(b.getModeOfTransport());
					bDto.setKm(b.getKm());
					bDto.setTotalPrice(b.getTotalPrice());
					bDto.setBranchName(b.getBranchName());
					bDto.setBranchCode(b.getBranchCode());
					bDto.setBranchAddress(b.getBranchAddress());
					bDto.setZoneName(b.getZoneName());
					bDto.setBranchStatus(b.getBranchStatus());
					bDto.setComments(b.getComments());
					bDto.setQuestions(b.getQuestions());
					bDto.setBranchCreatedAt(b.getBranchCreatedAt());
					bDto.setBranchCreatedBy(b.getBranchCreatedBy());
					bDto.setBranchUpdateAt(b.getBranchUpdatedAt());
					bDto.setBranchUpdatedBy(b.getBranchUpdatedBy());
					bDto.setTaskId(task.getId());

					blist.add(bDto);
				}
				tDto.setBranches(blist);
				dtos.add(tDto);
			}

			return ResponseEntity.ok(dtos);

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Error occurred while fetching visiting details: " + e.getMessage());
		}
	}

	public ResponseEntity<Object> getAllCompletedAndInProgressVisitingDetailsForAdmin(String empId, String taskStatus) {
		Optional<EmployeeMasterEntity> optEmp = employeeMasterRepository.findById(empId);
		if (optEmp.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee not found.");
		}
		if (!"admin".equalsIgnoreCase(optEmp.get().getEmpRole())) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied. You are not an admin.");
		}

		if (!List.of("Completed", "In-Progress").contains(taskStatus)) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid task status.");
		}

		List<VisitingTaskEntity> tasks = visitingTaskRepository.findByTaskStatus(taskStatus);
		List<VisitingTaskDTO> dtos = new ArrayList<>();

		for (VisitingTaskEntity task : tasks) {
			boolean allBranchesCompleted = task.getBranches().stream()
					.allMatch(branch -> "Completed".equalsIgnoreCase(branch.getBranchStatus()));

			if (!allBranchesCompleted)
				continue;

			VisitingTaskDTO tDto = new VisitingTaskDTO();
			BeanUtils.copyProperties(task, tDto);

			List<VisitingBranchDTO> blist = new ArrayList<>();
			for (VisitingBranchEntity b : task.getBranches()) {
				VisitingBranchDTO bDto = new VisitingBranchDTO();
				BeanUtils.copyProperties(b, bDto);
				bDto.setTaskId(task.getId());

				if (b.getFilePath() != null) {
					try {
						byte[] arr = Files.readAllBytes(Path.of(b.getFilePath()));
						bDto.setFileData(Base64.getEncoder().encodeToString(arr));
					} catch (IOException ex) {
						bDto.setFileData("Error reading file: " + ex.getMessage());
					}
				}
				blist.add(bDto);
			}
			tDto.setBranches(blist);
			dtos.add(tDto);
		}

		return ResponseEntity.ok(dtos);
	}

	public ResponseEntity<Object> getTasksByRoleAndStatus(String empId, String taskStatus) {
		try {
			Optional<EmployeeMasterEntity> optEmp = employeeMasterRepository.findById(empId);
			if (optEmp.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee not found.");
			}

			if (!"admin".equalsIgnoreCase(optEmp.get().getEmpRole())) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied. You are not an admin.");
			}

			if (!List.of("Completed", "In-Progress").contains(taskStatus)) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid task status.");
			}

			List<VisitingTaskEntity> tasks = visitingTaskRepository.findByTaskStatus(taskStatus);
			List<VisitingTaskDTO> dtos = new ArrayList<>();

			for (VisitingTaskEntity task : tasks) {
				VisitingTaskDTO tDto = new VisitingTaskDTO();
				BeanUtils.copyProperties(task, tDto);
				dtos.add(tDto);
			}

			return ResponseEntity.ok(dtos);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Error fetching tasks: " + e.getMessage());
		}
	}

	public ResponseEntity<Object> getBranchesByTaskId(Long taskId) {
		try {
			Optional<VisitingTaskEntity> taskOpt = visitingTaskRepository.findById(taskId);
			if (taskOpt.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task not found.");
			}

			VisitingTaskEntity task = taskOpt.get();
			List<VisitingBranchDTO> branchDTOs = new ArrayList<>();

			for (VisitingBranchEntity branch : task.getBranches()) {
				VisitingBranchDTO branchDTO = new VisitingBranchDTO();
				BeanUtils.copyProperties(branch, branchDTO);
				branchDTO.setTaskId(task.getId());
				branchDTOs.add(branchDTO);
			}

			return ResponseEntity.ok(branchDTOs);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Error fetching branches: " + e.getMessage());
		}
	}

	public ResponseEntity<Object> getBranchImageByBranchId(Long branchId) {
		try {
			Optional<VisitingBranchEntity> branchOpt = visitingBranchRepository.findById(branchId);
			if (branchOpt.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Branch not found.");
			}
			VisitingBranchEntity branch = branchOpt.get();
			String dbFilePath = branch.getFilePath();

			if (dbFilePath != null && !dbFilePath.isEmpty()) {
				String fullPath = uploadDir + dbFilePath;
				Path path = Path.of(fullPath);
				if (!Files.exists(path)) {
					return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Image file does not exist.");
				}

				byte[] arr = Files.readAllBytes(path);
				String fileData = Base64.getEncoder().encodeToString(arr);

				return ResponseEntity.ok(Map.of("imageData", fileData, "fullPath", fullPath, "fileName",
						branch.getFileName(), "fileType", branch.getFileType(), "filePath", fullPath));
			}

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File path is missing for this branch.");
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Error reading file: " + e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Error fetching image: " + e.getMessage());
		}
	}

}
