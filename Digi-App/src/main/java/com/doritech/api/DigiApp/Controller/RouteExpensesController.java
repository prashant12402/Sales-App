package com.doritech.api.DigiApp.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.DTO.RouteExpensesDTO;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Service.RouteExpensesService;

@RestController
public class RouteExpensesController {

	@Autowired
	private RouteExpensesService routeExpensesService;

	@PostMapping("saveRouteExpense")
	public ResponseEntity saveRouteExpense(@RequestBody RouteExpensesDTO dto) {
		return routeExpensesService.saveRouteExpense(dto);
	}

	@PostMapping(path = "uploadExcelRouteExpense", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
	public ResponseEntity uploadFromExcel(@RequestParam("file") MultipartFile file) {
		return routeExpensesService.importFromExcel(file);
	}

	@GetMapping("getRouteCostByLocations")
	public ResponseEntity getCostByLocations(@RequestParam String startLocation, @RequestParam String endLocation) {

		return routeExpensesService.getCostByLocations(startLocation, endLocation);
	}

}
