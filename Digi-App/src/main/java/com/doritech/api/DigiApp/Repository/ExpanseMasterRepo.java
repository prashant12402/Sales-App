package com.doritech.api.DigiApp.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.doritech.api.DigiApp.Entity.ExpanseMaster;

public interface ExpanseMasterRepo extends JpaRepository<ExpanseMaster, Long> {

	Optional<ExpanseMaster> findByGrade(String grade);

	void deleteByGrade(String grade);

	@Query("SELECT DISTINCT e.grade FROM ExpanseMaster e")
	List<String> findDistinctGrades();

}
