package com.doritech.api.DigiApp.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.doritech.api.DigiApp.Entity.RouteExpenses;

@Repository
public interface RouteExpensesRepository extends JpaRepository<RouteExpenses, Long> {

	@Query("SELECT DISTINCT r.startLocation FROM RouteExpenses r")
	List<String> getAllStartCities();

	@Query("SELECT DISTINCT r.endLocation FROM RouteExpenses r")
	List<String> getAllEndCities();

	Optional<RouteExpenses> findByStartLocationIgnoreCaseAndEndLocationIgnoreCase(String startCity, String endCity);
}
