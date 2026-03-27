package com.doritech.api.DigiApp.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.doritech.api.DigiApp.DTO.TranportMasterDto;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Service.TransportService;
@CrossOrigin(allowedHeaders = "*")
@RestController
public class TransportController {
	@Autowired
	private TransportService transportService;

	@PostMapping("saveTransporDetails")
	public ResponseEntity saveTransporDetails(@RequestBody TranportMasterDto transportDto) {
		return transportService.saveTransport(transportDto);
	}

	@GetMapping("getTransportNames")
	public ResponseEntity getTransportNames() {
		return transportService.getAllTransportNames();
	}

	@GetMapping("getPriceByTransportName")
	public Double getPriceByTransportName(@RequestParam String transportName) {
		return transportService.getPriceByTransportName(transportName);
	}

	@GetMapping("getTransportById")
	public ResponseEntity getTransportById(@RequestParam Long id) {
		return transportService.getTransportById(id);
	}

	@PutMapping("updateTransportById")
	public ResponseEntity updateTransportById(@RequestParam Long id, @RequestBody TranportMasterDto dto) {
		return transportService.updateTransportById(id, dto);
	}

	@DeleteMapping("deleteTransportById")
	public ResponseEntity deleteTransportById(@RequestParam Long id) {
		return transportService.deleteTransportById(id);
	}

	@GetMapping("getAllTransports")
	public ResponseEntity getAllTransports() {
		return transportService.getAllTransports();
	}

}
