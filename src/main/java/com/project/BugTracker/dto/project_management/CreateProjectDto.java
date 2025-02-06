package com.project.BugTracker.dto.project_management;

import java.time.LocalDate;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotNull;

public class CreateProjectDto {

	@NotNull(message = "project_name field is required")
	private String project_name;
	@NotNull(message = "description field is required")
	private String description;
	@NotNull(message = "manager_token field is required")
	private String manager_token;
	@NotNull(message = "start_date field is required")
//	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
	private String start_date;
	@NotNull(message = "end_date field is required")
//	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
	private String end_date;

	public CreateProjectDto() {
		super();
	}

	public CreateProjectDto(@NotNull(message = "project_name field is required") String project_name,
			@NotNull(message = "description field is required") String description,
			@NotNull(message = "manager_token field is required") String manager_token,
			@NotNull(message = "start_date field is required") String start_date,
			@NotNull(message = "end_date field is required") String end_date) {
		super();
		this.project_name = project_name;
		this.description = description;
		this.manager_token = manager_token;
		this.start_date = start_date;
		this.end_date = end_date;
	}

	public String getProject_name() {
		return project_name;
	}

	public void setProject_name(String project_name) {
		this.project_name = project_name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getManager_token() {
		return manager_token;
	}

	public void setManager_token(String manager_token) {
		this.manager_token = manager_token;
	}

	public String getStart_date() {
		return start_date;
	}

	public void setStart_date(String start_date) {
		this.start_date = start_date;
	}

	public String getEnd_date() {
		return end_date;
	}

	public void setEnd_date(String end_date) {
		this.end_date = end_date;
	}

}
