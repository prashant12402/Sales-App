package com.doritech.api.DigiApp.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.DTO.GroupMasterDTO;
import com.doritech.api.DigiApp.Entity.ParamEntity;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Repository.ParamRepository;
import com.doritech.api.DigiApp.Service.GroupMasterService;
import com.doritech.api.DigiApp.Service.ParamService;

import jakarta.servlet.http.HttpSession;

@CrossOrigin(allowedHeaders = "*")
@RestController

public class GroupMasterController {
	@Autowired
	public GroupMasterService groupMasterService;
	@Autowired
	private ParamService paramService;
	@Autowired
	private ParamRepository paramRepository;

	/**
	 * @Author
	 */

	/**
	 * API TO GET GROUP MASTER BY GROUP ID
	 */
	@GetMapping("/getGroupById")
	@ResponseBody
	public ResponseEntity getGroupByGroupId(@RequestParam String groupId) throws Exception {
		return groupMasterService.getGroupByGroupId(groupId);
	}

	/**
	 * API TO GET ALL GROUP MASTER
	 */
	@GetMapping("getAllGroupMaster")
	@ResponseBody
	public ResponseEntity getAllGroupMaster() throws Exception {
		return groupMasterService.getAllGroupMaster();
	}

	/**
	 * API TO SAVE OR UPDATE GROUP MASTER
	 */
	@PostMapping("saveOrUpdateGroupMaster")
	@ResponseBody
	public ResponseEntity saveOrUpdateGroupMaster(@RequestBody GroupMasterDTO groupMasterDTO) throws Exception {
		ParamEntity paramEntity = paramRepository.findByCode("GROUP_ID");
		groupMasterDTO.setGroupId(paramService.getGroupDescpValue());
		paramService.updateGroupDescp2Value(paramEntity);
		return groupMasterService.saveOrUpdateGroupMaster(groupMasterDTO);
	}

	@PostMapping("/updateGroupMaster")
	@ResponseBody
	public ResponseEntity updateByGrpID(@RequestBody GroupMasterDTO groupMasterDTO) {
		return groupMasterService.updateByGrpID(groupMasterDTO);

	}

	@DeleteMapping("/deleteEmployeeDetailsByGroupId/{groupId}")
	public ResponseEntity deleteGroupDetailsByGrpID(@PathVariable String groupId) throws Exception {
		return groupMasterService.deleteGroupDetailsByGrpID(groupId);
	}

	@PostMapping("/saveGroupMasterFile")
	public String saveGroupMasterFile(@RequestParam("file") MultipartFile file) {
		return groupMasterService.saveGroupMasterFile(file);
	}

}
