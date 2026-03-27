package com.doritech.api.DigiApp.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doritech.api.DigiApp.Entity.TaskEntity;

@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

	List<TaskEntity> findByAssignToAndAssignDateBetween(String assignTo, Date time, Date time2);

	List<TaskEntity> findByAssignTo(String empId);

	Optional<TaskEntity> findByTaskNumber(String taskNumber);

	List<TaskEntity> findByTaskStatusIgnoreCaseOrTaskStatusIgnoreCase(String string, String string2);
}