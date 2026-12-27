package com.github.cloud_nfc.payment_service_v2.dto;

public class CardAcceptor {
	private String mid;
	private String name;
	private String city;
	private String country;
	
	public CardAcceptor() {
		
	}

	public CardAcceptor(String mid, String name, String city, String country) {
		this.mid = mid;
		this.name = name;
		this.city = city;
		this.country = country;
	}

	public String getMid() {
		return mid;
	}

	public void setMid(String mid) {
		this.mid = mid;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}
	
	
}
