package com.doritech.api.DigiApp.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doritech.api.DigiApp.Entity.VisitingTaskEntity;

@Repository
public interface VisitingTaskRepository extends JpaRepository<VisitingTaskEntity, Long> {

    Optional<VisitingTaskEntity> findByTaskNumber(String taskNumber);

	List<VisitingTaskEntity> findByAssignToAndTaskStatus(String empId, String string);

	List<VisitingTaskEntity> findByTaskStatus(String string);


}
