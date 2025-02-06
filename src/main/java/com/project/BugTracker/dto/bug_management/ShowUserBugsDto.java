package com.project.BugTracker.dto.bug_management;

import jakarta.validation.constraints.NotNull;

public class ShowUserBugsDto {

	private int page = 0;
	private int size = 10;
	@NotNull(message = "assignee_token field is required")
	private String assignee_token;

	public ShowUserBugsDto(int page, int size,
			@NotNull(message = "assignee_token field is required") String assignee_token) {
		super();
		this.page = page;
		this.size = size;
		this.assignee_token = assignee_token;
	}

	public ShowUserBugsDto() {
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

	public String getAssignee_token() {
		return assignee_token;
	}

	public void setAssignee_token(String assignee_token) {
		this.assignee_token = assignee_token;
	}

}
