package com.doritech.api.DigiApp.Repository;


import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.doritech.api.DigiApp.Entity.MenuMasterEntity;


public interface MenuMasterRepository extends JpaRepository<MenuMasterEntity, Integer> {

	Optional<MenuMasterEntity> findById(int menuId);
}
