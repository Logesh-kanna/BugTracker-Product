package com.project.BugTracker.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SignUpDto {

	@NotNull(message = "name field is required")
	private String name;
	@NotNull(message = "Email field is required")
	private String email;

	public SignUpDto(String name, String email) {
		super();
		this.name = name;
		this.email = email;
	}

	public SignUpDto() {
		super();
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

}
