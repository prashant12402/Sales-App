package com.doritech.api.DigiApp.util;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import com.doritech.api.DigiApp.Entity.TaskNumberEntity;
import com.doritech.api.DigiApp.Repository.TaskNumberRepo;

@Component
public class Utils {

	@Autowired
	TaskNumberRepo taskNumberRepo;

	/**
	 * Generates a random UUID string.
	 *
	 * @return a random UUID string
	 */

	public String getTaskNo() {
		Optional<TaskNumberEntity> latestTaskOpt = taskNumberRepo.findAllByOrderByIdDesc(PageRequest.of(0, 1)).stream()
				.findFirst();

		long nextTaskNo = 1;

		if (latestTaskOpt.isPresent()) {
			String currentTaskNo = latestTaskOpt.get().getTaskNo();
			nextTaskNo = Long.parseLong(currentTaskNo) + 1;
		}

		TaskNumberEntity newEntity = new TaskNumberEntity();
		newEntity.setTaskNo(String.valueOf(nextTaskNo));
		taskNumberRepo.save(newEntity);

		return "TK-" + nextTaskNo;
	}

	

	
	
	
	
	
	
}
