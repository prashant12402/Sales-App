package com.doritech.api.DigiApp.DTO;

public class RouteExpensesDTO {

	private Long id;
	private String startLocation;
	private String endLocation;
	private Double cost;

	public RouteExpensesDTO() {
	}

	public RouteExpensesDTO(Long id, String startLocation, String endLocation, Double cost) {
		this.id = id;
		this.startLocation = startLocation;
		this.endLocation = endLocation;
		this.cost = cost;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getStartLocation() {
		return startLocation;
	}

	public void setStartLocation(String startLocation) {
		this.startLocation = startLocation;
	}

	public String getEndLocation() {
		return endLocation;
	}

	public void setEndLocation(String endLocation) {
		this.endLocation = endLocation;
	}

	public Double getCost() {
		return cost;
	}

	public void setCost(Double cost) {
		this.cost = cost;
	}
}
