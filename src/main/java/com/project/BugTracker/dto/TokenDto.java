package com.project.BugTracker.dto;

import jakarta.validation.constraints.NotNull;

public class TokenDto {
	
	@NotNull(message = "token field is required")
	private String token;

	public TokenDto(String token) {
		super();
		this.token = token;
	}

	public TokenDto() {
		super();
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}
}
