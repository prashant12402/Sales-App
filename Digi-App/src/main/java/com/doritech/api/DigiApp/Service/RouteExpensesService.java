package com.doritech.api.DigiApp.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.doritech.api.DigiApp.DTO.RouteExpensesDTO;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Entity.RouteExpenses;
import com.doritech.api.DigiApp.Repository.RouteExpensesRepository;

@Service
public class RouteExpensesService {

	@Autowired
	private RouteExpensesRepository routeExpensesRepository;

	public ResponseEntity saveRouteExpense(RouteExpensesDTO dto) {
		try {
			RouteExpenses entity = new RouteExpenses();
			entity.setStartLocation(dto.getStartLocation());
			entity.setEndLocation(dto.getEndLocation());
			entity.setCost(dto.getCost());
			RouteExpenses savedEntity = routeExpensesRepository.save(entity);
			return new ResponseEntity("Route expense saved successfully", 200, savedEntity);
		} catch (Exception e) {
			return new ResponseEntity("Error while saving route expense: " + e.getMessage(), 500, null);
		}
	}

	public ResponseEntity importFromExcel(MultipartFile file) {
		List<RouteExpenses> validRecords = new ArrayList<>();
		List<String> errors = new ArrayList<>();

		try (InputStream inputStream = file.getInputStream(); Workbook workbook = new XSSFWorkbook(inputStream)) {

			Sheet sheet = workbook.getSheetAt(0);
			Row headerRow = sheet.getRow(0);
			if (headerRow == null) {
				return new ResponseEntity("Header row is missing", 400, null);
			}

			Map<String, Integer> headerMap = new HashMap<>();
			for (Cell cell : headerRow) {
				headerMap.put(cell.getStringCellValue().trim(), cell.getColumnIndex());
			}

			if (!headerMap.containsKey("startLocation") || !headerMap.containsKey("endLocation")
					|| !headerMap.containsKey("cost")) {
				return new ResponseEntity("Missing required headers", 400, null);
			}

			for (int i = 1; i <= sheet.getLastRowNum(); i++) {
				Row row = sheet.getRow(i);
				if (row == null)
					continue;

				String startLocation = getCellValue(row.getCell(headerMap.get("startLocation")));
				String endLocation = getCellValue(row.getCell(headerMap.get("endLocation")));
				String costStr = getCellValue(row.getCell(headerMap.get("cost")));

				List<String> rowErrors = new ArrayList<>();
				if (startLocation == null || startLocation.isEmpty())
					rowErrors.add("startLocation is missing");
				if (endLocation == null || endLocation.isEmpty())
					rowErrors.add("endLocation is missing");

				double cost = -1;
				try {
					cost = Double.parseDouble(costStr);
					if (cost < 0)
						rowErrors.add("cost must be positive");
				} catch (Exception e) {
					rowErrors.add("cost is not a number");
				}

				if (!rowErrors.isEmpty()) {
					errors.add("Row " + (i + 1) + ": " + String.join(", ", rowErrors));
					continue;
				}

				RouteExpenses entity = new RouteExpenses();
				entity.setStartLocation(startLocation);
				entity.setEndLocation(endLocation);
				entity.setCost(cost);
				validRecords.add(entity);
			}

			if (!validRecords.isEmpty()) {
				routeExpensesRepository.saveAll(validRecords);
			}

			Map<String, Object> result = new HashMap<>();
			result.put("savedCount", validRecords.size());
			result.put("errors", errors);

			return new ResponseEntity("Import completed", 200, result);

		} catch (Exception e) {
			return new ResponseEntity("Error reading Excel: " + e.getMessage(), 500, null);
		}
	}

	private String getCellValue(Cell cell) {
		if (cell == null)
			return null;
		return switch (cell.getCellType()) {
		case STRING -> cell.getStringCellValue().trim();
		case NUMERIC -> String.valueOf(cell.getNumericCellValue());
		case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
		default -> null;
		};
	}

	public ResponseEntity getCostByLocations(String startAddress, String endAddress) {
		try {
			List<String> knownStartCities = routeExpensesRepository.getAllStartCities();
			List<String> knownEndCities = routeExpensesRepository.getAllEndCities();

			String startCity = extractCityFromAddress(startAddress, knownStartCities);
			String endCity = extractCityFromAddress(endAddress, knownEndCities);

			if (startCity == null || endCity == null) {
				return new ResponseEntity("Could not extract city from one or both addresses", 400, null);
			}

			Optional<RouteExpenses> result = routeExpensesRepository
					.findByStartLocationIgnoreCaseAndEndLocationIgnoreCase(startCity, endCity);

			if (result.isPresent()) {
				return new ResponseEntity("Cost found", 200, result.get().getCost());
			} else {
				return new ResponseEntity("Route not found", 404, null);
			}

		} catch (Exception e) {
			return new ResponseEntity("Error: " + e.getMessage(), 500, null);
		}
	}

	private String extractCityFromAddress(String address, List<String> knownCities) {
		if (address == null || address.trim().isEmpty()) {
			return null;
		}

		String normalizedAddress = address.toLowerCase().replaceAll("\\s+", " ").trim();

		for (String city : knownCities) {
			String normalizedCity = city.toLowerCase().replaceAll("\\s+", " ").trim();
			if (normalizedAddress.contains(normalizedCity)) {
				return city;
			}
		}

		return null;
	}
}
