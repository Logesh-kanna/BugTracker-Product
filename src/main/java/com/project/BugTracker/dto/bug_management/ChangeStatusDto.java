package com.project.BugTracker.dto.bug_management;

import com.project.BugTracker.model.BugModel.Status;

import jakarta.validation.constraints.NotNull;

public class ChangeStatusDto {

	@NotNull(message = "bug_token field is required")
	private String bug_token;
	@NotNull(message = "assignee_token field is required")
	private String assignee_token;
	@NotNull(message = "status field is required (Open, InProgress, ToBeTested, Closed, ReOpen)")
	private Status status;

	public ChangeStatusDto(@NotNull(message = "bug_token field is required") String bug_token,
			@NotNull(message = "assignee_token field is required") String assignee_token,
			@NotNull(message = "status field is required (Open, InProgress, ToBeTested, Closed, ReOpen)") Status status) {
		super();
		this.bug_token = bug_token;
		this.assignee_token = assignee_token;
		this.status = status;
	}

	public ChangeStatusDto() {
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

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

}
