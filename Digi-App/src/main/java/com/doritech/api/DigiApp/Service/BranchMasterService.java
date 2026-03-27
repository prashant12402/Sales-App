package com.doritech.api.DigiApp.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.webjars.NotFoundException;

import com.doritech.api.DigiApp.Common.General;
import com.doritech.api.DigiApp.Common.Message;
import com.doritech.api.DigiApp.DTO.BranchMasterDTO;
import com.doritech.api.DigiApp.Entity.BranchMasterEntity;
import com.doritech.api.DigiApp.Entity.EmployeeMasterEntity;
import com.doritech.api.DigiApp.Entity.ParamEntity;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Repository.BranchMasterRepository;
import com.doritech.api.DigiApp.Repository.EmployeeMasterRepository;
import com.doritech.api.DigiApp.Repository.ParamRepository;

@Service
public class BranchMasterService {
	@Autowired
	private BranchMasterRepository branchMasterRepository;
	@Autowired
	private General general;

	@Autowired
	ParamService paramService;

	@Autowired
	ParamRepository paramRepository;
	@Autowired
	EmployeeMasterRepository employeeMasterRepository;

	public ResponseEntity addBranchInformation(BranchMasterDTO branchMasterDTO) {
		ResponseEntity response = new ResponseEntity();

		try {
			// Step 1: Validation of input
			List<Message> validationError = this.validation(branchMasterDTO);
			if (!validationError.isEmpty()) {
				response.setPayload(validationError);
				response.setStatusCode(HttpStatus.BAD_REQUEST.value());
				response.setMessage("Branch Master can't be added. Please fill correct Data");
				return response;
			}

			// Step 2: Duplicate check before saving
			String branchName = this.general.checkNull(branchMasterDTO.getBranchName());
			String zoneName = this.general.checkNull(branchMasterDTO.getZoneName());

			boolean exists = branchMasterRepository.existsByBranchNameAndZoneName(branchName, zoneName);

			if (exists) {
				response.setStatusCode(HttpStatus.CONFLICT.value());
				response.setMessage("Branch with the same name and zone already exists.");
				return response;
			}

			// Step 3: Map DTO to Entity
			BranchMasterEntity branchMasterEntity = new BranchMasterEntity();
			branchMasterEntity.setBranchCode(this.general.checkNull(branchMasterDTO.getBranchCode()));
			branchMasterEntity.setBranchName(branchName);
			branchMasterEntity.setOfficeBranch(this.general.checkNull(branchMasterDTO.getOfficeBranch()));

			String state = this.general.checkNull(branchMasterDTO.getState());
			String city = this.general.checkNull(branchMasterDTO.getCity());
			branchMasterEntity.setAddress(city.trim() + ", " + state.trim());
			branchMasterEntity.setCity(city);
			branchMasterEntity.setPin(this.general.checkNull(branchMasterDTO.getPin()));
			branchMasterEntity.setState(state);
			branchMasterEntity.setEmployeeName(this.general.checkNull(branchMasterDTO.getEmployeeName()));
			branchMasterEntity.setClientType(this.general.checkNull(branchMasterDTO.getClientType()));
			branchMasterEntity.setStatus(this.general.checkNull(branchMasterDTO.getStatus()));
			branchMasterEntity.setZoneName(zoneName);
			branchMasterEntity.setControllingOffice(this.general.checkNull(branchMasterDTO.getControllingOffice()));

			// Step 4: Save to DB
			this.branchMasterRepository.save(branchMasterEntity);

			response.setPayload(branchMasterEntity);
			response.setStatusCode(HttpStatus.OK.value());
			response.setMessage("Branch Master added successfully.");
		} catch (Exception e) {
			e.printStackTrace();
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setMessage("Branch Master can't be added in the database.");
		}

		return response;
	}

	public ResponseEntity getAllUniqueBankNames() {
		ResponseEntity response = new ResponseEntity();
		try {
			List<BranchMasterEntity> branchList = branchMasterRepository.findAll();

			if (!branchList.isEmpty()) {
				Set<String> uniqueBankNames = branchList.stream().map(BranchMasterEntity::getBranchName)
						.filter(Objects::nonNull).collect(Collectors.toSet());

				response.setPayload(uniqueBankNames);
				response.setStatusCode(HttpStatus.OK.value());
				response.setMessage("Unique bank names fetched successfully.");
			} else {
				response.setStatusCode(HttpStatus.NOT_FOUND.value());
				response.setMessage("No branch records found.");
			}
		} catch (Exception e) {
			e.printStackTrace();
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setMessage("Error retrieving bank names.");
		}
		return response;
	}

	public ResponseEntity getBranchById(String branchCode) {
		ResponseEntity response = new ResponseEntity();

		try {
			Optional<BranchMasterEntity> branchMasterEntityOptional = this.branchMasterRepository.findById(branchCode);
			if (branchMasterEntityOptional.isPresent()) {
				BranchMasterEntity branchMasterEntity = branchMasterEntityOptional.get();
				BranchMasterDTO branchMasterResponse = new BranchMasterDTO();

				branchMasterResponse.setBranchCode(branchMasterEntity.getBranchCode());
				branchMasterResponse.setBranchName(branchMasterEntity.getBranchName());
				branchMasterResponse.setOfficeBranch(branchMasterEntity.getOfficeBranch());
				branchMasterResponse.setCity(branchMasterEntity.getCity());
				branchMasterResponse.setPin(branchMasterEntity.getPin());
				branchMasterResponse.setState(branchMasterEntity.getState());
				branchMasterResponse.setEmployeeName(branchMasterEntity.getEmployeeName());
				branchMasterResponse.setClientType(branchMasterEntity.getClientType());
				branchMasterResponse.setStatus(branchMasterEntity.getStatus());
				branchMasterResponse.setZoneName(branchMasterEntity.getZoneName());
				branchMasterResponse.setControllingOffice(branchMasterEntity.getControllingOffice());

				response.setPayload(branchMasterResponse);
				response.setStatusCode(HttpStatus.OK.value());
				response.setMessage("Branch Information fetched successfully.");
			} else {
				response.setStatusCode(HttpStatus.BAD_REQUEST.value());
				response.setMessage("Branch Information cannot be retrieved");
			}

			return response;
		} catch (Exception e) {
			e.printStackTrace();
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setMessage("Branch Information cannot be retrieved");
			throw new RuntimeException("Failed to get branch information by ID.", e);
		}
	}

	public ResponseEntity updateBranchInformation(BranchMasterDTO branchMasterDTO) {
		ResponseEntity response = new ResponseEntity();

		try {
			BranchMasterEntity branchMasterEntity = branchMasterRepository.findById(branchMasterDTO.getBranchCode())
					.orElseThrow(() -> new NotFoundException(
							"Branch not found with ID: " + branchMasterDTO.getBranchCode()));

			String newBranchName = general.checkNull(branchMasterDTO.getBranchName());
			String newZoneName = general.checkNull(branchMasterDTO.getZoneName());
			String state = general.checkNull(branchMasterDTO.getState());
			String city = general.checkNull(branchMasterDTO.getCity());

			boolean duplicateExists = branchMasterRepository.existsByBranchNameAndZoneNameAndBranchCodeNot(
					newBranchName, newZoneName, branchMasterDTO.getBranchCode());

			if (duplicateExists) {
				response.setStatusCode(HttpStatus.CONFLICT.value());
				response.setMessage("Another branch with the same name and zone already exists.");
				return response;
			}

			branchMasterEntity.setBranchCode(general.checkNull(branchMasterDTO.getBranchCode()));
			branchMasterEntity.setBranchName(newBranchName);
			branchMasterEntity.setOfficeBranch(general.checkNull(branchMasterDTO.getOfficeBranch()));
			branchMasterEntity.setCity(city);
			branchMasterEntity.setState(state);
			branchMasterEntity.setAddress(city.trim() + ", " + state.trim());
			branchMasterEntity.setPin(general.checkNull(branchMasterDTO.getPin()));
			branchMasterEntity.setEmployeeName(general.checkNull(branchMasterDTO.getEmployeeName()));
			branchMasterEntity.setClientType(general.checkNull(branchMasterDTO.getClientType()));
			branchMasterEntity.setStatus(general.checkNull(branchMasterDTO.getStatus()));
			branchMasterEntity.setZoneName(newZoneName);
			branchMasterEntity.setControllingOffice(general.checkNull(branchMasterDTO.getControllingOffice()));

			BranchMasterEntity updatedEntity = branchMasterRepository.save(branchMasterEntity);

			response.setPayload(updatedEntity);
			response.setStatusCode(HttpStatus.OK.value());
			response.setMessage("Branch Master updated successfully.");
			return response;

		} catch (NotFoundException e) {
			e.printStackTrace();
			response.setStatusCode(HttpStatus.NOT_FOUND.value());
			response.setMessage("Branch not found for update.");
		} catch (Exception e) {
			e.printStackTrace();
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setMessage("Failed to update branch information.");
		}

		return response;
	}

	public ResponseEntity deleteBranchInformation(String branchCode) {
		ResponseEntity response = new ResponseEntity();
		try {
			BranchMasterEntity branchMasterEntity = (BranchMasterEntity) this.branchMasterRepository
					.findById(branchCode).orElseThrow(() -> {
						return new NotFoundException("Branch not found with ID: " + branchCode);
					});
			this.branchMasterRepository.delete(branchMasterEntity);
			response.setMessage("Branch delete Successful..");
			response.setStatusCode(HttpStatus.OK.value());
		} catch (NotFoundException var3) {
			var3.printStackTrace();
			throw new RuntimeException("Failed to delete branch information.", var3);
		}
		return response;
	}

	public List<Message> validation(BranchMasterDTO branchMasterDTO) {
		List<Message> validateError = new ArrayList<>();
		if (branchMasterDTO.getBranchCode() == null || branchMasterDTO.getBranchCode().isEmpty()) {
			validateError.add(new Message("OrganizationName", " Organization name cannot be null"));
		}

		if (branchMasterDTO.getBranchName() == null || branchMasterDTO.getBranchName().isEmpty()) {
			validateError.add(new Message("Controlling Office", " Controlling Office cannot be null"));
		}

		if (branchMasterDTO.getCity() == null || branchMasterDTO.getCity().isEmpty()) {
			validateError.add(new Message("city", "City cannot be null"));
		}

		if (branchMasterDTO.getPin() == null || branchMasterDTO.getPin().isEmpty()) {
			validateError.add(new Message("pin", " Pin cannot be null"));
		}

		if (branchMasterDTO.getState() == null || branchMasterDTO.getState().isEmpty()) {
			validateError.add(new Message("state", " State cannot be null"));
		}

		return validateError;
	}

	public ResponseEntity saveBranchMasterFile(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			return new ResponseEntity("No file selected or file is empty.", 400, null);
		}

		try (InputStream inputStream = file.getInputStream(); Workbook workbook = new XSSFWorkbook(inputStream)) {

			Sheet sheet = workbook.getSheetAt(0);
			Iterator<Row> rowIterator = sheet.iterator();

			if (!rowIterator.hasNext()) {
				return new ResponseEntity("Excel sheet is empty.", 400, null);
			}

			List<BranchMasterEntity> branchMasterEntities = new ArrayList<>();

			// Read headers
			Map<String, Integer> headerMap = new LinkedHashMap<>();
			Row headerRow = rowIterator.next();
			for (Cell cell : headerRow) {
				headerMap.put(cell.getStringCellValue().trim().toLowerCase(), cell.getColumnIndex());
			}

			// Fetch existing bank+zone combinations once for faster check
			Set<String> existingBankZone = branchMasterRepository.findAll().stream()
					.map(e -> (e.getBranchName() + "-" + e.getZoneName()).toLowerCase()).collect(Collectors.toSet());

			while (rowIterator.hasNext()) {
				Row row = rowIterator.next();
				if (isRowEffectivelyEmpty(row, headerMap))
					continue;

				String bankName = getCellValue(row, headerMap, "bankname");
				String zone = getCellValue(row, headerMap, "zonename");
				String key = (bankName + "-" + zone).toLowerCase();

				if (existingBankZone.contains(key))
					continue; // skip duplicates

				BranchMasterEntity entity = new BranchMasterEntity();
				ParamEntity paramEntity = paramRepository.findByCode("BRANCH_ID");
				String branchCode = paramService.getBranchDescpValue();
				paramService.updateBranchDescp2Value(paramEntity);
				entity.setBranchCode(branchCode);

				entity.setBranchName(bankName);
				entity.setZoneName(zone);
				entity.setCity(getCellValue(row, headerMap, "city"));
				entity.setState(getCellValue(row, headerMap, "state"));
				entity.setOfficeBranch(getCellValue(row, headerMap, "officebranch"));
				entity.setAddress(entity.getCity() + ", " + entity.getState());
				entity.setClientType(getCellValue(row, headerMap, "clienttype"));
				entity.setStatus(getCellValue(row, headerMap, "status"));
				entity.setEmployeeName(getCellValue(row, headerMap, "name"));
				entity.setPin(getNumericOrStringCellValue(row, headerMap, "pincode"));
				entity.setControllingOffice(getCellValue(row, headerMap, "controlling office"));

				branchMasterEntities.add(entity);
				existingBankZone.add(key); // add to set to avoid duplicates in same Excel file
			}

			if (!branchMasterEntities.isEmpty()) {
				branchMasterRepository.saveAll(branchMasterEntities);
			}

			return new ResponseEntity("Branch data saved successfully.", 200, null);

		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity("Failed to process the Excel file: " + e.getMessage(), 500, null);
		}
	}

	private String getCellValue(Row row, Map<String, Integer> headerMap, String columnName) {
		Integer columnIndex = headerMap.get(columnName.toLowerCase());
		if (columnIndex == null)
			return "";
		Cell cell = row.getCell(columnIndex);
		return (cell != null) ? cell.toString().trim() : "";
	}

	private String getNumericOrStringCellValue(Row row, Map<String, Integer> headerMap, String columnName) {
		Integer columnIndex = headerMap.get(columnName.toLowerCase());
		if (columnIndex == null)
			return "";
		Cell cell = row.getCell(columnIndex);
		if (cell == null)
			return "";
		if (cell.getCellType() == CellType.STRING)
			return cell.getStringCellValue().trim();
		if (cell.getCellType() == CellType.NUMERIC)
			return String.valueOf((long) cell.getNumericCellValue());
		return "";
	}

	private boolean isRowEffectivelyEmpty(Row row, Map<String, Integer> headerMap) {
		for (Integer index : headerMap.values()) {
			Cell cell = row.getCell(index);
			if (cell != null) {
				String value = cell.toString().trim();
				if (!value.isEmpty() && !value.equalsIgnoreCase("NIL")) {
					return false;
				}
			}
		}
		return true;
	}

	public ResponseEntity getBranchesForEmployee(String empId) {
		try {
			Optional<EmployeeMasterEntity> optionalEmployee = employeeMasterRepository.findById(empId);
			if (optionalEmployee.isEmpty()) {
				return new ResponseEntity("Employee not found", 404, null);
			}

			EmployeeMasterEntity employee = optionalEmployee.get();

			if (!"employee".equalsIgnoreCase(employee.getEmpRole())) {
				return new ResponseEntity("Access denied. Only employees allowed.", 403, null);
			}

			String empAddress = employee.getAddress();
			List<BranchMasterEntity> allBranches = branchMasterRepository.findAll();
			List<String> matchingBranches = new ArrayList<>();

			if ("CORPORATE".equalsIgnoreCase(empAddress.trim())) {
				for (BranchMasterEntity branch : allBranches) {
					String name = branch.getBranchName();
					if (name != null && !matchingBranches.contains(name)) {
						matchingBranches.add(name);
					}
				}
			} else {
				String[] parts = empAddress.split("[,\n]");
				List<String> keywords = new ArrayList<>();
				for (String part : parts) {
					String keyword = part.trim().toUpperCase();
					if (!keyword.isEmpty() && !keywords.contains(keyword)) {
						keywords.add(keyword);
					}
				}

				for (BranchMasterEntity branch : allBranches) {
					String officeBranch = branch.getOfficeBranch();
					if (officeBranch != null && keywords.contains(officeBranch.trim().toUpperCase())) {
						String name = branch.getBranchName();
						if (name != null && !matchingBranches.contains(name)) {
							matchingBranches.add(name);
						}
					}
				}
			}

			return new ResponseEntity("Branches fetched successfully.", 200, matchingBranches);
		} catch (Exception e) {
			return new ResponseEntity("An error occurred: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getAllZoneByBranchName(String branchName, String empId) {
		try {
			if (branchName == null || branchName.trim().isEmpty()) {
				return new ResponseEntity("Branch name is required", 400, null);
			}

			Optional<EmployeeMasterEntity> optionalEmployee = employeeMasterRepository.findById(empId);
			if (optionalEmployee.isEmpty()) {
				return new ResponseEntity("Employee not found", 404, null);
			}

			EmployeeMasterEntity employee = optionalEmployee.get();
			String empAddress = employee.getAddress();

			List<BranchMasterEntity> branches = branchMasterRepository.findByBranchName(branchName.trim());
			if (branches == null || branches.isEmpty()) {
				return new ResponseEntity("No branches found", 404, null);
			}

			List<String> zoneNames = new ArrayList<>();

			if ("CORPORATE".equalsIgnoreCase(empAddress.trim())) {
				for (BranchMasterEntity branch : branches) {
					if (branch.getZoneName() != null && !branch.getZoneName().trim().isEmpty()) {
						zoneNames.add(branch.getZoneName());
					}
				}
			} else {
				String[] locations = empAddress.split(",");
				Set<String> empLocations = new HashSet<>();
				for (String loc : locations) {
					if (!loc.trim().isEmpty()) {
						empLocations.add(loc.trim().toUpperCase());
					}
				}

				for (BranchMasterEntity branch : branches) {
					String officeBranch = branch.getOfficeBranch();
					if (officeBranch != null && empLocations.contains(officeBranch.trim().toUpperCase())) {
						if (branch.getZoneName() != null && !branch.getZoneName().trim().isEmpty()) {
							zoneNames.add(branch.getZoneName());
						}
					}
				}
			}

			List<String> uniqueZones = zoneNames.stream().distinct().collect(Collectors.toList());

			if (uniqueZones.isEmpty()) {
				return new ResponseEntity("No matching zones found", 204, null);
			}

			return new ResponseEntity("Zones fetched successfully", 200, uniqueZones);

		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity("Something went wrong: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getBranchDetailsByName(String branchName) {
		try {
			if (branchName == null || branchName.trim().isEmpty()) {
				return new ResponseEntity("Branch name cannot be null or empty", 400, null);
			}

			List<BranchMasterEntity> branchMasterEntities = branchMasterRepository.findByBranchName(branchName);

			if (branchMasterEntities == null || branchMasterEntities.isEmpty()) {
				return new ResponseEntity("No branches found with the given name", 404, null);
			}

			return new ResponseEntity("Branch details fetched successfully", 200, branchMasterEntities);

		} catch (Exception e) {
			return new ResponseEntity("An error occurred while fetching branch details: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity getBranchAddressByNameAndZone(String branchName, String zoneName) {
		try {
			if (branchName == null || branchName.trim().isEmpty() || zoneName == null || zoneName.trim().isEmpty()) {
				return new ResponseEntity("Branch name and zone name cannot be null or empty", 400, null);
			}

			List<BranchMasterEntity> branches = branchMasterRepository.findByBranchName(branchName.trim());

			if (branches == null || branches.isEmpty()) {
				return new ResponseEntity("No branches found with the given name", 404, null);
			}

			String address = null;
			for (BranchMasterEntity branch : branches) {
				if (branch.getZoneName() != null && branch.getZoneName().equalsIgnoreCase(zoneName.trim())
						&& branch.getAddress() != null && !branch.getAddress().trim().isEmpty()) {

					address = branch.getAddress().trim();
					break;
				}
			}

			if (address == null) {
				return new ResponseEntity("No address found for the given branch and zone", 404, null);
			}

			return new ResponseEntity("Address fetched successfully", 200, address);

		} catch (Exception e) {
			return new ResponseEntity("An error occurred while fetching address: " + e.getMessage(), 500, null);
		}
	}

	public com.doritech.api.DigiApp.Entity.ResponseEntity getBranchCodeByBranchNameAndZoneName(String branchName,
			String zoneName) {
		com.doritech.api.DigiApp.Entity.ResponseEntity response = new com.doritech.api.DigiApp.Entity.ResponseEntity();

		try {
			String branchCode = branchMasterRepository.findBranchCodeByBranchNameAndZoneName(branchName, zoneName);

			if (branchCode != null && !branchCode.isEmpty()) {
				response.setStatusCode(HttpStatus.OK.value());
				response.setMessage("Branch code fetched successfully.");
				response.setPayload(branchCode);
			} else {
				response.setStatusCode(HttpStatus.NOT_FOUND.value());
				response.setMessage("Branch code not found for the given branch name and zone name.");
				response.setPayload(null);
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setMessage("An error occurred while fetching branch code: " + e.getMessage());
			response.setPayload(null);
		}

		return response;
	}

	public ResponseEntity getAllBranches(int page, int size, String branchName) {
		ResponseEntity response = new ResponseEntity();
		try {
			Pageable pageable = PageRequest.of(page, size, Sort.by("branchName").ascending());
			Page<BranchMasterEntity> entityPage;

			if (branchName != null && !branchName.trim().isEmpty()) {
				entityPage = branchMasterRepository.findByBranchNameContainingIgnoreCase(branchName, pageable);
			} else {
				entityPage = branchMasterRepository.findAll(pageable);
			}

			Page<BranchMasterDTO> dtoPage = entityPage.map(this::convertToDTO);

			response.setPayload(dtoPage);
			response.setMessage("Branch Details Found Successfully!");
			response.setStatusCode(HttpStatus.OK.value());
		} catch (Exception e) {
			e.printStackTrace();
			response.setPayload(null);
			response.setMessage("Error: " + e.getMessage());
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		}
		return response;
	}

	private BranchMasterDTO convertToDTO(BranchMasterEntity entity) {
		BranchMasterDTO dto = new BranchMasterDTO();
		dto.setBranchCode(entity.getBranchCode());
		dto.setBranchName(entity.getBranchName());
		dto.setOfficeBranch(entity.getOfficeBranch());
		dto.setAddress(entity.getAddress());
		dto.setCity(entity.getCity());
		dto.setPin(entity.getPin());
		dto.setState(entity.getState());
		dto.setEmployeeName(entity.getEmployeeName());
		dto.setClientType(entity.getClientType());
		dto.setStatus(entity.getStatus());
		dto.setZoneName(entity.getZoneName());
		dto.setControllingOffice(entity.getControllingOffice());
		return dto;
	}

}
