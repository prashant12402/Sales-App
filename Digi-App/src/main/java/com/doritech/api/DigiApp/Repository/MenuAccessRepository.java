package com.doritech.api.DigiApp.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doritech.api.DigiApp.Entity.MenuAccessEntity;

@Repository
public interface MenuAccessRepository extends JpaRepository<MenuAccessEntity, Integer> {
   MenuAccessEntity findByRoleId(int userRoleId);

   MenuAccessEntity findByRoleNameAndMenuId(String roleName, int menuId);

   List<MenuAccessEntity> findByRoleName(String empRole);
}
