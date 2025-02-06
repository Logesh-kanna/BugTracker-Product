package com.project.BugTracker.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AdminSignUpDto {

	@NotNull(message = "company_name field is required")
	private String company_name;
	@NotNull(message = "company_surname field is required")
	private String company_surname;
	@NotNull(message = "bugtracker_email is required")
	private String bugtracker_email;
	@NotNull(message = "Email field is required")
	private String email;
	@NotNull(message = "Password field is required")
	private String password;

	public AdminSignUpDto(@NotNull(message = "company_name field is required") String company_name,
			@NotNull(message = "company_surname field is required") String company_surname,
			@NotNull(message = "bugtracker_email is required") String bugtracker_email,
			@NotNull(message = "Email field is required") String email,
			@NotNull(message = "Password field is required") String password) {
		super();
		this.company_name = company_name;
		this.company_surname = company_surname;
		this.bugtracker_email = bugtracker_email;
		this.email = email;
		this.password = password;
	}

	public AdminSignUpDto() {
		super();
	}

	public String getCompany_name() {
		return company_name;
	}

	public void setCompany_name(String company_name) {
		this.company_name = company_name;
	}

	public String getCompany_surname() {
		return company_surname;
	}

	public void setCompany_surname(String company_surname) {
		this.company_surname = company_surname;
	}

	public String getBugtracker_email() {
		return bugtracker_email;
	}

	public void setBugtracker_email(String bugtracker_email) {
		this.bugtracker_email = bugtracker_email;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

}
