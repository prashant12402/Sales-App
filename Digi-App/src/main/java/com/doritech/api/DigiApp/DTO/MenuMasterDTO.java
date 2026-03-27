   package com.doritech.api.DigiApp.DTO;

public class MenuMasterDTO {
   private int id;
   private int parentId;
   private int childId;
   private String menuName;
   private String menuHandlerName;
   private String menuIcon;

   public MenuMasterDTO() {
   }

   public MenuMasterDTO(int id, int parentId, int childId, String menuName, String menuHandlerName, String menuIcon) {
      this.id = id;
      this.parentId = parentId;
      this.childId = childId;
      this.menuName = menuName;
      this.menuHandlerName = menuHandlerName;
      this.menuIcon = menuIcon;
   }

   public int getId() {
      return this.id;
   }

   public void setId(int id) {
      this.id = id;
   }

   public int getParentId() {
      return this.parentId;
   }

   public void setParentId(int parentId) {
      this.parentId = parentId;
   }

   public int getChildId() {
      return this.childId;
   }

   public void setChildId(int childId) {
      this.childId = childId;
   }

   public String getMenuName() {
      return this.menuName;
   }

   public void setMenuName(String menuName) {
      this.menuName = menuName;
   }

   public String getMenuHandlerName() {
      return this.menuHandlerName;
   }

   public void setMenuHandlerName(String menuHandlerName) {
      this.menuHandlerName = menuHandlerName;
   }

   public String getMenuIcon() {
      return this.menuIcon;
   }

   public void setMenuIcon(String menuIcon) {
      this.menuIcon = menuIcon;
   }

@Override
public String toString() {
	return "MenuMasterDTO [id=" + id + ", parentId=" + parentId + ", childId=" + childId + ", menuName=" + menuName
			+ ", menuHandlerName=" + menuHandlerName + ", menuIcon=" + menuIcon + "]";
}

   
}