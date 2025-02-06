package com.project.BugTracker.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SignInDto {

	@NotNull(message = "bugtracker_email field is required")
	private String bugtracker_email;
	@NotNull(message = "password field is required")
	private String password;

	public SignInDto(@NotNull(message = "bugtracker_email field is required") String bugtracker_email,
			@NotNull(message = "password field is required") String password) {
		super();
		this.bugtracker_email = bugtracker_email;
		this.password = password;
	}

	public SignInDto() {
		super();
	}

	public String getBugtracker_email() {
		return bugtracker_email;
	}

	public void setBugtracker_email(String bugtracker_email) {
		this.bugtracker_email = bugtracker_email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

}
