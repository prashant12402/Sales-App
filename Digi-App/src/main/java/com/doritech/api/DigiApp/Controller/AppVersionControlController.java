package com.doritech.api.DigiApp.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.doritech.api.DigiApp.DTO.AppVersionControlDto;
import com.doritech.api.DigiApp.Service.AppVersionControlService;

@CrossOrigin(allowedHeaders = "*")
@RestController
@RequestMapping("/api/app-version")
public class AppVersionControlController {

	@Autowired
	private AppVersionControlService service;

	@PostMapping("/save")
	public ResponseEntity<?> saveAppVersion(@RequestBody AppVersionControlDto dto) {
		return service.saveAppVersion(dto);
	}

	@GetMapping("/get")
	public ResponseEntity<?> getAppVersion(@RequestParam String versionNo, @RequestParam String buildNo) {
		return service.getByVersionAndBuild(versionNo, buildNo);
	}
}
