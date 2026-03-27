package com.doritech.api.DigiApp.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doritech.api.DigiApp.Entity.AppVersionControl;

@Repository
public interface AppVersionControlRepository extends JpaRepository<AppVersionControl, Long> {

	Optional<AppVersionControl> findByVersionNoAndBuildNo(String versionNo, String buildNo);
}
