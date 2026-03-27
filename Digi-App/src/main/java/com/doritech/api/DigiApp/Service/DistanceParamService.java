package com.doritech.api.DigiApp.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.doritech.api.DigiApp.DTO.DistanceParamDto;
import com.doritech.api.DigiApp.Entity.BranchMasterEntity;
import com.doritech.api.DigiApp.Entity.DistanceParam;
import com.doritech.api.DigiApp.Entity.EmployeeMasterEntity;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Repository.BranchMasterRepository;
import com.doritech.api.DigiApp.Repository.DistanceParamRepository;
import com.doritech.api.DigiApp.Repository.EmployeeMasterRepository;
import com.doritech.api.DigiApp.Repository.TransportRepository;

import jakarta.servlet.http.HttpSession;

@Service
public class DistanceParamService {

	@Autowired
	private DistanceParamRepository distanceParamRepository;
	@Autowired
	private TransportRepository transportRepository;
	@Autowired
	private EmployeeMasterRepository employeeMasterRepository;
	@Autowired
	private BranchMasterRepository branchMasterRepository;

	private DistanceParamDto toDto(DistanceParam param) {
		DistanceParamDto dto = new DistanceParamDto();
		dto.setId(param.getId());
		dto.setBaseStation(param.getBaseStation());
		dto.setDestinationBranch(param.getDestinationBranch());
		dto.setDistanceInKm(param.getDistanceInKm());
		return dto;
	}

	private DistanceParam toEntity(DistanceParamDto dto) {
		DistanceParam param = new DistanceParam();
		param.setBaseStation(dto.getBaseStation());
		param.setDestinationBranch(dto.getDestinationBranch());
		param.setDistanceInKm(dto.getDistanceInKm());
		return param;
	}

	public ResponseEntity createDistanceParam(DistanceParamDto dto) {
		try {
			DistanceParam saved = distanceParamRepository.save(toEntity(dto));
			return new ResponseEntity("Saved successfully", 200, toDto(saved));
		} catch (Exception e) {
			return new ResponseEntity("Failed to save", 500, e.getMessage());
		}
	}

	public ResponseEntity getAllDistanceParams() {
		try {
			List<DistanceParamDto> list = distanceParamRepository.findAll().stream().map(this::toDto)
					.collect(Collectors.toList());
			return new ResponseEntity("Fetched successfully", 200, list);
		} catch (Exception e) {
			return new ResponseEntity("Failed to fetch", 500, e.getMessage());
		}
	}

	public ResponseEntity getDistanceParamById(Long id) {
		try {
			Optional<DistanceParam> optional = distanceParamRepository.findById(id);
			if (optional.isPresent()) {
				return new ResponseEntity("Found", 200, toDto(optional.get()));
			} else {
				return new ResponseEntity("Not found", 404, null);
			}
		} catch (Exception e) {
			return new ResponseEntity("Failed to fetch", 500, e.getMessage());
		}
	}

	public ResponseEntity updateDistanceParam(Long id, DistanceParamDto dto) {
		try {
			if (!distanceParamRepository.existsById(id)) {
				return new ResponseEntity("Not found", 404, null);
			}
			dto.setId(id);
			DistanceParam updated = distanceParamRepository.save(toEntity(dto));
			return new ResponseEntity("Updated successfully", 200, toDto(updated));
		} catch (Exception e) {
			return new ResponseEntity("Failed to update", 500, e.getMessage());
		}
	}

	public ResponseEntity deleteDistanceParam(Long id) {
		try {
			if (!distanceParamRepository.existsById(id)) {
				return new ResponseEntity("Not found", 404, null);
			}
			distanceParamRepository.deleteById(id);
			return new ResponseEntity("Deleted successfully", 200, null);
		} catch (Exception e) {
			return new ResponseEntity("Failed to delete", 500, e.getMessage());
		}
	}

	/*
	 * public ResponseEntity calculateTravelExpense(String baseStation, String
	 * destinationBranch, String travelMode,HttpSession session) {
	 * 
	 * String empId =String.valueOf(session.getAttribute("empId")); try { String
	 * priceStr = transportRepository.findPriceByTransportName(travelMode);
	 * 
	 * if (priceStr == null) { return new
	 * ResponseEntity("Rate not defined for travel mode: " + travelMode, 400, null);
	 * }
	 * 
	 * DistanceParam distanceParam = distanceParamRepository
	 * .findByBaseStationAndDestinationBranch(baseStation, destinationBranch)
	 * .orElseThrow(() -> new
	 * RuntimeException("Distance not defined between branches."));
	 * 
	 * Double distance = distanceParam.getDistanceInKm();
	 * 
	 * if (distance == null) { return new ResponseEntity("Distance value is null",
	 * 400, null); }
	 * 
	 * double pricePerKm = Double.parseDouble(priceStr);
	 * 
	 * double outCityTotalExpense = pricePerKm * distance;
	 * 
	 * Map<String, Object> payload = new HashMap<>(); payload.put("pricePerKm",
	 * pricePerKm); payload.put("distanceInKm", distance);
	 * payload.put("outCityTotalExpense", outCityTotalExpense);
	 * 
	 * return new ResponseEntity("Data fetched successfully", 200, payload);
	 * 
	 * } catch (Exception e) { return new
	 * ResponseEntity("Error calculating travel expense", 500, e.getMessage()); } }
	 */

	public ResponseEntity calculateTravelExpense(String destinationBranch, String travelMode, HttpSession session) {
		String empId = String.valueOf(session.getAttribute("empId"));

		try {
			EmployeeMasterEntity employee = employeeMasterRepository.findById(empId)
					.orElseThrow(() -> new RuntimeException("Employee not found"));

			if (!"employee".equalsIgnoreCase(employee.getEmpRole())) {
				return new ResponseEntity("Access denied: only employees can access this data", 403, null);
			}

			String branchCode = employee.getBranch();
			BranchMasterEntity branch = branchMasterRepository.findById(branchCode)
					.orElseThrow(() -> new RuntimeException("Branch not found"));

			String city = branch.getCity();
			if (city == null || city.trim().isEmpty()) {
				return new ResponseEntity("Employee branch city is not defined", 400, null);
			}

			// ✅ Fetch DistanceParam by both destinationBranch and baseStation
			Optional<DistanceParam> optionalDistanceParam = distanceParamRepository
					.findByDestinationBranch(destinationBranch);
			if (optionalDistanceParam.isEmpty()) {
				return new ResponseEntity("Destination branch not found in distance parameters", 400, null);
			}

			DistanceParam distanceParam = optionalDistanceParam.get();

			String baseStation = distanceParam.getBaseStation();
			if (baseStation == null || !baseStation.contains(",")) {
				return new ResponseEntity("Base station format invalid", 400, null);
			}

			// ✅ Extract city from after comma
			String[] parts = baseStation.split(",");
			if (parts.length < 2) {
				return new ResponseEntity("Base station format invalid", 400, null);
			}

			String cityFromBaseStation = parts[1].trim();

			// ✅ Compare extracted city with employee city
			if (!cityFromBaseStation.equalsIgnoreCase(city.trim())) {
				return new ResponseEntity("City does not match with base station", 400, null);
			}

			Double distance = distanceParam.getDistanceInKm();
			if (distance == null) {
				return new ResponseEntity("Distance value is null", 400, null);
			}

			String priceStr = transportRepository.findPriceByTransportName(travelMode);
			if (priceStr == null) {
				return new ResponseEntity("Rate not defined for travel mode: " + travelMode, 400, null);
			}

			double pricePerKm = Double.parseDouble(priceStr);
			double outCityTotalExpense = pricePerKm * distance;

			Map<String, Object> payload = new HashMap<>();
			payload.put("pricePerKm", pricePerKm);
			payload.put("distanceInKm", distance);
			payload.put("outCityTravelExpense", outCityTotalExpense);

			return new ResponseEntity("Data fetched successfully", 200, payload);

		} catch (Exception e) {
			return new ResponseEntity("Error calculating travel expense", 500, e.getMessage());
		}
	}

}
