package com.doritech.api.DigiApp.Controller;

import java.io.IOException;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.DTO.TaskDTO;
import com.doritech.api.DigiApp.Service.TaskService;

import jakarta.servlet.http.HttpSession;

@CrossOrigin(allowedHeaders = "*")
@RestController
public class TaskController {
	@Autowired
	private TaskService taskService;

	@PostMapping(value = "/saveVisitDetails", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
	public ResponseEntity<String> saveVisit(@RequestPart("visit") TaskDTO taskDTO,
			@RequestPart("files") List<MultipartFile> files, HttpSession session) throws IOException {
		return taskService.saveVisit(taskDTO, files, session);
	}

	@GetMapping("visit/{id}")
	public ResponseEntity<Object> getVisitById(@PathVariable Long id) {
		return taskService.getVisitById(id);
	}

	@GetMapping("/getAllVisit")
	public ResponseEntity<Object> getAllVisits() {
		return taskService.getAllVisits();
	}

	@DeleteMapping("deleteVisitById/{id}")
	public ResponseEntity<Object> deleteVisitById(@PathVariable Long id) {
		return taskService.deleteVisitById(id);
	}

	@PutMapping("updateVisitById/{id}")
	public ResponseEntity<Object> updateVisitById(@PathVariable Long id, @RequestBody TaskDTO taskDTO) {
		return taskService.updateVisitById(id, taskDTO);
	}

	@GetMapping("/getAssignByDateAndId")
	public ResponseEntity<Object> getAssignByDateAndId(HttpSession session,
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date assignDate) {
		return taskService.getVisitsByAssignDate(session, assignDate);
	}

	@GetMapping("getEmployeesWithRoleEmployee")
	public ResponseEntity<Object> getEmployeesWithRoleEmployee() {
		return taskService.getAllEmployeesWithRoleEmployee();
	}

	@GetMapping("getAssignTaskByEmpId")
	public ResponseEntity<Object> getAssignTaskByEmpId(HttpSession session) {
		return taskService.getVisitsBySessionUser(session);
	}

	@GetMapping("getBranchDetailsByName")
	public ResponseEntity<Object> getBranchDetailsByName(@RequestParam String branchName) {
		return taskService.getBranchDetailsByName(branchName);
	}
	@GetMapping("getPendingTasks")
	public ResponseEntity<Object> getPendingTasks(HttpSession session) {
		return taskService.getPendingTaskList(session);
	}

	@GetMapping("getBranchesByTaskId")
	public ResponseEntity<Object> getBranchesForTask(@RequestParam Long taskId) {
		return taskService.getBranchesByTaskId(taskId);
	}

	@GetMapping("getFileByBranchId")
	public ResponseEntity<Object> getBranchFile(@RequestParam Long branchId) {
		return taskService.getFileByBranchId(branchId);
	}

}
