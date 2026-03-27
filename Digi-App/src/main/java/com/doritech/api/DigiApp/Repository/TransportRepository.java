package com.doritech.api.DigiApp.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.doritech.api.DigiApp.Entity.TransportEntity;

@Repository
public interface TransportRepository extends JpaRepository<TransportEntity, Long> {

	@Query("SELECT DISTINCT t.transportName FROM TransportEntity t")
	List<String> findAllTransportNames();

	//@Query("SELECT t.price FROM TransportEntity t WHERE t.transportName = :name")
	//String findPriceByTransportName(@Param("name") String name);
	@Query("SELECT t.price FROM TransportEntity t WHERE LOWER(t.transportName) = LOWER(:name)")
	String findPriceByTransportName(@Param("name") String name);

	

}
