package com.project.BugTracker.dto.bug_management;

import java.time.LocalDate;
import java.util.List;

import com.project.BugTracker.model.BugModel.Severity;
import com.project.BugTracker.model.BugModel.Status;

import jakarta.validation.constraints.NotNull;

public class CreateBugDto {

	@NotNull(message = "bug_name field is required")
	private String bug_name;
	@NotNull(message = "description field is required")
	private String description;
	@NotNull(message = "project_token field is required")
	private String project_token;
	@NotNull(message = "reporter_token field is required")
	private String reporter_token;
	@NotNull(message = "assignee_token field is required")
	private String assignee_token;
	@NotNull(message = "status field is required (Open, InProgress, ToBeTested, Closed, ReOpen)")
	private Status status;
	@NotNull(message = "severity field is required (Minor, Major, Critical, ShowsTopper)")
	private Severity severity;
	@NotNull(message = "images field is required")
	private List<?> images;

	public CreateBugDto(@NotNull(message = "bug_name field is required") String bug_name,
			@NotNull(message = "description field is required") String description,
			@NotNull(message = "project_token field is required") String project_token,
			@NotNull(message = "reporter_token field is required") String reporter_token,
			@NotNull(message = "assignee_token field is required") String assignee_token,
			@NotNull(message = "status field is required (Open, InProgress, ToBeTested, Closed, ReOpen)") Status status,
			@NotNull(message = "severity field is required (Minor, Major, Critical, ShowsTopper)") Severity severity,
			@NotNull(message = "images field is required") List<?> images) {
		super();
		this.bug_name = bug_name;
		this.description = description;
		this.project_token = project_token;
		this.reporter_token = reporter_token;
		this.assignee_token = assignee_token;
		this.status = status;
		this.severity = severity;
		this.images = images;
	}

	public CreateBugDto() {
		super();
	}

	public String getBug_name() {
		return bug_name;
	}

	public void setBug_name(String bug_name) {
		this.bug_name = bug_name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getProject_token() {
		return project_token;
	}

	public void setProject_token(String project_token) {
		this.project_token = project_token;
	}

	public String getReporter_token() {
		return reporter_token;
	}

	public void setReporter_token(String reporter_token) {
		this.reporter_token = reporter_token;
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

	public Severity getSeverity() {
		return severity;
	}

	public void setSeverity(Severity severity) {
		this.severity = severity;
	}

	public List<?> getImages() {
		return images;
	}

	public void setImages(List<?> images) {
		this.images = images;
	}

}
