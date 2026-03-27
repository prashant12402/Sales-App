package com.doritech.api.DigiApp.Controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.DTO.BranchMasterDTO;
import com.doritech.api.DigiApp.Entity.ParamEntity;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Repository.BranchMasterRepository;
import com.doritech.api.DigiApp.Repository.ParamRepository;
import com.doritech.api.DigiApp.Service.BranchMasterService;
import com.doritech.api.DigiApp.Service.ParamService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@CrossOrigin(allowedHeaders = "*")
@RestController
@Tag(name = "Branch Master Controller", description = "There is all branch related operation perform like create, read, update and delete. ")
public class BranchMasterController {
	@Autowired
	private BranchMasterService branchMasterService;
	@Autowired
	private ParamService paramService;
	@Autowired
	private ParamRepository paramRepository;
	@Autowired
	private BranchMasterRepository branchMasterRepository;

	@Operation(summary = "Get Branches By Branch ID", description = "Here you can get Branch by it's ID.")
	@GetMapping({ "getBranchById/{branchCode}" })
	@ResponseBody
	public ResponseEntity getBranchById(@PathVariable String branchCode) {
		return this.branchMasterService.getBranchById(branchCode);
	}

	@Operation(method = "Add a Branch", summary = "Here you can add a Branch by filling his details.", description = "Here you can add a Branch by filling his details.")
	@PostMapping({ "addBranchMaster" })
	@ResponseBody
	public ResponseEntity addBranchMasterInformation(@RequestBody BranchMasterDTO branchMasterDTO) throws Exception {
		ParamEntity paramEntity = this.paramRepository.findByCode("BRANCH_ID");
		branchMasterDTO.setBranchCode(this.paramService.getBranchDescpValue());
		this.paramService.updateBranchDescp2Value(paramEntity);
		return this.branchMasterService.addBranchInformation(branchMasterDTO);
	}

	@Operation(method = "Get All Branches", summary = "Here you can get all Branches which is present in Database.", description = "Here you can get all Branches which is present in Database.")
	@GetMapping({ "getAllUniqueBankNames" })
	@ResponseBody
	public ResponseEntity getAllUniqueBankNames() {
		return this.branchMasterService.getAllUniqueBankNames();
	}

	@PostMapping("updateBranchMasterInformation")
	public ResponseEntity updateBranchMasterInformation(@RequestBody BranchMasterDTO branchMasterDTO) {
		return branchMasterService.updateBranchInformation(branchMasterDTO);
	}

	@DeleteMapping("deleteBranchByBranchID")
	public ResponseEntity deleteBranchInformation(@RequestParam String branchCode) {
		return branchMasterService.deleteBranchInformation(branchCode);
	}

	@PostMapping(value = "saveBranchMasterFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public void saveBranchMasterFile(@RequestPart("file") MultipartFile file, HttpServletResponse response)
			throws IOException {

		ResponseEntity serviceResponse = branchMasterService.saveBranchMasterFile(file);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.getWriter().write(String.format("{\"message\":\"%s\", \"statusCode\":%s}",
				serviceResponse.getMessage(), serviceResponse.getStatusCode()));
		response.getWriter().flush();
	}

	@GetMapping("getAllBranchName")
	public ResponseEntity getAllBranchName(HttpSession session) {
		String empId = (String) session.getAttribute("empId");
		if (empId == null) {
			return new ResponseEntity("Employee not logged in", 401, null);
		}
		return branchMasterService.getBranchesForEmployee(empId);
	}

	@GetMapping("getAllZoneByBranchName")
	public com.doritech.api.DigiApp.Entity.ResponseEntity getAllZoneByBranchName(@RequestParam String branchName,
			@RequestParam String empId) {
		try {
			return branchMasterService.getAllZoneByBranchName(branchName, empId);

		} catch (Exception e) {
			e.printStackTrace();
			return new com.doritech.api.DigiApp.Entity.ResponseEntity("Internal server error: " + e.getMessage(), 500,
					null);
		}
	}

	@PostMapping("getBranchAddressByNameAndZone")
	public ResponseEntity getBranchAddressByNameAndZone(@RequestParam String branchName,
			@RequestParam String zoneName) {
		return branchMasterService.getBranchAddressByNameAndZone(branchName, zoneName);
	}

	@GetMapping("getAllBranchByEmployeeId")
	public ResponseEntity getAllBranchByEmployeeId(@RequestParam String empId) {
		return branchMasterService.getBranchesForEmployee(empId);
	}

	@GetMapping("/getBranchCodeByBranchNameAndZoneName")
	public ResponseEntity getBranchCodeByBranchNameAndZoneName(@RequestParam String branchName,
			@RequestParam String zoneName) {
		return branchMasterService.getBranchCodeByBranchNameAndZoneName(branchName, zoneName);
	}

	@GetMapping("getAllBranches")
	public ResponseEntity getAllBranches(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String branchName) {
		return branchMasterService.getAllBranches(page, size, branchName);
	}
}
