 package com.doritech.api.DigiApp.DTO;

import java.util.Date;

public class GroupMasterDTO {
   private String groupId;
   private String groupName;
   private String groupDescription;
   private Date createdDate;
public String getGroupId() {
	return groupId;
}
public void setGroupId(String groupId) {
	this.groupId = groupId;
}
public String getGroupName() {
	return groupName;
}
public void setGroupName(String groupName) {
	this.groupName = groupName;
}
public String getGroupDescription() {
	return groupDescription;
}
public void setGroupDescription(String groupDescription) {
	this.groupDescription = groupDescription;
}
public Date getCreatedDate() {
	return createdDate;
}
public void setCreatedDate(Date createdDate) {
	this.createdDate = createdDate;
}
  

  
}