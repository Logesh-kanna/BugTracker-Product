package com.project.BugTracker.dto;

public class CompanyNameDto {

	private String company_name;

	public CompanyNameDto( String company_name) {
		super();
		this.company_name = company_name;
	}

	public CompanyNameDto() {
		super();
	}

	public String getCompany_name() {
		return company_name;
	}

	public void setCompany_name(String company_name) {
		this.company_name = company_name;
	}

}
