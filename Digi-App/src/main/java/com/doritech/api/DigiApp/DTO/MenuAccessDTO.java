 package com.doritech.api.DigiApp.DTO;

public class MenuAccessDTO {
   private int id;
   private int roleId;
   private String roleName;
   private int menuId;

   public MenuAccessDTO() {
   }

   public MenuAccessDTO(int id, int roleId, String roleName, int menuId) {
      this.id = id;
      this.roleId = roleId;
      this.roleName = roleName;
      this.menuId = menuId;
   }

   public int getId() {
      return this.id;
   }

   public void setId(int id) {
      this.id = id;
   }

   public int getRoleId() {
      return this.roleId;
   }

   public void setRoleId(int roleId) {
      this.roleId = roleId;
   }

   public String getRoleName() {
      return this.roleName;
   }

   public void setRoleName(String roleName) {
      this.roleName = roleName;
   }

   public int getMenuId() {
      return this.menuId;
   }

   public void setMenuId(int menuId) {
      this.menuId = menuId;
   }

@Override
public String toString() {
	return "MenuAccessDTO [id=" + id + ", roleId=" + roleId + ", roleName=" + roleName + ", menuId=" + menuId + "]";
}

   
}