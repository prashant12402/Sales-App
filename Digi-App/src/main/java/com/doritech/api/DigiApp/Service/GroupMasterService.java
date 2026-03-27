package com.doritech.api.DigiApp.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.Common.General;
import com.doritech.api.DigiApp.Common.Message;
import com.doritech.api.DigiApp.DTO.GroupMasterDTO;
import com.doritech.api.DigiApp.Entity.GroupMasterEntity;
import com.doritech.api.DigiApp.Entity.ParamEntity;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Repository.EmployeeMasterRepository;
import com.doritech.api.DigiApp.Repository.GroupMasterRepository;
import com.doritech.api.DigiApp.Repository.ParamRepository;

import jakarta.servlet.http.HttpSession;

@Service
public class GroupMasterService {
	@Autowired
	private GroupMasterRepository groupMasterRepo;

	@Autowired
	General general;
	@Autowired
	EmployeeMasterRepository employeeMasterRepository;

	@Autowired
	ParamRepository paramRepository;

	@Autowired
	ParamService paramService;

	public ResponseEntity saveOrUpdateGroupMaster(GroupMasterDTO groupMasterDTO) {
		ResponseEntity response = new ResponseEntity();
		try {

			List<Message> validationErrorList = validationList(groupMasterDTO);
			if (validationErrorList.isEmpty()) {
				Optional<GroupMasterEntity> existingGroup = Optional.empty(); // Your logic here to check if group
																				// exists
				String groupId = ""; // If needed

				if (!existingGroup.isPresent()) {
					GroupMasterEntity groupEntity = new GroupMasterEntity();

					// Set empId from session

					BeanUtils.copyProperties(groupMasterDTO, groupEntity);
					groupMasterRepo.save(groupEntity);

					response.setPayload(groupEntity);
					response.setMessage("Group Master saved successfully.");
					response.setStatusCode(HttpStatus.OK.value());
				} else {
					GroupMasterEntity group = existingGroup.get();
					BeanUtils.copyProperties(groupMasterDTO, group);
					groupMasterRepo.save(group);

					response.setPayload(group);
					response.setMessage("Group Master updated successfully.");
					response.setStatusCode(HttpStatus.OK.value());
				}
			} else {
				response.setMessage("Validation failed");
				response.setPayload(validationErrorList);
				response.setStatusCode(HttpStatus.BAD_REQUEST.value());
			}
		} catch (Exception e) {
			e.printStackTrace();
			response.setMessage("Group Master save failed: " + e.getLocalizedMessage());
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		}
		return response;
	}

	public ResponseEntity updateByGrpID(GroupMasterDTO groupMasterDTO) {

		ResponseEntity response = new ResponseEntity();

		GroupMasterEntity groupMaster = groupMasterRepo.findByGroupId(groupMasterDTO.getGroupId());

		if (groupMaster != null) {
			BeanUtils.copyProperties(groupMasterDTO, groupMaster);
			groupMasterRepo.save(groupMaster);

			response.setPayload(groupMaster);
			response.setMessage("Group Master updated successfully.");
			response.setStatusCode(HttpStatus.OK.value());
		} else {
			return saveOrUpdateGroupMaster(groupMasterDTO);
		}

		return response;
	}

	public ResponseEntity getGroupByGroupId(String groupId) {
		System.out.println("GroupMasterService:: getGroupByGroupId :: Request :: String -> " + groupId);

		ResponseEntity response = new ResponseEntity();
		try {
			GroupMasterEntity groupMaster = groupMasterRepo.findByGroupId(String.valueOf(groupId));

			if (groupMaster != null) {
				GroupMasterDTO groupMasterResponse = new GroupMasterDTO();

				groupMasterResponse.setGroupId(groupMaster.getGroupId());
				groupMasterResponse.setGroupName(general.checkNull(groupMaster.getGroupName()));
				groupMasterResponse.setGroupDescription(general.checkNull(groupMaster.getGroupDescription()));
				groupMasterResponse.setCreatedDate(groupMaster.getCreatedDate());

				// System.out.println(groupMasterResponse);

				System.out.println("GroupMasterService:: getGroupByGroupId :: Response :: GroupMasterEntity -> "
						+ groupMasterResponse);

				response.setPayload(groupMasterResponse);
				response.setMessage("Group details fetched ");
				response.setStatusCode(HttpStatus.OK.value());
			} else {
				response.setMessage("Group details not found");
				response.setStatusCode(HttpStatus.NOT_FOUND.value());
			}
		} catch (Exception e) {
			e.printStackTrace();
			response.setMessage("Group details fetch failed:-" + e.getLocalizedMessage());
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
		}
		return response;
	}

	/**
	 * GET ALL GROUP MASTER
	 */
	public ResponseEntity getAllGroupMaster() {
		ResponseEntity response = new ResponseEntity();
		try {
			List<GroupMasterEntity> groupList = groupMasterRepo.findAll();
			List<GroupMasterDTO> groupResponseList = new ArrayList<>();

			if (!groupList.isEmpty()) {
				for (GroupMasterEntity group : groupList) {
					GroupMasterDTO groupResponse = new GroupMasterDTO();
					groupResponse.setGroupId(group.getGroupId());
					groupResponse.setGroupName(general.checkNull(group.getGroupName()));
					groupResponse.setGroupDescription(general.checkNull(group.getGroupDescription()));
					groupResponse.setCreatedDate(group.getCreatedDate());

					groupResponseList.add(groupResponse);

				}
				System.out.println("GroupMasterService:: getAllGroupMaster :: Response :: List<GroupMasterDTO> -> "
						+ groupResponseList);

				response.setPayload(groupResponseList);
				response.setMessage("All Group details fetched ");
				response.setStatusCode(HttpStatus.OK.value());
			}

			else {
				response.setMessage("No record found for Groups");
				response.setStatusCode(HttpStatus.NOT_FOUND.value());
			}
		} catch (Exception e) {
			e.printStackTrace();
			response.setMessage("Group details fetch failed:-" + e.getLocalizedMessage());
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		}
		return response;
	}

	public List<Message> validationList(GroupMasterDTO groupMasterDTO) {

		List<Message> validateErrorMessages = new ArrayList<>();

		if (groupMasterDTO.getGroupName() == null || groupMasterDTO.getGroupName().isEmpty()) {
			validateErrorMessages.add(new Message("Group Name", "Group name can't be null"));
		}
		if (groupMasterDTO.getGroupDescription() == null || groupMasterDTO.getGroupDescription().isEmpty()) {
			validateErrorMessages.add(new Message("Group Description", "Group Description can't be null"));
		}

		return validateErrorMessages;
	}

	public ResponseEntity deleteGroupDetailsByGrpID(String groupId) throws Exception {
		ResponseEntity response = new ResponseEntity();

		try {
			GroupMasterEntity groupMaster = groupMasterRepo.findByGroupId(groupId);
			if (groupMaster != null) {
				groupMasterRepo.delete(groupMaster);
				response.setMessage("Group details delete successfully.");
				response.setStatusCode(HttpStatus.OK.value());
			} else {
				response.setMessage("Group not found.");
				response.setStatusCode(HttpStatus.NOT_FOUND);
			}
		} catch (Exception var5) {
			var5.printStackTrace();
			response.setMessage("Error during deleting Group details");
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		}

		return response;
	}

	public String saveGroupMasterFile(MultipartFile file) {
		try {
			if (file.isEmpty()) {
				return "No file selected!";
			}

			InputStream inputStream = file.getInputStream();
			try (Workbook workbook = new XSSFWorkbook(inputStream)) {
				Sheet sheet = workbook.getSheetAt(0);

				Iterator<Row> rowIterator = sheet.iterator();
				if (!rowIterator.hasNext()) {
					return "Excel sheet is empty!";
				}

				List<GroupMasterEntity> groupMasterEntities = new ArrayList<>();

				Map<String, Integer> headerMap = new HashMap<>();
				Row headerRow = rowIterator.next();
				for (Cell cell : headerRow) {
					headerMap.put(cell.getStringCellValue().trim().toLowerCase(), cell.getColumnIndex());
				}

				while (rowIterator.hasNext()) {
					Row row = rowIterator.next();
					if (row.getRowNum() == 0)
						continue;

					ParamEntity paramEntity = paramRepository.findByCode("GROUP_ID");
					String groupId = paramService.getGroupDescpValue();
					paramService.updateGroupDescp2Value(paramEntity);

					GroupMasterEntity entity = new GroupMasterEntity();
					entity.setGroupId(groupId);
					entity.setGroupDescription(getCellValue(row, headerMap, "group_description"));
					entity.setGroupName(getCellValue(row, headerMap, "group_name"));
					entity.setCreatedDate(new Date());

					groupMasterEntities.add(entity);
				}
				workbook.close();

				groupMasterRepo.saveAll(groupMasterEntities);
			}
			return "Group data saved successfully!";
		} catch (Exception e) {
			e.printStackTrace();
			return "Failed to upload and save data.";
		}
	}

	private String getCellValue(Row row, Map<String, Integer> headerMap, String columnName) {
		Integer columnIndex = headerMap.get(columnName);
		if (columnIndex == null)
			return "";

		Cell cell = row.getCell(columnIndex);
		return (cell != null) ? cell.toString().trim() : "";
	}

}