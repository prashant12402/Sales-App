package com.doritech.api.DigiApp.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.doritech.api.DigiApp.Entity.TaskNumberEntity;

public interface TaskNumberRepo extends JpaRepository<TaskNumberEntity, Long> {

	Page<TaskNumberEntity> findAllByOrderByIdDesc(Pageable pageable);

}
