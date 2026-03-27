package com.doritech.api.DigiApp.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.doritech.api.DigiApp.DTO.AppVersionControlDto;
import com.doritech.api.DigiApp.Entity.AppVersionControl;
import com.doritech.api.DigiApp.Repository.AppVersionControlRepository;

@Service
public class AppVersionControlService {

	@Autowired
	private AppVersionControlRepository repository;

	// Save new app version
	public ResponseEntity<?> saveAppVersion(AppVersionControlDto dto) {
		Map<String, Object> response = new HashMap<>();
		try {
			AppVersionControl entity = new AppVersionControl();
			entity.setAppName(dto.getAppName());
			entity.setVersionNo(dto.getVersionNo());
			entity.setPlatform(dto.getPlatform());
			entity.setIsActive(dto.getIsActive());
			entity.setBuildNo(dto.getBuildNo());

			AppVersionControl saved = repository.save(entity);

			response.put("status", true);
			response.put("message", "App version saved successfully");
			response.put("data", saved);
			return new ResponseEntity<>(response, HttpStatus.CREATED);

		} catch (Exception e) {
			response.put("status", false);
			response.put("message", "Error saving app version: " + e.getMessage());
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	// Fetch details by versionNo and buildNo
	public ResponseEntity<?> getByVersionAndBuild(String versionNo, String buildNo) {
		Map<String, Object> response = new HashMap<>();
		try {
			Optional<AppVersionControl> optional = repository.findByVersionNoAndBuildNo(versionNo, buildNo);
			if (optional.isPresent()) {
				response.put("status", true);
				response.put("message", "App version found");
				response.put("data", optional.get());
				return new ResponseEntity<>(response, HttpStatus.OK);
			} else {
				response.put("status", false);
				response.put("message", "No app version found with given versionNo and buildNo");
				return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
			}

		} catch (Exception e) {
			response.put("status", false);
			response.put("message", "Error fetching app version: " + e.getMessage());
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}
