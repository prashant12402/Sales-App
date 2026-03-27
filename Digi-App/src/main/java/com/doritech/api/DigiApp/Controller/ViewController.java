package com.doritech.api.DigiApp.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import com.doritech.api.DigiApp.DTO.EmployeeMasterDTO;
import com.doritech.api.DigiApp.Entity.ParamEntity;
import com.doritech.api.DigiApp.Repository.BranchMasterRepository;
import com.doritech.api.DigiApp.Repository.EmployeeMasterRepository;
import com.doritech.api.DigiApp.Repository.GroupMasterRepository;
import com.doritech.api.DigiApp.Repository.ParamRepository;
import com.doritech.api.DigiApp.Repository.TaskRepository;
import com.doritech.api.DigiApp.Repository.TransportRepository;
import com.doritech.api.DigiApp.Service.EmployeeMasterService;
import com.doritech.api.DigiApp.Service.MenuAccessService;
import com.doritech.api.DigiApp.Service.MenuMasterService;
import com.doritech.api.DigiApp.Service.ParamService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ViewController {
	@Autowired
	EmployeeMasterService employeeService;
	@Autowired
	EmployeeMasterRepository employeeMasterRepository;
	@Autowired
	ParamRepository paramRepository;
	@Autowired
	ParamService paramService;
	@Autowired
	MenuAccessService menuAccessService;
	@Autowired
	MenuMasterService menuMasterService;
	@Autowired
	EmployeeMasterService empService;
	@Autowired
	BranchMasterRepository branchMasterRepository;
	@Autowired
	GroupMasterRepository groupmasterRepository;
	@Autowired
	TransportRepository transportRepository;

	@GetMapping({ "/welcome" })
	public String welcome(Model model, HttpSession session) throws Exception {
		String loggedInUser = (String) session.getAttribute("loggedInUser");
		String loggedInUserEmpId = (String) session.getAttribute("empId");
		System.out.println(loggedInUserEmpId);
		if (loggedInUser != null && loggedInUserEmpId != null) {
			model.addAttribute("loggedInUser", loggedInUser);
			model.addAttribute("empId", loggedInUserEmpId);
			model.addAttribute("menuList", this.employeeService.getAllMenuDetailsBasedOnEmpId(loggedInUserEmpId));
			System.out.println(
					"EmpId is :" + this.employeeService.getAllMenuDetailsBasedOnEmpId(loggedInUserEmpId).toString());
			model.addAttribute("paramData", this.paramService.getParamByCodeAndSerial());
			model.addAttribute("paramClient", this.paramService.getParamForClientByCodeAndSerial());
		}

		return "purchaseDashboard";
	}

	@GetMapping({ "/menuAccessScreen" })
	public String roleMasterScreen(Model model) throws Exception {
		model.addAttribute("rolesList", this.menuAccessService.getAllRoles());
		model.addAttribute("employeeMaster", this.employeeService.getAllEmployees());
		model.addAttribute("menuList", this.menuMasterService.getAllMenuDetails());
		return "roleMaster";
	}

	@GetMapping({ "/employeeMasterScreen" })
	public String employeeMasterScreen(Model model, @ModelAttribute EmployeeMasterDTO employeeMasterDTO)
			throws Exception {
		ParamEntity param = this.paramRepository.findByCode("EMPLOYEE_ID");
		model.addAttribute("employeeList", this.employeeMasterRepository.findAll());
		model.addAttribute("employeeMaster", this.empService.getAllEmployees());
		model.addAttribute("empId", param.getDescp1() + param.getDescp2());
		// model.addAttribute("groupList", this.groupMasterRepository.findAll());
		model.addAttribute("branchList", this.branchMasterRepository.findAll());
		return "employeeMaster";
	}

	@GetMapping({ "/getAllEmployeeMasterScreen" })
	public String getAllEmployeesOnScreen(Model model) throws Exception {
		model.addAttribute("employeeMaster", this.empService.getAllEmployees());
		return "employeeMaster";
	}

	@GetMapping("/")
	public String login() {
		return "login";
	}

	@GetMapping("changePassword")
	public String changePassword() {
		return "changePassword";
	}

	@GetMapping("purchaseDashboard")
	public String purchaseDashboard() {
		return "purchaseDashboard";
	}

	@GetMapping("homepage")
	public String homepage(Model model, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		Pageable pageable = PageRequest.of(page, size);

		return "homepage";
	}

	@GetMapping("employeeMaster")
	public String employeeMaster(Model model) {
		model.addAttribute("employeeList", empService.getAllEmployees().getPayload());
	//	model.addAttribute("groupList", this.groupmasterRepository.findAll());
		model.addAttribute("branchList", this.branchMasterRepository.findAll());
		return "employeeMaster";
	}

	@GetMapping("groupMaster")
	public String groupMaster(Model model) {
		model.addAttribute("groupList", this.groupmasterRepository.findAll());
		model.addAttribute("employeeList", this.employeeMasterRepository.findAll());
		return "groupMaster";
	}

	@GetMapping("branchMaster")
	public String branchMaster(Model model) {
		model.addAttribute("branchList", this.branchMasterRepository.findAll());
		model.addAttribute("employeeList", this.employeeMasterRepository.findAll());
		return "branchMaster";
	}

	@GetMapping("transportMaster")
	public String transportMaster(Model model) {
		model.addAttribute("transportList", this.transportRepository.findAll());
		return "transportMaster";
	}

	@GetMapping("assignTask")
	public String assignTask(Model model) {
		return "assignTask";
	}

	@GetMapping("completedTasks")
	public String completedTasksPage(Model model) {
		return "completedTasks";
	}

	@GetMapping("employeeDashboard")
	public String employeeDashboard(Model model) {
		return "employeeDashboard";
	}

	@GetMapping("tourPlanManagement")
	public String tourPlanManagement(Model model) {
		return "tourPlanManagement";
	}

	@GetMapping("individualVisit")
	public String individualVisit(Model model) {
		return "individualVisit";
	}

	@GetMapping("paymentProcessing")
	public String paymentProcessing(Model model) {
		return "paymentProcessing";
	}

	@GetMapping("approveExpense")
	public String approveExpense(Model model) {
		return "approveExpense";
	}

	@GetMapping("completedPayment")
	public String completedPayment(Model model) {
		return "completedPayment";
	}
	
	@GetMapping("visitPage")
	public String visitCalendar() {
		return "visit";
	}
}