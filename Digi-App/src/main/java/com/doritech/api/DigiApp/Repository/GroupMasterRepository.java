package com.doritech.api.DigiApp.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doritech.api.DigiApp.Entity.GroupMasterEntity;

@Repository
public interface GroupMasterRepository extends JpaRepository<GroupMasterEntity, String> {
	GroupMasterEntity findByGroupId(String groupId);

}
