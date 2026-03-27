package com.doritech.api.DigiApp.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.DTO.TaskDTO;
import com.doritech.api.DigiApp.DTO.TaskDetailsDTO;
import com.doritech.api.DigiApp.Entity.BranchMasterEntity;
import com.doritech.api.DigiApp.Entity.EmployeeMasterEntity;
import com.doritech.api.DigiApp.Entity.TaskDetails;
import com.doritech.api.DigiApp.Entity.TaskEntity;
import com.doritech.api.DigiApp.Repository.BranchMasterRepository;
import com.doritech.api.DigiApp.Repository.EmployeeMasterRepository;
import com.doritech.api.DigiApp.Repository.TaskDetailsRepository;
import com.doritech.api.DigiApp.Repository.TaskRepository;
import com.doritech.api.DigiApp.util.Utils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Service
public class TaskService {

	@Autowired
	private TaskDetailsRepository taskDetailsRepository;

	@Autowired
	private TaskRepository taskRepository;
	@Autowired
	private BranchMasterRepository branchMasterRepository;
	@Autowired
	private Utils utils;
	@Autowired
	private EmployeeMasterRepository employeeMasterRepository;
	
	@Value("${file.upload-dir}")
	private String baseUploadDir;


	public ResponseEntity<String> saveVisit(TaskDTO taskDTO, List<MultipartFile> files, HttpSession session) {
		try {
			if (taskDTO == null) {
				return ResponseEntity.badRequest().body("Visit data is required.");
			}

			List<TaskDetailsDTO> taskDetailsList = taskDTO.getTaskDetails();
			if (taskDetailsList == null || taskDetailsList.isEmpty()) {
				return ResponseEntity.badRequest().body("Visit details are required.");
			}

			if (files == null || files.size() != taskDetailsList.size()) {
				return ResponseEntity.badRequest().body("Number of files must match number of branches.");
			}

			TaskEntity taskEntity = new TaskEntity();
			String taskNumber = utils.getTaskNo();

			taskEntity.setTaskNumber(taskNumber);
			taskEntity.setTaskName(taskDTO.getTaskName());
			taskEntity.setAssignTo(taskDTO.getAssignTo());
			taskEntity.setAssignDate(taskDTO.getAssignDate());
			taskEntity.setCreatedBy(String.valueOf(session.getAttribute("empId")));
			taskEntity.setTaskStatus("Pending");

			List<TaskDetails> detailsList = new ArrayList<>();

			for (int i = 0; i < taskDetailsList.size(); i++) {
				TaskDetailsDTO detailsDTO = taskDetailsList.get(i);
				MultipartFile file = files.get(i);

				if (detailsDTO.getBranchName() == null || detailsDTO.getBranchName().isBlank()) {
					return ResponseEntity.badRequest().body("Branch name is required for all visit details.");
				}

				TaskDetails taskDetails = new TaskDetails();
				taskDetails.setBranchName(detailsDTO.getBranchName());
				taskDetails.setBranchCode(detailsDTO.getBranchCode());
				taskDetails.setBranchAddress(detailsDTO.getBranchAddress());
				taskDetails.setZoneName(detailsDTO.getZoneName());
				taskDetails.setBranchStatus("Pending");
				taskDetails.setCreatedBy(String.valueOf(session.getAttribute("empId")));
				taskDetails.setVisit(taskEntity);
				taskDetails.setQuestions(detailsDTO.getQuestions());

				if (file != null && !file.isEmpty()) {
					Path folder = Paths.get(baseUploadDir, "assign_task_files");
					Files.createDirectories(folder);

					String originalFileName = file.getOriginalFilename();
					String fileType = file.getContentType();

					if (originalFileName == null || fileType == null) {
						return ResponseEntity.badRequest().body("Invalid file metadata for branch: " + detailsDTO.getBranchCode());
					}

					String extension = "";
					int dotIndex = originalFileName.lastIndexOf('.');
					if (dotIndex > 0 && dotIndex < originalFileName.length() - 1) {
						extension = originalFileName.substring(dotIndex);
						originalFileName = originalFileName.substring(0, dotIndex);
					}

					String newFileName = originalFileName + "_" + taskNumber + "_" + detailsDTO.getBranchCode() + extension;
					Path filePath = folder.resolve(newFileName);
					Files.write(filePath, file.getBytes());

					String relativePath = Paths.get("assign_task_files", newFileName).toString().replace("\\", "/");

					taskDetails.setFileName(newFileName);
					taskDetails.setFilePath(relativePath);
					taskDetails.setFileType(fileType);
				} else {
					return ResponseEntity.badRequest().body("File is required for branch: " + detailsDTO.getBranchCode());
				}

				detailsList.add(taskDetails);
			}

			taskEntity.setTaskDetails(detailsList);
			taskRepository.save(taskEntity);

			return ResponseEntity.ok("Visit and files saved successfully.");

		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("File upload error: " + e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while saving the visit: " + e.getMessage());
		}
	}

	public ResponseEntity<Object> getVisitById(Long id) {
		try {
			Optional<TaskEntity> taskEntityOptional = taskRepository.findById(id);

			if (taskEntityOptional.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Visit not found for ID: " + id);
			}

			TaskEntity taskEntity = taskEntityOptional.get();

			TaskDTO taskDTO = new TaskDTO();
			taskDTO.setId(taskEntity.getId());
			taskDTO.setTaskNumber(taskEntity.getTaskNumber());
			taskDTO.setTaskName(taskEntity.getTaskName());
			taskDTO.setAssignTo(taskEntity.getAssignTo());
			taskDTO.setAssignDate(taskEntity.getAssignDate());
			taskDTO.setTaskStatus(taskEntity.getTaskStatus());
			taskDTO.setCreatedBy(taskEntity.getCreatedBy());

			// Get employee name
			EmployeeMasterEntity employee = employeeMasterRepository.findById(taskEntity.getAssignTo()).orElse(null);
			if (employee != null) {
				taskDTO.setUserName(employee.getEmpName());
			}

			List<TaskDetailsDTO> detailsDTOList = new ArrayList<>();

			for (TaskDetails detail : taskEntity.getTaskDetails()) {
				TaskDetailsDTO dto = new TaskDetailsDTO();
				dto.setId(detail.getId());
				dto.setBranchName(detail.getBranchName());
				dto.setBranchCode(detail.getBranchCode());
				dto.setBranchAddress(detail.getBranchAddress());
				dto.setZoneName(detail.getZoneName());
				dto.setBranchStatus(detail.getBranchStatus());
				dto.setQuestions(detail.getQuestions()); // ✅ Set questions list
				dto.setCreatedBy(detail.getCreatedBy());
				dto.setCreatedAt(detail.getCreatedAt());
				dto.setUpdatedBy(detail.getUpdatedBy());
				dto.setUpdatedAt(detail.getUpdatedAt());
				dto.setFileName(detail.getFileName());
				dto.setFilePath(detail.getFilePath());
				dto.setFileType(detail.getFileType());
				dto.setVisitId(taskEntity.getId());

				// ✅ Handle file data encoding
				if (detail.getFilePath() != null && !detail.getFilePath().isEmpty()) {
					try {
						Path path = Paths.get(detail.getFilePath());
						byte[] fileBytes = Files.readAllBytes(path);
						String base64Data = Base64.getEncoder().encodeToString(fileBytes);
						dto.setFileData(base64Data);
					} catch (IOException | InvalidPathException e) {
						dto.setFileData("ERROR_READING_FILE: " + e.getMessage());
					}
				}

				detailsDTOList.add(dto);
			}

			taskDTO.setTaskDetails(detailsDTOList);
			return ResponseEntity.ok(taskDTO);

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An unexpected error occurred: " + e.getMessage());
		}
	}

	public ResponseEntity<Object> getAllVisits() {
		try {
			List<TaskEntity> taskEntities = taskRepository.findAll();

			if (taskEntities.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No visits found.");
			}

			List<TaskDTO> visitDTOList = new ArrayList<>();

			for (TaskEntity visitEntity : taskEntities) {
				TaskDTO taskDTO = new TaskDTO();
				taskDTO.setId(visitEntity.getId());
				taskDTO.setTaskNumber(visitEntity.getTaskNumber());
				taskDTO.setAssignDate(visitEntity.getAssignDate());
				taskDTO.setAssignTo(visitEntity.getAssignTo());
				taskDTO.setTaskName(visitEntity.getTaskName());
				taskDTO.setTaskStatus(visitEntity.getTaskStatus());
				taskDTO.setCreatedBy(visitEntity.getCreatedBy());

				// Get employee name
				EmployeeMasterEntity employee = employeeMasterRepository.findById(visitEntity.getAssignTo())
						.orElse(null);
				if (employee != null) {
					taskDTO.setUserName(employee.getEmpName());
				}

				List<TaskDetailsDTO> detailsDTOList = new ArrayList<>();

				for (TaskDetails detail : visitEntity.getTaskDetails()) {
					TaskDetailsDTO dto = new TaskDetailsDTO();
					dto.setId(detail.getId());
					dto.setBranchName(detail.getBranchName());
					dto.setBranchCode(detail.getBranchCode());
					dto.setBranchAddress(detail.getBranchAddress());
					dto.setZoneName(detail.getZoneName());
					dto.setBranchStatus(detail.getBranchStatus());
					dto.setQuestions(detail.getQuestions()); // ✅ Set questions list
					dto.setCreatedBy(detail.getCreatedBy());
					dto.setCreatedAt(detail.getCreatedAt());
					dto.setUpdatedBy(detail.getUpdatedBy());
					dto.setUpdatedAt(detail.getUpdatedAt());
					dto.setFileName(detail.getFileName());
					dto.setFilePath(detail.getFilePath());
					dto.setFileType(detail.getFileType());
					dto.setVisitId(visitEntity.getId());

					// ✅ Handle file data encoding
					if (detail.getFilePath() != null && !detail.getFilePath().isEmpty()) {
						try {
							Path path = Paths.get(detail.getFilePath());
							byte[] fileBytes = Files.readAllBytes(path);
							String base64Data = Base64.getEncoder().encodeToString(fileBytes);
							dto.setFileData(base64Data);
						} catch (IOException | InvalidPathException e) {
							dto.setFileData("ERROR_READING_FILE: " + e.getMessage());
						}
					}

					detailsDTOList.add(dto);
				}

				taskDTO.setTaskDetails(detailsDTOList);
				visitDTOList.add(taskDTO);
			}

			return ResponseEntity.ok(visitDTOList);

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An unexpected error occurred: " + e.getMessage());
		}
	}

	public ResponseEntity<Object> deleteVisitById(Long id) {
		try {
			Optional<TaskEntity> taskEntityOptional = taskRepository.findById(id);

			if (taskEntityOptional.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Visit not found for ID: " + id);
			}

			TaskEntity taskEntity = taskEntityOptional.get();

			// Delete associated files from filesystem
			for (TaskDetails detail : taskEntity.getTaskDetails()) {
				if (detail.getFilePath() != null && !detail.getFilePath().isEmpty()) {
					try {
						Path filePath = Paths.get(detail.getFilePath());
						Files.deleteIfExists(filePath);
					} catch (IOException e) {
						System.err.println("Error deleting file: " + detail.getFilePath() + " - " + e.getMessage());
					}
				}
			}

			taskRepository.deleteById(id);
			return ResponseEntity.ok("Visit deleted successfully for ID: " + id);

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while deleting the visit: " + e.getMessage());
		}
	}

	public ResponseEntity<Object> updateVisitById(Long id, TaskDTO taskDTO) {
		try {
			Optional<TaskEntity> optionalTask = taskRepository.findById(id);

			if (optionalTask.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Visit not found for ID: " + id);
			}

			TaskEntity taskEntity = optionalTask.get();

			// Update main visit fields
			if (taskDTO.getTaskNumber() != null) {
				taskEntity.setTaskNumber(taskDTO.getTaskNumber());
			}
			if (taskDTO.getTaskName() != null) {
				taskEntity.setTaskName(taskDTO.getTaskName());
			}
			if (taskDTO.getAssignTo() != null) {
				taskEntity.setAssignTo(taskDTO.getAssignTo());
			}
			if (taskDTO.getAssignDate() != null) {
				taskEntity.setAssignDate(taskDTO.getAssignDate());
			}
			if (taskDTO.getTaskStatus() != null) {
				taskEntity.setTaskStatus(taskDTO.getTaskStatus());
			}

			if (taskDTO.getTaskDetails() != null && !taskDTO.getTaskDetails().isEmpty()) {
				List<TaskDetails> updatedDetails = new ArrayList<>();

				for (TaskDetailsDTO dto : taskDTO.getTaskDetails()) {
					TaskDetails detail = new TaskDetails();

					if (dto.getId() != null) {
						Optional<TaskDetails> existingDetail = taskDetailsRepository.findById(dto.getId());
						detail = existingDetail.orElse(new TaskDetails());
					}

					detail.setBranchName(dto.getBranchName());
					detail.setBranchCode(dto.getBranchCode());
					detail.setBranchAddress(dto.getBranchAddress());
					detail.setZoneName(dto.getZoneName());
					detail.setBranchStatus(dto.getBranchStatus());
					detail.setQuestions(dto.getQuestions()); // ✅ Set questions list
					detail.setCreatedBy(dto.getCreatedBy());
					detail.setUpdatedBy(dto.getUpdatedBy());
					detail.setFileName(dto.getFileName());
					detail.setFilePath(dto.getFilePath());
					detail.setFileType(dto.getFileType());
					detail.setVisit(taskEntity);

					updatedDetails.add(detail);
				}

				taskEntity.setTaskDetails(updatedDetails);
			}

			taskRepository.save(taskEntity);

			return ResponseEntity.ok("Visit updated successfully for ID: " + id);

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while updating the visit: " + e.getMessage());
		}
	}

	public ResponseEntity<Object> getVisitsByAssignDate(HttpSession session, Date assignDate) {
	    if (assignDate == null) {
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Parameter 'assignDate' must not be null.");
	    }

	    try {
	        String empId = String.valueOf(session.getAttribute("empId"));
	        if (empId == null || empId.trim().isEmpty()) {
	            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No employee ID found in session.");
	        }

	        Calendar calStart = Calendar.getInstance();
	        calStart.setTime(assignDate);
	        calStart.set(Calendar.HOUR_OF_DAY, 0);
	        calStart.set(Calendar.MINUTE, 0);
	        calStart.set(Calendar.SECOND, 0);
	        calStart.set(Calendar.MILLISECOND, 0);

	        Calendar calEnd = Calendar.getInstance();
	        calEnd.setTime(assignDate);
	        calEnd.set(Calendar.HOUR_OF_DAY, 23);
	        calEnd.set(Calendar.MINUTE, 59);
	        calEnd.set(Calendar.SECOND, 59);
	        calEnd.set(Calendar.MILLISECOND, 999);

	        List<TaskEntity> tasks = taskRepository.findByAssignToAndAssignDateBetween(empId, calStart.getTime(),
	                calEnd.getTime());

	        if (tasks.isEmpty()) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                    .body("No visits found for the logged-in employee on the specified date.");
	        }

	        EmployeeMasterEntity employee = employeeMasterRepository.findById(empId).orElse(null);
	        String employeeName = (employee != null) ? employee.getEmpName() : null;

	        List<TaskDTO> taskDTOs = tasks.stream().filter(visit -> {
	            String status = visit.getTaskStatus();
	            return "pending".equalsIgnoreCase(status) || "In-progress".equalsIgnoreCase(status);
	        }).map(visit -> {
	            TaskDTO dto = new TaskDTO();
	            dto.setId(visit.getId());
	            dto.setTaskNumber(visit.getTaskNumber());
	            dto.setTaskName(visit.getTaskName());
	            dto.setAssignTo(visit.getAssignTo());
	            dto.setUserName(employeeName);
	            String createdByEmpId = visit.getCreatedBy();
	            String createdByName = null;
	            if (createdByEmpId != null) {
	                EmployeeMasterEntity creator = employeeMasterRepository.findById(createdByEmpId).orElse(null);
	                if (creator != null) {
	                    createdByName = creator.getEmpName();
	                }
	            }
	            dto.setCreatedBy(createdByName);
	            dto.setAssignDate(visit.getAssignDate());
	            dto.setTaskStatus(visit.getTaskStatus());
	            dto.setTaskCreatedAt(visit.getTaskCreatedAt());

	            List<TaskDetailsDTO> detailsDTOs = visit.getTaskDetails().stream()
	                    .filter(detail -> "Pending".equalsIgnoreCase(detail.getBranchStatus()))
	                    .map(this::mapToTaskDetailsDTO)
	                    .collect(Collectors.toList());

	            if (!detailsDTOs.isEmpty()) {
	                dto.setTaskDetails(detailsDTOs);
	                return dto;
	            } else {
	                return null;
	            }
	        }).filter(Objects::nonNull).collect(Collectors.toList());

	        if (taskDTOs.isEmpty()) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
	                    "No pending or in-progress visits with 'Pending' branch status found for the logged-in employee on the specified date.");
	        }

	        return ResponseEntity.ok(taskDTOs);

	    } catch (Exception e) {
	        e.printStackTrace();
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body("An unexpected error occurred while processing the request.");
	    }
	}

	private TaskDetailsDTO mapToTaskDetailsDTO(TaskDetails details) {
	    TaskDetailsDTO dto = new TaskDetailsDTO();
	    dto.setId(details.getId());
	    dto.setBranchName(details.getBranchName());
	    dto.setBranchCode(details.getBranchCode());
	    dto.setBranchAddress(details.getBranchAddress());
	    dto.setZoneName(details.getZoneName());
	    dto.setBranchStatus(details.getBranchStatus());
	    dto.setQuestions(details.getQuestions());
	    dto.setCreatedAt(details.getCreatedAt());
	    dto.setCreatedBy(details.getCreatedBy());
	    dto.setUpdatedAt(details.getUpdatedAt());
	    dto.setUpdatedBy(details.getUpdatedBy());
	    dto.setVisitId(details.getVisit() != null ? details.getVisit().getId() : null);
	    return dto;
	}

	public ResponseEntity<Object> getAllEmployeesWithRoleEmployee() {
		try {
			List<EmployeeMasterEntity> employees = employeeMasterRepository.findByEmpRole("employee");

			if (employees == null || employees.isEmpty()) {
				return new ResponseEntity<>("No employees found with role 'employee'", HttpStatus.NOT_FOUND);
			}

			return new ResponseEntity<>(employees, HttpStatus.OK);

		} catch (Exception e) {
			return new ResponseEntity<>("Error occurred: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	public ResponseEntity<Object> getVisitsBySessionUser(HttpSession session) {
		try {
			String empId = String.valueOf(session.getAttribute("empId"));
			if (empId == null || empId.trim().isEmpty()) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No employee ID found in session.");
			}

			List<TaskEntity> tasks = taskRepository.findByAssignTo(empId);

			if (tasks.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No visits found for the logged-in employee.");
			}

			EmployeeMasterEntity employee = employeeMasterRepository.findById(empId).orElse(null);
			String employeeName = (employee != null) ? employee.getEmpName() : null;

			List<TaskDTO> taskDTOs = tasks.stream().map(visit -> {
				TaskDTO dto = new TaskDTO();
				dto.setId(visit.getId());
				dto.setTaskNumber(visit.getTaskNumber());
				dto.setTaskName(visit.getTaskName());
				dto.setAssignTo(visit.getAssignTo());
				dto.setUserName(employeeName);
				dto.setAssignDate(visit.getAssignDate());
				dto.setTaskStatus(visit.getTaskStatus());
				dto.setCreatedBy(visit.getCreatedBy());

				List<TaskDetailsDTO> detailsDTOs = visit.getTaskDetails().stream().map(this::mapToTaskDetailsDTO)
						.collect(Collectors.toList());
				dto.setTaskDetails(detailsDTOs);

				return dto;
			}).collect(Collectors.toList());

			return ResponseEntity.ok(taskDTOs);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An unexpected error occurred while processing the request.");
		}
	}

	public ResponseEntity<Object> getBranchDetailsByName(String branchName) {
		if (!StringUtils.hasText(branchName)) {
			return new ResponseEntity<>("Branch name must not be empty", HttpStatus.BAD_REQUEST);
		}

		try {
			List<BranchMasterEntity> branchMasterEntities = branchMasterRepository.findByBranchName(branchName);

			if (branchMasterEntities.isEmpty()) {
				return new ResponseEntity<>("Branch not found", HttpStatus.NOT_FOUND);
			}

			return new ResponseEntity<>(branchMasterEntities, HttpStatus.OK);

		} catch (Exception e) {
			return new ResponseEntity<>("An error occurred while retrieving branch details: " + e.getMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}


	public ResponseEntity<Object> getPendingTaskList(HttpSession session) {
	    if (session == null || session.getAttribute("empId") == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
	    }

	    String empId = String.valueOf(session.getAttribute("empId"));
	    EmployeeMasterEntity employee = employeeMasterRepository.findById(empId).orElse(null);

	    if (employee == null || !"admin".equalsIgnoreCase(employee.getEmpRole())) {
	        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Forbidden: Admin access only");
	    }

	    List<TaskEntity> tasks = taskRepository.findByTaskStatusIgnoreCaseOrTaskStatusIgnoreCase("Pending", "In-Progress");

	    List<TaskDTO> dtos = tasks.stream().map(task -> {
	        TaskDTO dto = new TaskDTO();
	        dto.setId(task.getId());
	        dto.setTaskNumber(task.getTaskNumber());
	        dto.setTaskName(task.getTaskName());
	        dto.setAssignTo(task.getAssignTo());

	        EmployeeMasterEntity assignedEmp = employeeMasterRepository.findById(task.getAssignTo()).orElse(null);
	        dto.setUserName(assignedEmp != null ? assignedEmp.getEmpName() : "Unknown");
	        dto.setTaskStatus(task.getTaskStatus());
	        dto.setAssignDate(task.getAssignDate());
	        dto.setCreatedBy(task.getCreatedBy());

	        return dto; // No details or file info here
	    }).collect(Collectors.toList());

	    return ResponseEntity.ok(dtos);
	}

	public ResponseEntity<Object> getBranchesByTaskId(Long taskId) {
	    try {
	        Optional<TaskEntity> optional = taskRepository.findById(taskId);
	        if (optional.isEmpty()) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task not found.");
	        }

	        TaskEntity task = optional.get();

	        List<TaskDetailsDTO> branchDTOs = task.getTaskDetails().stream().map(detail -> {
	            TaskDetailsDTO dto = new TaskDetailsDTO();
	            dto.setId(detail.getId());
	            dto.setBranchName(detail.getBranchName());
	            dto.setBranchCode(detail.getBranchCode());
	            dto.setBranchAddress(detail.getBranchAddress());
	            dto.setZoneName(detail.getZoneName());
	            dto.setBranchStatus(detail.getBranchStatus());
	            dto.setQuestions(detail.getQuestions());
	            dto.setCreatedBy(detail.getCreatedBy());
	            dto.setCreatedAt(detail.getCreatedAt());
	            dto.setUpdatedAt(detail.getUpdatedAt());
	            return dto;
	        }).collect(Collectors.toList());

	        return ResponseEntity.ok(branchDTOs);
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + e.getMessage());
	    }
	}

	public ResponseEntity<Object> getFileByBranchId(Long branchId) {
	    Optional<TaskDetails> optional = taskDetailsRepository.findById(branchId);
	    if (optional.isEmpty()) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Branch not found.");
	    }

	    TaskDetails detail = optional.get();
	    String relativePath = detail.getFilePath();
	    String absolutePath = baseUploadDir + relativePath.replace("/", File.separator);

	    try {
	        Path path = Paths.get(absolutePath);
	        byte[] fileBytes = Files.readAllBytes(path);
	        String base64 = Base64.getEncoder().encodeToString(fileBytes);
	        long fileSize = Files.size(path);

	        Map<String, Object> fileInfo = new HashMap<>();
	        fileInfo.put("fileName", detail.getFileName());
	        fileInfo.put("fileType", detail.getFileType());
	        fileInfo.put("filePath", relativePath);
	        fileInfo.put("fileSize", fileSize);
	        fileInfo.put("fileData", base64);

	        return ResponseEntity.ok(fileInfo);
	    } catch (IOException e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body("Error reading file: " + e.getMessage());
	    }
	}

}