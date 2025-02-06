package com.project.BugTracker.dto.project_management;

import jakarta.validation.constraints.NotNull;

public class ShowProjectDto {

	private int page = 0;
	private int size = 10;
	@NotNull(message = "project_token field is required")
	private String member_token;

	public ShowProjectDto(int page, int size,
			@NotNull(message = "project_token field is required") String member_token) {
		super();
		this.page = page;
		this.size = size;
		this.member_token = member_token;
	}

	public ShowProjectDto() {
		super();
	}

	public int getPage() {
		return page;
	}

	public void setPage(int page) {
		this.page = page;
	}

	public int getSize() {
		return size;
	}

	public void setSize(int size) {
		this.size = size;
	}

	public String getMember_token() {
		return member_token;
	}

	public void setMember_token(String member_token) {
		this.member_token = member_token;
	}

}
