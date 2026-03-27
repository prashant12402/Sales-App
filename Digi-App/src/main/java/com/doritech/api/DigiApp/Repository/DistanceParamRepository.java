package com.doritech.api.DigiApp.Repository;

import com.doritech.api.DigiApp.Entity.DistanceParam;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DistanceParamRepository extends JpaRepository<DistanceParam, Long> {

	Optional<DistanceParam> findByBaseStationAndDestinationBranch(String baseStation, String destinationBranch);

	Optional<DistanceParam> findByDestinationBranch(String destinationBranch);
}
