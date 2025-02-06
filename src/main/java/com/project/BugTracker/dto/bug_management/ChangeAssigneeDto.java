package com.project.BugTracker.dto.bug_management;

import jakarta.validation.constraints.NotNull;

public class ChangeAssigneeDto {

	@NotNull(message = "bug_token field is required")
	private String bug_token;
	@NotNull(message = "assignee_token field is required")
	private String assignee_token;

	public ChangeAssigneeDto(@NotNull(message = "bug_token field is required") String bug_token,
			@NotNull(message = "assignee_token field is required") String assignee_token) {
		super();
		this.bug_token = bug_token;
		this.assignee_token = assignee_token;
	}

	public ChangeAssigneeDto() {
		super();
	}

	public String getBug_token() {
		return bug_token;
	}

	public void setBug_token(String bug_token) {
		this.bug_token = bug_token;
	}

	public String getAssignee_token() {
		return assignee_token;
	}

	public void setAssignee_token(String assignee_token) {
		this.assignee_token = assignee_token;
	}

}
