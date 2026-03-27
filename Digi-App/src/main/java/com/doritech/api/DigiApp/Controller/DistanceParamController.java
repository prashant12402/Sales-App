package com.doritech.api.DigiApp.Controller;

import com.doritech.api.DigiApp.DTO.DistanceParamDto;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Service.DistanceParamService;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class DistanceParamController {

	@Autowired
	private DistanceParamService distanceParamService;

	@PostMapping("saveDistanceParam")
	public ResponseEntity saveDistanceParam(@RequestBody DistanceParamDto dto) {
		return distanceParamService.createDistanceParam(dto);
	}

	@GetMapping("getAllDistanceParams")
	public ResponseEntity getAllDistanceParams() {
		return distanceParamService.getAllDistanceParams();
	}

	@GetMapping("getDistanceParamById/{id}")
	public ResponseEntity getById(@PathVariable Long id) {
		return distanceParamService.getDistanceParamById(id);
	}

	@PutMapping("updateDistanceParam/{id}")
	public ResponseEntity updateDistanceParam(@PathVariable Long id, @RequestBody DistanceParamDto dto) {
		return distanceParamService.updateDistanceParam(id, dto);
	}

	@DeleteMapping("deleteDistanceParam/{id}")
	public ResponseEntity deleteDistanceParam(@PathVariable Long id) {
		return distanceParamService.deleteDistanceParam(id);
	}
	/*
	 * @GetMapping("calculateExpense") public ResponseEntity calculateExpense(
	 * 
	 * @RequestParam String baseStation,
	 * 
	 * @RequestParam String destinationBranch,
	 * 
	 * @RequestParam String travelMode,HttpSession session) { return
	 * distanceParamService.calculateTravelExpense(baseStation, destinationBranch,
	 * travelMode); }
	 */

	@GetMapping("/calculateExpense")
	public ResponseEntity calculateTravelExpense(@RequestParam String destinationBranch,
			@RequestParam String travelMode, HttpSession session) {

		return distanceParamService.calculateTravelExpense(destinationBranch, travelMode, session);
	}

}
