package com.project.BugTracker.dto.project_management;

import jakarta.validation.constraints.NotNull;

public class AddMemberDto {

	@NotNull(message = "project_token token is required")
	private String project_token;
	@NotNull(message = "member_token token is required")
	private String member_token;

	public AddMemberDto(@NotNull(message = "project_token token is required") String project_token,
			@NotNull(message = "member_token token is required") String member_token) {
		super();
		this.project_token = project_token;
		this.member_token = member_token;
	}

	public AddMemberDto() {
		super();
	}

	public String getProject_token() {
		return project_token;
	}

	public void setProject_token(String project_token) {
		this.project_token = project_token;
	}

	public String getMember_token() {
		return member_token;
	}

	public void setMember_token(String member_token) {
		this.member_token = member_token;
	}

}
