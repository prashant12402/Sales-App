  package com.doritech.api.DigiApp.Controller;
  
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.doritech.api.DigiApp.DTO.MenuMasterDTO;
import com.doritech.api.DigiApp.Entity.ResponseEntity;
import com.doritech.api.DigiApp.Service.MenuMasterService;

@RestController
@RequestMapping
public class MenuMasterController {
   @Autowired
   MenuMasterService menuMasterService;

   @PostMapping({"saveOrEditMenuDetails"})
   @ResponseBody
   public ResponseEntity saveOrEditMenuDetails(@RequestBody MenuMasterDTO menuMasterDTO) {
      return this.menuMasterService.saveOrEditMenuDetails(menuMasterDTO);
   }

   @GetMapping({"getAllMenuDetails"})
   @ResponseBody
   public ResponseEntity getAllMenuDetails() throws Exception {
      return this.menuMasterService.getAllMenuDetails();
   }
}
    