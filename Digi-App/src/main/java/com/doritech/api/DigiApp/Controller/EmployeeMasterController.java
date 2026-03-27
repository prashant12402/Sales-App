package com.doritech.api.DigiApp.Controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.DTO.EmployeeAttendanceDTO;
import com.doritech.api.DigiApp.DTO.EmployeeMasterDTO;
import com.doritech.api.DigiApp.Entity.ParamEntity;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Repository.ParamRepository;
import com.doritech.api.DigiApp.Service.EmployeeMasterService;
import com.doritech.api.DigiApp.Service.ParamService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@CrossOrigin(allowedHeaders = "*")
@RestController
@RequestMapping
@Tag(name = "Employee Master Controller", description = "There is all Employee related operation perform like Create, Update and Delete Employee. ")
public class EmployeeMasterController {
	@Autowired
	EmployeeMasterService employeeMasterService;
	@Autowired
	ParamService paramService;
	@Autowired
	ParamRepository paramRepository;

	@Operation(summary = "Get Profile from Session", description = "Returns the currently logged-in employee profile using session.")
	@GetMapping("/getProfile")
	@ResponseBody
	public ResponseEntity getProfile(HttpSession session) {
		EmployeeMasterDTO emp = (EmployeeMasterDTO) session.getAttribute("employee");
		if (emp != null) {
			return new ResponseEntity("success", "Profile fetched successfully", emp);
		} else {
			return new ResponseEntity("error", "Session expired or invalid", null);
		}
	}

	@Operation(summary = "Employee Login", description = "Here is employee login with email and password.")
	@PostMapping({ "employeeLogin" })
	@ResponseBody
	public ResponseEntity employeeLogin(@RequestBody EmployeeMasterDTO employeeMasterDTO, HttpSession session) {
		return this.employeeMasterService.employeeLogin(employeeMasterDTO, session);
	}

	@Operation(summary = "Update Password By Email ID", description = "Here is employee Update his password by his Email ID.")
	@PutMapping({ "updatePasswordByEmail" })
	@ResponseBody
	public ResponseEntity updatePasswordByEmail(@RequestParam("email") String email,
			@RequestParam("newPassword") String newPassword) {
		return this.employeeMasterService.updatePasswordByEmail(email, newPassword);
	}

	@Operation(summary = "Save Employee Details", description = "Here is save all the details of employee.")
	@PostMapping({ "saveEmployeeDetails" })
	@ResponseBody
	public ResponseEntity saveEmployeeDetails(@RequestBody EmployeeMasterDTO employeeMasterDTO) throws Exception {
		ParamEntity paramEntity = this.paramRepository.findByCode("EMPLOYEE_ID");
		employeeMasterDTO.setEmpId(this.paramService.getEmployeeDescpValue());
		this.paramService.updateEmployeeDescp2Value(paramEntity);
		return this.employeeMasterService.saveEmployeeDetails(employeeMasterDTO);
	}

	@Operation(summary = "Update Employee Details", description = "Here is update the details of an employee.")
	@PutMapping({ "updateEmployeeDetails" })
	@ResponseBody
	public ResponseEntity updateEmployeeDetails(@RequestBody EmployeeMasterDTO employeeMasterDTO) throws Exception {
		return this.employeeMasterService.updateEmployeeDetails(employeeMasterDTO);
	}

	@Operation(summary = "Get Menu Details by Role type", description = "Here is getting the details of menu access by the role type of Employee.")
	@PostMapping({ "getMenuDetailsByRoleType" })
	@ResponseBody
	public ResponseEntity getMenuDetailsByRoleType(@ModelAttribute @RequestBody String empRole) throws Exception {
		return this.employeeMasterService.getMenuDetailsByRoleType(empRole);
	}

	@Operation(summary = "Get All Employee", description = "Here is getting all the details of All employees")
	@GetMapping({ "getAllEmployees" })
	@ResponseBody
	public ResponseEntity getAllEmployees() throws Exception {
		return this.employeeMasterService.getAllEmployees();
	}

	@Operation(summary = "Get Menu Assigned Based on Employee ID", description = "Here is get menu assign details which is based on the employee ID.")
	@GetMapping({ "getMenuAssignedBasedOnEmpId" })
	@ResponseBody
	public ResponseEntity getMenuAssignedBasedOnEmpId(@RequestParam("empId") String empId) throws Exception {
		return this.employeeMasterService.getMenuAssignedBasedOnEmpId(empId);
	}

	/*
	 * @Operation(summary = "Get Employee By group ID", description =
	 * "Here is get Employee by it's group ID.")
	 * 
	 * @GetMapping({ "getEmployeeByGroupId" }) public ResponseEntity
	 * getEmployeeByGroupId(@RequestParam String groupId) { return
	 * this.employeeMasterService.getEmployeeByGroupId(groupId); }
	 */

	@Operation(summary = "Get Employee By Employee ID", description = "Here is get Employee Details baesd on the employee ID.")
	@GetMapping({ "getEmployeeByEmpId" })
	public ResponseEntity getEmployeeByEmpId(@RequestParam String empId) {
		return this.employeeMasterService.getEmployeeByEmpId(empId);
	}

	@Operation(summary = "Get All Menu Details by Role type", description = "Here is getting all the details of menu access based on the Employee ID.")
	@GetMapping({ "getAllMenuDetailsBasedOnEmpId" })
	@ResponseBody
	public ResponseEntity getAllMenuDetailsBasedOnEmpId(@RequestParam String empId) throws Exception {
		return this.employeeMasterService.getAllMenuDetailsBasedOnEmpId(empId);
	}

	@DeleteMapping("/deleteEmployeeDetailsByEmpId/{empId}")
	public ResponseEntity deleteEmployeeDetailsByEmpId(@PathVariable String empId) throws Exception {
		return employeeMasterService.deleteEmployeeDetailsByEmpId(empId);
	}

	@PostMapping(path = "saveEmployeeMasterFile", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
	public String saveEmployeeMasterFile(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
		return employeeMasterService.saveEmployeeMasterFile(file, request);
	}

	@PostMapping("/sendOTP")
	public ResponseEntity sendOTP(String email) {
		return employeeMasterService.sendOtp(email);
	}

	@PostMapping("verifyOtp")
	public ResponseEntity verifyOtp(@RequestParam String email, @RequestParam int otp) {
		ResponseEntity response = new ResponseEntity();
		try {
			return employeeMasterService.verifyOtp(email, otp);
		} catch (Exception e) {
			response.setMessage("Something went wrong while verifying OTP: " + e.getMessage());
			response.setStatusCode(500);
			response.setPayload(null);
			return response;
		}
	}

	@PostMapping("logout")
	public ResponseEntity employeeLogout(HttpSession session) {
		return employeeMasterService.logoutEmployee(session);
	}

	@PostMapping("saveAttendance")
	public ResponseEntity saveAttendance(@RequestBody EmployeeAttendanceDTO attendanceDTO) {
		return employeeMasterService.saveAttendance(attendanceDTO);
	}

	@GetMapping("getAttendanceByEmpIdAndDate")
	public ResponseEntity getAttendanceByEmpIdAndDate(@RequestParam(required = false) String empId,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return employeeMasterService.getAttendanceByEmpIdAndDate(empId, date);
	}

	/*
	 * @GetMapping("latestLocation/{empId}") public ResponseEntity
	 * getLatestLocation(@PathVariable String empId) { if (empId == null ||
	 * empId.trim().isEmpty()) { return new
	 * ResponseEntity("Employee ID must not be null or empty", 400, null); }
	 * 
	 * return employeeMasterService.getLatestAttendanceLocation(empId.trim()); }
	 */

	@GetMapping("sendReport")
	public ResponseEntity sendAttendanceReport(@RequestParam(required = false) String date) {
		ResponseEntity response = new ResponseEntity();
		try {
			LocalDate reportDate = (date == null || date.isEmpty()) ? LocalDate.now() : LocalDate.parse(date);
			response = employeeMasterService.sendDailyAttendanceReport(reportDate);
		} catch (Exception e) {
			response.setMessage("Failed to send attendance report.");
			response.setStatusCode(500);
			response.setPayload(e.getMessage());
			e.printStackTrace();
		}
		return response;
	}

	@GetMapping("/check-login-flag")
	public ResponseEntity checkLoginFlag() {

		try {
			return employeeMasterService.updateLoginFlagIfOneMonthPassed();

		} catch (Exception e) {

			return new ResponseEntity("Unexpected error in controller: " + e.getMessage(), 500, null);
		}
	}
}
