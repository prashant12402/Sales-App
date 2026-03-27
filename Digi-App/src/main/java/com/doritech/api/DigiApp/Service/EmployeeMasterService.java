package com.doritech.api.DigiApp.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.Common.General;
import com.doritech.api.DigiApp.Common.Message;
import com.doritech.api.DigiApp.DTO.EmployeeAttendanceDTO;
import com.doritech.api.DigiApp.DTO.EmployeeMasterDTO;
import com.doritech.api.DigiApp.DTO.MenuMasterDTO;
import com.doritech.api.DigiApp.Entity.EmployeeAttendanceEntity;
import com.doritech.api.DigiApp.Entity.EmployeeMasterEntity;
import com.doritech.api.DigiApp.Entity.MailParamEntity;
import com.doritech.api.DigiApp.Entity.MenuAccessEntity;
import com.doritech.api.DigiApp.Entity.MenuMasterEntity;
import com.doritech.api.DigiApp.Entity.ParamEntity;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Repository.DailyVisitRepository;
import com.doritech.api.DigiApp.Repository.EmployeeAttendanceRepository;
import com.doritech.api.DigiApp.Repository.EmployeeMasterRepository;
import com.doritech.api.DigiApp.Repository.MailParamRepository;
import com.doritech.api.DigiApp.Repository.MenuAccessRepository;
import com.doritech.api.DigiApp.Repository.MenuMasterRepository;
import com.doritech.api.DigiApp.Repository.ParamRepository;

import io.micrometer.common.util.StringUtils;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;

@Service
public class EmployeeMasterService {
	private static final Logger logger = LoggerFactory.getLogger(EmployeeMasterService.class);
	@Autowired
	EmployeeMasterRepository empMasterRepo;
	@Autowired
	MenuAccessRepository menuAccessRepository;
	@Autowired
	MenuMasterRepository menuMasterRepository;
	@Autowired
	ParamService paramService;
	@Autowired
	ParamRepository paramRepository;
	@Autowired
	private EmployeeAttendanceRepository attendanceRepo;
	@Autowired
	private DailyVisitRepository dailyVisitRepository;
	@Autowired
	JavaMailSender mailSender;
	private static final Map<String, Integer> otpStorage = new ConcurrentHashMap<>();
	private static final Map<String, LocalDateTime> otpExpiry = new ConcurrentHashMap<>();

	@Autowired
	private MailParamRepository mailParamRepository;

	@Autowired
	private MailService mailService;
	@Autowired
	General general;
	Random random = new Random();

	public ResponseEntity employeeLogin(EmployeeMasterDTO employeeMasterDTO, HttpSession session) {
		ResponseEntity response = new ResponseEntity();

		try {
			// Check if email or password is empty
			if (employeeMasterDTO.getEmail() == null || employeeMasterDTO.getEmail().isEmpty()
					|| employeeMasterDTO.getPassword() == null || employeeMasterDTO.getPassword().isEmpty()) {

				response.setStatusCode(HttpStatus.BAD_REQUEST.value());
				response.setMessage("Email or Password should not be empty.");
				return response;
			}

			// Check if email exists
			EmployeeMasterEntity empByEmail = empMasterRepo.findByEmail(employeeMasterDTO.getEmail());
			if (empByEmail == null) {
				response.setStatusCode(HttpStatus.UNAUTHORIZED.value());
				response.setMessage("Email is incorrect.");
				return response;
			}

			// Check password
			EmployeeMasterEntity employee = empMasterRepo.getEmployeeMasterByEmailAndPass(employeeMasterDTO.getEmail(),
					employeeMasterDTO.getPassword());

			if (employee == null) {
				response.setStatusCode(HttpStatus.UNAUTHORIZED.value());
				response.setMessage("Password is incorrect.");
				return response;
			}

			// Check login flag AFTER successful credential match
			if ("0".equals(employee.getLoginFlag())) {
				response.setStatusCode(HttpStatus.UNAUTHORIZED.value());
				response.setMessage("Please change your password before logging in.");
				return response;
			}

			// Check employee status
			if (!"Active".equalsIgnoreCase(employee.getStatus())) {
				response.setStatusCode(HttpStatus.BAD_REQUEST.value());
				response.setMessage("You are not an active employee");
				return response;
			}

			// Set session attributes
			session.setAttribute("loggedInUser", employee.getEmpName());
			session.setAttribute("empId", employee.getEmpId());
			session.setAttribute("empRole", employee.getEmpRole());
			session.setAttribute("postalAddress", employee.getPostalAddress());
			session.setAttribute("baseAddress", employee.getBaseAddress());
			session.setAttribute("tenderImpId", employee.getTenderImpId());

			// Copy employee entity to DTO
			BeanUtils.copyProperties(employee, employeeMasterDTO);
			employeeMasterDTO.setPassword("");

			response.setPayload(employeeMasterDTO);
			response.setStatusCode(HttpStatus.OK.value());
			response.setMessage("Authentication Successful");
			return response;

		} catch (Exception e) {
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setMessage("Login failed: " + e.getLocalizedMessage());
			return response;
		}
	}

	public ResponseEntity updatePasswordByEmail(String email, String newPassword) {
		ResponseEntity response = new ResponseEntity();

		try {
			EmployeeMasterEntity employee = this.empMasterRepo.findByEmail(email);
			if (employee != null) {
				employee.setPassword(newPassword);
				employee.setLoginFlag("1");
				employee.setResetPasswordDate(LocalDate.now());
				this.empMasterRepo.save(employee);
				response.setPayload(true);
				response.setStatusCode(HttpStatus.OK.value());
				response.setMessage("Password updated successfully");
			} else {
				response.setPayload(false);
				response.setStatusCode(HttpStatus.NOT_FOUND.value());
				response.setMessage("Email ID is not present in database. Please try again");
			}
		} catch (Exception var5) {
			var5.printStackTrace();
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setMessage("Error in updating password. Please Try again !");
		}

		return response;
	}

	public ResponseEntity saveEmployeeDetails(EmployeeMasterDTO employeeMasterDTO) {
		ResponseEntity response = new ResponseEntity();

		try {
			List<Message> validationMessages = this.validations(employeeMasterDTO);

			if (!validationMessages.isEmpty()) {
				response.setMessage("Employee request is invalid.");
				response.setStatusCode(400);
				response.setPayload(validationMessages);
				return response;
			}

			Optional<EmployeeMasterEntity> existingEmployee = this.empMasterRepo.findById(employeeMasterDTO.getEmpId());
			EmployeeMasterEntity employee;

			if (!existingEmployee.isPresent()) {
				employee = new EmployeeMasterEntity();
				BeanUtils.copyProperties(employeeMasterDTO, employee, "attendanceRecords");
				employee.setEmpId(employeeMasterDTO.getEmpId());
				employee.setPassword(employeeMasterDTO.getMobile());
				employee.setStatus("Active");
				employee.setLoginFlag("0");

				this.empMasterRepo.save(employee);
				response.setPayload(employee);
				response.setMessage("New employee added successfully.");
				response.setStatusCode(200);
			} else {
				employee = existingEmployee.get();
				BeanUtils.copyProperties(employeeMasterDTO, employee, "attendanceRecords");

				this.empMasterRepo.save(employee);
				response.setPayload(employee);
				response.setMessage("Employee updated successfully.");
				response.setStatusCode(200);
			}

		} catch (Exception e) {
			response.setMessage("Employee can't be added to the database.");
			response.setStatusCode(500);
			response.setPayload(null);
		}

		return response;
	}

	public ResponseEntity updateEmployeeDetails(EmployeeMasterDTO employeeMasterDTO) {
		ResponseEntity response = new ResponseEntity();

		try {
			if (employeeMasterDTO.getEmpId() == null || employeeMasterDTO.getEmpId().trim().isEmpty()) {
				response.setMessage("Employee ID is missing.");
				response.setStatusCode(HttpStatus.BAD_REQUEST.value());
				return response;
			}

			Optional<EmployeeMasterEntity> optional = empMasterRepo.findById(employeeMasterDTO.getEmpId());
			if (!optional.isPresent()) {
				response.setMessage("Employee not found in the database.");
				response.setStatusCode(HttpStatus.NOT_FOUND.value());
				return response;
			}

			EmployeeMasterEntity employee = optional.get();
			BeanUtils.copyProperties(employeeMasterDTO, employee, "attendanceRecords", "password", "loginFlag",
					"status");
			empMasterRepo.save(employee);

			response.setMessage("Employee updated successfully.");
			response.setStatusCode(HttpStatus.OK.value());
			response.setPayload(employee);
		} catch (Exception e) {
			e.printStackTrace();
			response.setMessage("Error updating employee details.");
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		}

		return response;
	}

	public ResponseEntity getAllEmployees() {
		ResponseEntity response = new ResponseEntity();

		try {
			List<EmployeeMasterEntity> employees = this.empMasterRepo.findAll();
			List<EmployeeMasterDTO> employeeMasterDTOList = new ArrayList<>();
			Iterator var4 = employees.iterator();

			while (var4.hasNext()) {
				EmployeeMasterEntity employee = (EmployeeMasterEntity) var4.next();
				EmployeeMasterDTO employeeMasterDTO = new EmployeeMasterDTO();
				employee.setPassword("");
				BeanUtils.copyProperties(employee, employeeMasterDTO);
				employeeMasterDTOList.add(employeeMasterDTO);
			}

			response.setPayload(employeeMasterDTOList);
			response.setMessage("Employees retrieved successfully.");
			response.setStatusCode(HttpStatus.OK.value());
			logger.info("Employees retrieved successfully.");
		} catch (Exception var7) {
			logger.error("Error processing employee data", var7);
			response.setMessage("Employees can't be retrieved from the database");
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		}

		return response;
	}

	public ResponseEntity getMenuAssignedBasedOnEmpId(String empId) {
		ResponseEntity response = new ResponseEntity();

		try {
			List<MenuMasterDTO> menuMasterList = new ArrayList();
			String empRole = this.empMasterRepo.findByEmpId(empId).getEmpRole();
			if (general.checkNull(empRole) != null) {
				List<MenuAccessEntity> userRolesList = this.menuAccessRepository.findByRoleName(empRole);
				userRolesList.forEach((x) -> {
					MenuMasterEntity menuMaster = (MenuMasterEntity) this.menuMasterRepository.getById(x.getMenuId());
					MenuMasterDTO menuDto = new MenuMasterDTO();
					BeanUtils.copyProperties(menuMaster, menuDto);
					menuMasterList.add(menuDto);
				});
			}

			response.setPayload(menuMasterList);
			response.setStatusCode(HttpStatus.OK.value());
			response.setMessage("Menu Details based on user ID fetched successfully.");
		} catch (Exception var6) {
			var6.printStackTrace();
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
			response.setMessage("Failed to get Menu Details based on User ID: " + var6.getLocalizedMessage());
		}

		return response;
	}

	public ResponseEntity getMenuDetailsByRoleType(String empRole) throws Exception {
		ResponseEntity response = new ResponseEntity();

		try {
			HashMap<String, List<MenuMasterDTO>> roleAndMenu = new HashMap();
			if (general.checkNull(empRole) != null) {
				List<MenuAccessEntity> employeeRolesList = this.menuAccessRepository.findByRoleName(empRole);
				List<MenuMasterDTO> menuMasterList = new ArrayList();
				employeeRolesList.forEach((role) -> {
					MenuMasterEntity menuMaster = (MenuMasterEntity) this.menuMasterRepository
							.getById(role.getMenuId());
					MenuMasterDTO menuDto = new MenuMasterDTO();
					BeanUtils.copyProperties(menuMaster, menuDto);
					menuMasterList.add(menuDto);
				});
				roleAndMenu.put(empRole, menuMasterList);
				response.setPayload(roleAndMenu);
				response.setStatusCode(HttpStatus.OK.value());
				response.setMessage("User Type and Roles fetched successfully.");
			} else {
				response.setMessage("User Type not found: " + empRole);
				response.setStatusCode(HttpStatus.BAD_REQUEST);
			}
		} catch (Exception var6) {
			var6.printStackTrace();
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
			response.setMessage("User Role fetching failed: " + var6.getLocalizedMessage());
		}

		return response;
	}

	public List<Message> validations(EmployeeMasterDTO employeeMasterDTO) {
		List<Message> messageList = new ArrayList<>();

		if (StringUtils.isEmpty(employeeMasterDTO.getEmpRole())) {
			messageList.add(new Message("Employee Role", "Employee Role can't be null or empty"));
		}

		if (StringUtils.isEmpty(employeeMasterDTO.getEmpName())) {
			messageList.add(new Message("Employee Name", "Employee Name can't be null or empty"));
		}

		if (StringUtils.isEmpty(employeeMasterDTO.getEmpPan())) {
			messageList.add(new Message("PAN Number", "Employee PAN can't be null or empty"));
		}

		if (StringUtils.isEmpty(employeeMasterDTO.getAddress())) {
			messageList.add(new Message("Address", "Address can't be null or empty"));
		}

		if (StringUtils.isEmpty(employeeMasterDTO.getPin())) {
			messageList.add(new Message("Pin Code", "Pin Code can't be null or empty"));
		}

		if (StringUtils.isEmpty(employeeMasterDTO.getCountry())) {
			messageList.add(new Message("Country", "Country can't be null or empty"));
		}

		/*
		 * if (StringUtils.isEmpty(employeeMasterDTO.getBranch())) { messageList.add(new
		 * Message("Branch", "Branch can't be null or empty")); }
		 */

		Pattern emailPattern = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
		if (StringUtils.isEmpty(employeeMasterDTO.getEmail())
				|| !emailPattern.matcher(employeeMasterDTO.getEmail()).matches()) {
			messageList.add(new Message("Email ID", "Invalid Email ID"));
		}

		return messageList;
	}

	/*
	 * public ResponseEntity getEmployeeByGroupId(String groupId) { ResponseEntity
	 * response = new ResponseEntity();
	 * 
	 * try { List<EmployeeMasterDTO> responseList = new ArrayList<>();
	 * List<EmployeeMasterEntity> employeeMaster =
	 * this.empMasterRepo.findByGroupId(groupId); if (!employeeMaster.isEmpty()) {
	 * Iterator var5 = employeeMaster.iterator();
	 * 
	 * while (var5.hasNext()) { EmployeeMasterEntity entity = (EmployeeMasterEntity)
	 * var5.next(); EmployeeMasterDTO dto = new EmployeeMasterDTO();
	 * BeanUtils.copyProperties(entity, dto); dto.setEmpId(entity.getEmpId());
	 * responseList.add(dto); }
	 * 
	 * response.setPayload(responseList);
	 * response.setMessage("Employee Master data fetched successfully");
	 * response.setStatusCode(HttpStatus.OK.value());
	 * logger.info("Employee Master data fetched successfully.",
	 * responseList.size()); } else {
	 * response.setMessage("Employee Master data not found");
	 * response.setStatusCode(HttpStatus.NOT_FOUND.value());
	 * logger.warn("Employee Master data not found"); } } catch (Exception var8) {
	 * response.setMessage("Error fetching data");
	 * response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
	 * logger.error("Error fetching Employee Master data", var8); }
	 * 
	 * return response; }
	 */
	public ResponseEntity getEmployeeByEmpId(String empId) {
		ResponseEntity response = new ResponseEntity();

		try {
			Optional<EmployeeMasterEntity> optional = this.empMasterRepo.findById(empId);
			if (optional.isPresent()) {
				EmployeeMasterEntity employeeMaster = (EmployeeMasterEntity) optional.get();
				EmployeeMasterDTO dto = new EmployeeMasterDTO();
				BeanUtils.copyProperties(employeeMaster, dto);
				response.setPayload(dto);
				response.setMessage("Employee Master data fetched successfully");
				response.setStatusCode(HttpStatus.OK.value());
				logger.info("Employee Master data fetched successfully.", response);
			} else {
				response.setMessage("Employee Master data not found");
				response.setStatusCode(HttpStatus.NOT_FOUND.value());
				logger.warn("Employee Master data not found");
			}
		} catch (Exception var6) {
			response.setMessage("Error fetching data");
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			logger.error("Error fetching Employee Master data", var6);
		}

		return response;
	}

	public ResponseEntity getAllMenuDetailsBasedOnEmpId(String empId) throws Exception {
		ResponseEntity response = new ResponseEntity();

		try {
			if (empId != null) {
				String empRole = this.empMasterRepo.findByEmpId(empId).getEmpRole();
				List<MenuAccessEntity> menuAccessEntities = this.menuAccessRepository.findByRoleName(empRole);
				List<MenuMasterEntity> menuMaster = this.menuMasterRepository.findAll();
				List<MenuMasterEntity> responseList = new ArrayList();
				Iterator var7 = menuAccessEntities.iterator();

				while (var7.hasNext()) {
					MenuAccessEntity menu = (MenuAccessEntity) var7.next();
					Iterator var9 = menuMaster.iterator();

					while (var9.hasNext()) {
						MenuMasterEntity master = (MenuMasterEntity) var9.next();
						if (menu.getMenuId() == master.getId()) {
							responseList.add(master);
						}
					}
				}

				response.setPayload(responseList);
				response.setMessage("All menu details have been fetched");
				response.setStatusCode(HttpStatus.OK.value());
			} else {
				response.setStatusCode(HttpStatus.BAD_REQUEST.value());
				response.setMessage("Provided empId is not present in the database");
			}
		} catch (Exception var11) {
			var11.printStackTrace();
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setMessage("Error fetching all menu details");
		}

		return response;
	}

	public ResponseEntity changeUserPassword(String empId) throws Exception {
		ResponseEntity response = new ResponseEntity();

		try {
			EmployeeMasterEntity employee = this.empMasterRepo.findByEmpId(empId);
			if (employee != null) {
				if (!employee.getLoginFlag().equals("0")) {
					response.setMessage("");
				}
			} else {
				response.setMessage("Employee is not present in database.");
				response.setStatusCode(HttpStatus.NOT_FOUND.value());
			}
		} catch (Exception var4) {
			var4.printStackTrace();
			response.setMessage("Error is Setting Password");
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		}

		return response;
	}

	public ResponseEntity deleteEmployeeDetailsByEmpId(String empId) throws Exception {
		ResponseEntity response = new ResponseEntity();

		try {
			EmployeeMasterEntity employee = empMasterRepo.findByEmpId(empId);
			if (employee != null) {
				empMasterRepo.delete(employee);
				response.setMessage("Employee deleted successfully.");
				response.setStatusCode(HttpStatus.OK.value());
			} else {
				response.setMessage("Employee not found.");
				response.setStatusCode(HttpStatus.NOT_FOUND.value());
			}
		} catch (Exception var5) {
			var5.printStackTrace();
			response.setMessage("Error during deleting employee details");
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		}

		return response;
	}

	public String saveEmployeeMasterFile(MultipartFile file, HttpServletRequest request) {
		if (file.isEmpty()) {
			return "No file selected!";
		}

		try (InputStream inputStream = file.getInputStream(); Workbook workbook = new XSSFWorkbook(inputStream)) {
			Sheet sheet = workbook.getSheetAt(0);
			Iterator<Row> rowIterator = sheet.iterator();

			if (!rowIterator.hasNext()) {
				return "Excel sheet is empty!";
			}

			Map<String, Integer> headerMap = new HashMap<>();
			Row headerRow = rowIterator.next();
			for (Cell cell : headerRow) {
				headerMap.put(cell.getStringCellValue().trim().toLowerCase(), cell.getColumnIndex());
			}

			List<EmployeeMasterEntity> employeeMasterEntities = new ArrayList<>();

			while (rowIterator.hasNext()) {
				Row row = rowIterator.next();
				if (row.getRowNum() == 0)
					continue;

				EmployeeMasterEntity entity = new EmployeeMasterEntity();

				ParamEntity paramEntity = paramRepository.findByCode("EMPLOYEE_ID");
				String empId = paramService.getEmployeeDescpValue();
				paramService.updateEmployeeDescp2Value(paramEntity);
				entity.setEmpId(empId);

				entity.setAddress(getCellValue(row, headerMap, "address"));
				entity.setBranch(getCellValue(row, headerMap, "branch"));

				entity.setCountry(getCellValue(row, headerMap, "country"));
				entity.setEmail(getCellValue(row, headerMap, "email"));
				entity.setEmpName(getCellValue(row, headerMap, "emp_name"));
				entity.setEmpPan(getCellValue(row, headerMap, "emp_pan"));
				entity.setLoginFlag("1");
				entity.setPassword(getNumericOrStringCellValue(row, headerMap, "password"));
				entity.setEmpRole(getCellValue(row, headerMap, "emp_role"));
				entity.setMobile(getNumericOrStringCellValue(row, headerMap, "mobile"));
				entity.setPin(getNumericOrStringCellValue(row, headerMap, "pin"));
				entity.setPostalAddress(getCellValue(row, headerMap, "postal_address"));
				entity.setBaseAddress(getCellValue(row, headerMap, "home_address"));
				entity.setGrade(getCellValue(row, headerMap, "grade"));
				entity.setStatus("Active");

				employeeMasterEntities.add(entity);
			}

			empMasterRepo.saveAll(employeeMasterEntities);
			return "Employees data saved successfully!";

		} catch (IOException e) {
			return "Error reading file: " + e.getMessage();
		} catch (Exception e) {
			return "Failed to upload and save data: " + e.getMessage();
		}
	}

	private String getCellValue(Row row, Map<String, Integer> headerMap, String columnName) {
		Integer columnIndex = headerMap.get(columnName);
		if (columnIndex == null)
			return "";

		Cell cell = row.getCell(columnIndex);
		return (cell != null) ? cell.toString().trim() : "";
	}

	private String getNumericOrStringCellValue(Row row, Map<String, Integer> headerMap, String columnName) {
		Integer columnIndex = headerMap.get(columnName);
		if (columnIndex == null)
			return "";

		Cell cell = row.getCell(columnIndex);
		if (cell == null)
			return "";

		if (cell.getCellType() == CellType.STRING) {
			return cell.getStringCellValue().trim();
		} else if (cell.getCellType() == CellType.NUMERIC) {
			return String.valueOf((long) cell.getNumericCellValue());
		}
		return "";
	}

	public ResponseEntity sendOtp(String email) {
		ResponseEntity response = new ResponseEntity();

		if (email == null || email.isEmpty() || !isValidEmail(email)) {
			response.setMessage("Please provide a valid email address!");
			response.setStatusCode(HttpStatus.BAD_REQUEST.value());
			return response;
		}

		Boolean emailFlag = empMasterRepo.existsByEmail(email);

		if (emailFlag) {
			int otp = generateOtp();

			// Store OTP in memory
			otpStorage.put(email, otp);
			otpExpiry.put(email, LocalDateTime.now().plusMinutes(10));

			try {
				sendEmailForOtp(email, "Your OTP Code", createOtpEmailBody(otp));
				response.setStatusCode(HttpStatus.OK.value());
				response.setMessage("OTP sent successfully to your email.");
			} catch (Exception e) {
				response.setMessage("Failed to send email: " + e.getMessage());
				response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			}
		} else {
			response.setMessage("We couldn't find an account associated with that email.");
			response.setStatusCode(HttpStatus.NOT_FOUND.value());
		}

		return response;
	}

	public ResponseEntity verifyOtp(String email, int otp) {
		ResponseEntity response = new ResponseEntity();
		try {
			if (!otpStorage.containsKey(email)) {
				response.setMessage("OTP not found for this email. Please request a new one.");
				response.setStatusCode(404);
				response.setPayload(null);
				return response;
			}

			Integer storedOtp = otpStorage.get(email);
			LocalDateTime expiry = otpExpiry.get(email);

			if (expiry != null && expiry.isBefore(LocalDateTime.now())) {
				otpStorage.remove(email);
				otpExpiry.remove(email);
				response.setMessage("OTP expired. Please request a new OTP.");
				response.setStatusCode(400);
				response.setPayload(null);
				return response;
			}

			if (storedOtp != otp) {
				response.setMessage("Invalid OTP! Please try again.");
				response.setStatusCode(400);
				response.setPayload(null);
				return response;
			}

			// OTP verified successfully
			otpStorage.remove(email);
			otpExpiry.remove(email);

			response.setMessage("OTP verified successfully!");
			response.setStatusCode(200);
			response.setPayload(null);
			return response;

		} catch (Exception ex) {
			response.setMessage("Error verifying OTP: " + ex.getMessage());
			response.setStatusCode(500);
			response.setPayload(null);
			return response;
		}
	}

	private boolean isValidEmail(String email) {
		String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
		return email.matches(emailRegex);
	}

	private int generateOtp() {
		SecureRandom secureRandom = new SecureRandom();
		return 1000 + secureRandom.nextInt(9000);
	}

	private String createOtpEmailBody(int otp) {
		return "<html>" + "<body style='font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 20px;'>"
				+ "<table align='center' style='background-color: white; padding: 30px; border-radius: 8px; box-shadow: 0px 0px 15px rgba(0, 0, 0, 0.1);'>"
				+ "<tr><td style='text-align: center; padding-bottom: 20px;'>"
				+ "<h2 style='color: #4CAF50;'>Your One-Time Password (OTP)</h2>"
				+ "<p style='color: #555;'>Please use the following OTP to complete your verification process. The OTP is valid for the next 10 minutes.</p>"
				+ "</td></tr>"
				+ "<tr><td style='text-align: center; padding: 20px; background-color: #f1f1f1; border-radius: 6px;'>"
				+ "<h3 style='color: #333;'>Your OTP:</h3>"
				+ "<h1 style='color: #FF5722; font-size: 36px; font-weight: bold;'>" + otp + "</h1>"
				+ "<p style='color: #888;'>Please do not share this OTP with anyone.</p>" + "</td></tr>"
				+ "<tr><td style='text-align: center; padding-top: 15px;'>"
				+ "<p style='font-size: 12px; color: #888;'>If you did not request this OTP, please ignore this email or contact support.</p>"
				+ "</td></tr>" + "</table></body></html>";
	}

	@Async
	@Transactional
	public void sendEmailForOtp(String toEmail, String subject, String text) {
		MimeMessage message = mailSender.createMimeMessage();
		try {
			MimeMessageHelper helper = new MimeMessageHelper(message, true);
			helper.setTo(toEmail);
			helper.setSubject(subject);
			helper.setText(text, true);
			mailSender.send(message);
			System.out.println("Email sent successfully to: " + toEmail);
		} catch (MessagingException e) {
			System.out.println("Error sending email: " + e.getMessage());
		}
	}

	public ResponseEntity logoutEmployee(HttpSession session) {
		ResponseEntity response = new ResponseEntity();

		try {
			String empId = (String) session.getAttribute("empId");

			if (empId == null) {
				response.setStatusCode(HttpStatus.UNAUTHORIZED.value());
				response.setMessage("No active session found.");
				return response;
			}

			EmployeeMasterEntity employee = empMasterRepo.findByEmpId(empId);
			if (employee == null) {
				response.setStatusCode(HttpStatus.NOT_FOUND.value());
				response.setMessage("Employee not found.");
				return response;
			}

			session.invalidate();

			response.setStatusCode(HttpStatus.OK.value());
			response.setMessage("Logout successful.");
		} catch (Exception e) {
			logger.error("Error during logout", e);
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setMessage("Logout failed: " + e.getLocalizedMessage());
		}

		return response;
	}

	public ResponseEntity saveAttendance(EmployeeAttendanceDTO attendanceDTO) {
		ResponseEntity response = new ResponseEntity();
		try {
			Optional<EmployeeMasterEntity> employeeOpt = empMasterRepo.findById(attendanceDTO.getEmpId());
			if (!employeeOpt.isPresent()) {
				response.setMessage("Employee not found with id: " + attendanceDTO.getEmpId());
				response.setStatusCode(HttpStatus.BAD_REQUEST.value());
				return response;
			}
			EmployeeAttendanceEntity attendance = new EmployeeAttendanceEntity();
			attendance.setEmployee(employeeOpt.get());
			attendance.setAttendanceStatus(attendanceDTO.getAttendanceStatus());
			attendance.setAttendanceLocation(attendanceDTO.getAttendanceLocation());
			attendance.setAttendanceCreationAt(LocalDateTime.now());
			attendanceRepo.save(attendance);
			response.setPayload(attendance);
			response.setMessage("Attendance saved successfully.");
			response.setStatusCode(HttpStatus.OK.value());
		} catch (Exception e) {
			response.setMessage("Error saving attendance: " + e.getMessage());
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		}
		return response;
	}

	public ResponseEntity getAttendanceByEmpIdAndDate(String empId, LocalDate date) {
		ResponseEntity response = new ResponseEntity();
		try {
			if (empId == null || empId.trim().isEmpty()) {
				response.setMessage("Employee ID must not be null or empty.");
				response.setStatusCode(HttpStatus.BAD_REQUEST.value());
				return response;
			}

			if (date == null) {
				response.setMessage("Date must not be null.");
				response.setStatusCode(HttpStatus.BAD_REQUEST.value());
				return response;
			}

			Optional<EmployeeMasterEntity> employeeOpt = empMasterRepo.findById(empId);
			if (!employeeOpt.isPresent()) {
				response.setMessage("Employee not found with ID: " + empId);
				response.setStatusCode(HttpStatus.NOT_FOUND.value());
				return response;
			}

			LocalDateTime startOfDay = date.atStartOfDay();
			LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

			List<EmployeeAttendanceEntity> attendanceList = attendanceRepo
					.findByEmployee_EmpIdAndAttendanceCreationAtBetween(empId, startOfDay, endOfDay);

			if (attendanceList == null || attendanceList.isEmpty()) {
				response.setMessage("No attendance records found for the given date.");
				response.setStatusCode(HttpStatus.NOT_FOUND.value());
				return response;
			}
			List<EmployeeAttendanceDTO> dtoList = new ArrayList<>();
			for (EmployeeAttendanceEntity entity : attendanceList) {
				EmployeeAttendanceDTO dto = new EmployeeAttendanceDTO();
				dto.setEmpId(empId);
				dto.setAttendanceStatus(entity.getAttendanceStatus());
				dto.setAttendanceLocation(entity.getAttendanceLocation());
				dto.setAttendanceCreationAt(entity.getAttendanceCreationAt());
				dtoList.add(dto);
			}

			response.setMessage("Attendance records fetched successfully.");
			response.setStatusCode(HttpStatus.OK.value());
			response.setPayload(dtoList);

		} catch (Exception e) {
			e.printStackTrace();
			response.setMessage("Error fetching attendance records.");
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		}

		return response;
	}

	//@Scheduled(cron = "0 30 10 * * ?", zone = "Asia/Kolkata")
	public void scheduleMorningReport() {
		sendDailyAttendanceReport(LocalDate.now());
	}

	//@Scheduled(cron = "0 33 17 * * ?", zone = "Asia/Kolkata")
	public void scheduleEveningReport() {
		sendDailyAttendanceReportTill5PM(LocalDate.now());
	}

	public ResponseEntity sendDailyAttendanceReport(LocalDate date) {
		ResponseEntity response = new ResponseEntity();

		try {
			if (date == null) {
				date = LocalDate.now();
			}

			List<String> recipientEmails = mailParamRepository.findAll().stream().map(MailParamEntity::getEmail)
					.collect(Collectors.toList());

			if (recipientEmails.isEmpty()) {
				response.setMessage("No recipients found in MailParamEntity.");
				response.setStatusCode(404);
				return response;

			}

			LocalDateTime startOfDay = date.atStartOfDay();
			LocalDateTime cutoffTime = date.atTime(10, 0);

			List<EmployeeAttendanceEntity> attendanceList = attendanceRepo.findByAttendanceCreationAtBetween(startOfDay,
					cutoffTime);

			List<EmployeeMasterEntity> allEmployees = empMasterRepo.findByEmpRole("employee");

			List<EmployeeAttendanceEntity> excelList = new ArrayList<>();

			Set<String> presentEmployeeIds = attendanceList.stream().map(att -> att.getEmployee().getEmpId())
					.collect(Collectors.toSet());

			for (EmployeeMasterEntity emp : allEmployees) {
				EmployeeAttendanceEntity record = new EmployeeAttendanceEntity();
				record.setEmployee(emp);
				if (presentEmployeeIds.contains(emp.getEmpId())) {
					EmployeeAttendanceEntity att = attendanceList.stream()
							.filter(a -> a.getEmployee().getEmpId().equals(emp.getEmpId())).findFirst().orElse(null);
					record.setAttendanceStatus(att.getAttendanceStatus());
					record.setAttendanceCreationAt(att.getAttendanceCreationAt());
					record.setAttendanceLocation(att.getAttendanceLocation());
				} else {
					record.setAttendanceStatus("Absent");
					record.setAttendanceCreationAt(date.atTime(10, 0));
				}
				excelList.add(record);
			}

			// --- New Sorting Logic ---
			List<EmployeeAttendanceEntity> presentList = new ArrayList<>();
			List<EmployeeAttendanceEntity> absentList = new ArrayList<>();

			for (EmployeeAttendanceEntity att : excelList) {
				if ("Absent".equals(att.getAttendanceStatus())) {
					absentList.add(att);
				} else {
					presentList.add(att);
				}
			}

			excelList.clear();
			excelList.addAll(presentList);
			excelList.addAll(absentList);
			// ----------------------

			File excelFile = generateAttendanceExcel(date, excelList);
			String emailBody = "Please find attached the daily attendance report (till 10 AM) of Sales App";

			int successCount = 0;
			for (String email : recipientEmails) {
				try {
					mailService.sendAttendanceEmailWithAttachment(email, "Daily Attendance Report (till 10 AM) -"
							+ date.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy")), emailBody, excelFile);
					successCount++;
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}

			response.setMessage("Attendance report sent successfully.");
			response.setStatusCode(200);
			response.setPayload(
					"Emails sent: " + successCount + "/" + recipientEmails.size() + ", file: " + excelFile.getName());

		} catch (Exception e) {
			e.printStackTrace();
			response.setMessage("Error while sending attendance report.");
			response.setStatusCode(500);
			response.setPayload(e.getMessage());
		}

		return response;
	}

	private File generateAttendanceExcel(LocalDate date, List<EmployeeAttendanceEntity> attendanceList)
			throws IOException {
		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("Attendance Report");

		Row header = sheet.createRow(0);
		String[] columns = { "Employee Name", "Status", "Location", "Date & Time" };
		CellStyle headerStyle = workbook.createCellStyle();
		Font font = workbook.createFont();
		font.setBold(true);
		headerStyle.setFont(font);

		for (int i = 0; i < columns.length; i++) {
			Cell cell = header.createCell(i);
			cell.setCellValue(columns[i]);
			cell.setCellStyle(headerStyle);
		}

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm a");
		int rowNum = 1;

		for (EmployeeAttendanceEntity att : attendanceList) {
			Row row = sheet.createRow(rowNum++);
			row.createCell(0).setCellValue(att.getEmployee().getEmpName());
			row.createCell(1).setCellValue(att.getAttendanceStatus());
			row.createCell(2).setCellValue(att.getAttendanceLocation() == null ? "-" : att.getAttendanceLocation());
			row.createCell(3).setCellValue(
					att.getAttendanceCreationAt() != null ? att.getAttendanceCreationAt().format(formatter) : "-");
		}

		for (int i = 0; i < columns.length; i++) {
			sheet.autoSizeColumn(i);
		}

		String fileName = "Attendance_Report_" + date.format(DateTimeFormatter.ofPattern("ddMMyyyy")) + ".xlsx";
		File file = new File(System.getProperty("java.io.tmpdir"), fileName);

		try (FileOutputStream fos = new FileOutputStream(file)) {
			workbook.write(fos);
		}

		workbook.close();
		return file;
	}

	public ResponseEntity sendDailyAttendanceReportTill5PM(LocalDate date) {
		ResponseEntity response = new ResponseEntity();

		try {
			if (date == null) {
				date = LocalDate.now();
			}

			List<String> recipientEmails = mailParamRepository.findAll().stream().map(MailParamEntity::getEmail)
					.collect(Collectors.toList());

			if (recipientEmails.isEmpty()) {
				response.setMessage("No recipients found in MailParamEntity.");
				response.setStatusCode(404);
				return response;
			}

			LocalDateTime startOfDay = date.atStartOfDay();
			LocalDateTime cutoffTime = date.atTime(17, 0); // Check attendance till 5 PM

			List<EmployeeAttendanceEntity> attendanceList = attendanceRepo.findByAttendanceCreationAtBetween(startOfDay,
					cutoffTime);

			List<EmployeeMasterEntity> allEmployees = empMasterRepo.findByEmpRole("employee");

			List<EmployeeAttendanceEntity> excelList = new ArrayList<>();

			Set<String> presentEmployeeIds = new HashSet<>();
			for (EmployeeAttendanceEntity att : attendanceList) {
				presentEmployeeIds.add(att.getEmployee().getEmpId());
			}

			for (EmployeeMasterEntity emp : allEmployees) {
				EmployeeAttendanceEntity record = new EmployeeAttendanceEntity();
				record.setEmployee(emp);
				if (presentEmployeeIds.contains(emp.getEmpId())) {
					EmployeeAttendanceEntity att = null;
					for (EmployeeAttendanceEntity a : attendanceList) {
						if (a.getEmployee().getEmpId().equals(emp.getEmpId())) {
							att = a;
							break;
						}
					}
					record.setAttendanceStatus(att.getAttendanceStatus());
					record.setAttendanceCreationAt(att.getAttendanceCreationAt());
					record.setAttendanceLocation(att.getAttendanceLocation());
				} else {
					record.setAttendanceStatus("Absent");
					record.setAttendanceCreationAt(date.atTime(17, 0));
				}
				excelList.add(record);
			}

			List<EmployeeAttendanceEntity> presentList = new ArrayList<>();
			List<EmployeeAttendanceEntity> absentList = new ArrayList<>();
			for (EmployeeAttendanceEntity att : excelList) {
				if ("Absent".equals(att.getAttendanceStatus())) {
					absentList.add(att);
				} else {
					presentList.add(att);
				}
			}
			excelList.clear();
			excelList.addAll(presentList);
			excelList.addAll(absentList);

			File excelFile = generateAttendanceExcel(date, excelList);
			String emailBody = "Please find attached the daily attendance report (till 5 PM) of Sales App";

			int successCount = 0;
			for (String email : recipientEmails) {
				try {
					mailService.sendAttendanceEmailWithAttachment(email, "Daily Attendance Report (till 5 PM) - "
							+ date.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy")), emailBody, excelFile);
					successCount++;
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}

			response.setMessage("Attendance report sent successfully (till 5 PM).");
			response.setStatusCode(200);
			response.setPayload(
					"Emails sent: " + successCount + "/" + recipientEmails.size() + ", file: " + excelFile.getName());

		} catch (Exception e) {
			e.printStackTrace();
			response.setMessage("Error while sending attendance report (till 5 PM).");
			response.setStatusCode(500);
			response.setPayload(e.getMessage());
		}

		return response;
	}

	// Runs every day at 10:00 AM
	//@Scheduled(cron = "0 00 10 * * ?")
	public ResponseEntity updateLoginFlagIfOneMonthPassed() {

		try {
			List<EmployeeMasterEntity> employees = empMasterRepo.findByResetPasswordDateNotNull();
			LocalDate today = LocalDate.now();

			for (EmployeeMasterEntity emp : employees) {

				LocalDate resetDate = emp.getResetPasswordDate();

				if (resetDate != null) {
					LocalDate oneMonthLater = resetDate.plusMonths(1);

					if (!today.isBefore(oneMonthLater)) {
						emp.setLoginFlag("0");
						empMasterRepo.save(emp);
					}
				}
			}

			return new ResponseEntity("Login flag updated successfully", 200, null);

		} catch (Exception e) {

			return new ResponseEntity("Error occurred: " + e.getMessage(), 500, null);
		}
	}

}
