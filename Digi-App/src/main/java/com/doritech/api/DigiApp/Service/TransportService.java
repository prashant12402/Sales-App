package com.doritech.api.DigiApp.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.doritech.api.DigiApp.DTO.TranportMasterDto;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Entity.TransportEntity;
import com.doritech.api.DigiApp.Repository.TransportRepository;

@Service
public class TransportService {

    @Autowired
    private TransportRepository transportRepository;

    public ResponseEntity saveTransport(TranportMasterDto dto) {
        ResponseEntity response = new ResponseEntity();
        try {
            if (!StringUtils.hasText(dto.getTransportName())) {
                response.setMessage("Transport name is required.");
                response.setStatusCode(HttpStatus.BAD_REQUEST.value());
                response.setPayload(null);
                return response;
            }

            if (!StringUtils.hasText(dto.getPrice())) {
                response.setMessage("Price is required.");
                response.setStatusCode(HttpStatus.BAD_REQUEST.value());
                response.setPayload(null);
                return response;
            }

            try {
                Double.parseDouble(dto.getPrice());
            } catch (NumberFormatException e) {
                response.setMessage("Price must be a valid number.");
                response.setStatusCode(HttpStatus.BAD_REQUEST.value());
                response.setPayload(null);
                return response;
            }

            TransportEntity entity = new TransportEntity();
            entity.setTransportName(dto.getTransportName());
            entity.setPrice(dto.getPrice());

            transportRepository.save(entity);

            response.setMessage("Transport saved successfully.");
            response.setStatusCode(HttpStatus.OK.value());
            response.setPayload(null);
            return response;

        } catch (Exception ex) {
            return new ResponseEntity("Error saving transport: " + ex.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }

    public ResponseEntity getAllTransportNames() {
        try {
            List<String> names = transportRepository.findAllTransportNames();

            if (names.isEmpty()) {
                return new ResponseEntity("No transport names found.",
                        HttpStatus.NO_CONTENT.value(), null);
            }

            return new ResponseEntity("Success", HttpStatus.OK.value(), names);
        } catch (Exception ex) {
            return new ResponseEntity("Failed to fetch transport names: " + ex.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }

    public Double getPriceByTransportName(String transportName) {
        String price = transportRepository.findPriceByTransportName(transportName);
        return Double.parseDouble(price);
    }

    public ResponseEntity getTransportById(Long id) {
        if (id == null || id <= 0) {
            return new ResponseEntity("Invalid transport ID.",
                    HttpStatus.BAD_REQUEST.value(), null);
        }

        try {
            Optional<TransportEntity> optionalEntity = transportRepository.findById(id);
            if (optionalEntity.isPresent()) {
                TransportEntity entity = optionalEntity.get();
                TranportMasterDto dto = new TranportMasterDto();
                dto.setId(entity.getId());
                dto.setTransportName(entity.getTransportName());
                dto.setPrice(entity.getPrice());

                return new ResponseEntity("Success", HttpStatus.OK.value(), dto);
            } else {
                return new ResponseEntity("Transport not found with ID: " + id,
                        HttpStatus.NOT_FOUND.value(), null);
            }
        } catch (Exception ex) {
            return new ResponseEntity("Error retrieving transport: " + ex.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }

    public ResponseEntity updateTransportById(Long id, TranportMasterDto dto) {
        if (id == null || id <= 0) {
            return new ResponseEntity("Invalid transport ID.",
                    HttpStatus.BAD_REQUEST.value(), null);
        }

        if (dto == null) {
            return new ResponseEntity("Transport data is required.",
                    HttpStatus.BAD_REQUEST.value(), null);
        }

        boolean hasValidTransportName = StringUtils.hasText(dto.getTransportName());
        boolean hasValidPrice = StringUtils.hasText(dto.getPrice());

        if (!hasValidTransportName && !hasValidPrice) {
            return new ResponseEntity("At least one field (transportName or price) must be provided.",
                    HttpStatus.BAD_REQUEST.value(), null);
        }

        if (hasValidPrice) {
            try {
                Double.parseDouble(dto.getPrice());
            } catch (NumberFormatException e) {
                return new ResponseEntity("Price must be a valid number.",
                        HttpStatus.BAD_REQUEST.value(), null);
            }
        }

        try {
            Optional<TransportEntity> optionalEntity = transportRepository.findById(id);
            if (optionalEntity.isPresent()) {
                TransportEntity entity = optionalEntity.get();

                if (hasValidTransportName) {
                    entity.setTransportName(dto.getTransportName());
                }
                if (hasValidPrice) {
                    entity.setPrice(dto.getPrice());
                }

                transportRepository.save(entity);

                return new ResponseEntity("Transport updated successfully.",
                        HttpStatus.OK.value(), null);
            } else {
                return new ResponseEntity("Transport not found with ID: " + id,
                        HttpStatus.NOT_FOUND.value(), null);
            }
        } catch (Exception ex) {
            return new ResponseEntity("Error updating transport: " + ex.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }

    public ResponseEntity deleteTransportById(Long id) {
        if (id == null || id <= 0) {
            return new ResponseEntity("Invalid transport ID.",
                    HttpStatus.BAD_REQUEST.value(), null);
        }

        try {
            if (transportRepository.existsById(id)) {
                transportRepository.deleteById(id);
                return new ResponseEntity("Transport deleted successfully.",
                        HttpStatus.OK.value(), null);
            } else {
                return new ResponseEntity("Transport not found with ID: " + id,
                        HttpStatus.NOT_FOUND.value(), null);
            }
        } catch (Exception ex) {
            return new ResponseEntity("Error deleting transport: " + ex.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }
    public ResponseEntity getAllTransports() {
        try {
            List<TransportEntity> entityList = transportRepository.findAll();

            if (entityList.isEmpty()) {
                return new ResponseEntity("No transports found.",
                        HttpStatus.NO_CONTENT.value(), null);
            }

            List<TranportMasterDto> dtoList = entityList.stream().map(entity -> {
                TranportMasterDto dto = new TranportMasterDto();
                dto.setId(entity.getId());
                dto.setTransportName(entity.getTransportName());
                dto.setPrice(entity.getPrice());
                return dto;
            }).toList();

            return new ResponseEntity("Success", HttpStatus.OK.value(), dtoList);
        } catch (Exception ex) {
            return new ResponseEntity("Failed to fetch transports: " + ex.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }

}
