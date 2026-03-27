package com.doritech.api.DigiApp.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.DTO.VisitingTaskDTO;
import com.doritech.api.DigiApp.Service.VisitingService;

import jakarta.servlet.http.HttpSession;

@RestController
@CrossOrigin(allowedHeaders = "*")
public class VisitingController {

	@Autowired
	private VisitingService visitingService;

	@PostMapping("/saveVisitPlanning")
	public ResponseEntity<Object> saveVisitPlanning(@RequestPart("dto") VisitingTaskDTO dto,
			@RequestPart("files") List<MultipartFile> files, HttpSession session) {
		return visitingService.saveVisitPlanningWithFiles(dto, files, session);
	}

	@GetMapping("getAllCompletedAndInProgressVisitingDetailsForEmployee")
	public ResponseEntity<Object> getAllCompletedAndInProgressVisitingDetailsForEmployee(HttpSession session,
			@RequestParam String taskStatus) {
		String empId = (String) session.getAttribute("empId");
		return visitingService.getAllCompletedAndInProgressVisitingDetailsForEmployee(empId, taskStatus);
	}

	@GetMapping("getAllCompletedAndInProgressVisitingDetailsForAdmin")
	public ResponseEntity<Object> getAllCompletedAndInProgressVisitingDetailsForAdmin(HttpSession session,
			@RequestParam String taskStatus) {

		String empId = (String) session.getAttribute("empId");
		return visitingService.getAllCompletedAndInProgressVisitingDetailsForAdmin(empId, taskStatus);
	}
	

    @GetMapping("getTasksByRoleAndStatus")
    public ResponseEntity<Object> getTasksByRoleAndStatus(HttpSession session, @RequestParam String taskStatus) {
    	String empId = (String) session.getAttribute("empId");
        return visitingService.getTasksByRoleAndStatus(empId, taskStatus);
    }

    @GetMapping("getCompletedBranchDetailsByTaskId")
    public ResponseEntity<Object> getBranchesByTaskId(@RequestParam Long taskId) {
        return visitingService.getBranchesByTaskId(taskId);
    }

    @GetMapping("getBranchImageByBranchId")
    public ResponseEntity<Object> getBranchImageByBranchId(@RequestParam Long branchId) {
        return visitingService.getBranchImageByBranchId(branchId);
    }
}
