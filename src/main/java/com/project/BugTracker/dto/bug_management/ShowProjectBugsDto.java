package com.project.BugTracker.dto.bug_management;

import jakarta.validation.constraints.NotNull;

public class ShowProjectBugsDto {

	private int page = 0;
	private int size = 10;
	@NotNull(message = "project_token field is required")
	private String project_token;

	public ShowProjectBugsDto(int page, int size,
			@NotNull(message = "project_token field is required") String project_token) {
		super();
		this.page = page;
		this.size = size;
		this.project_token = project_token;
	}

	public ShowProjectBugsDto() {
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

	public String getProject_token() {
		return project_token;
	}

	public void setProject_token(String project_token) {
		this.project_token = project_token;
	}

}
