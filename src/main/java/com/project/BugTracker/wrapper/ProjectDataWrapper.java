package com.project.BugTracker.wrapper;

import java.time.LocalDate;

public class ProjectDataWrapper {

	private String token;
	private String project_id;
	private String project_name;
	private String description;
	private String manager_token;
	private LocalDate start_date;
	private LocalDate end_date;

	public ProjectDataWrapper(String token, String project_id, String project_name, String description,
			String manager_token, LocalDate start_date, LocalDate end_date) {
		super();
		this.token = token;
		this.project_id = project_id;
		this.project_name = project_name;
		this.description = description;
		this.manager_token = manager_token;
		this.start_date = start_date;
		this.end_date = end_date;
	}

	public ProjectDataWrapper() {
		super();
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getProject_id() {
		return project_id;
	}

	public void setProject_id(String project_id) {
		this.project_id = project_id;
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

	public LocalDate getStart_date() {
		return start_date;
	}

	public void setStart_date(LocalDate start_date) {
		this.start_date = start_date;
	}

	public LocalDate getEnd_date() {
		return end_date;
	}

	public void setEnd_date(LocalDate end_date) {
		this.end_date = end_date;
	}

}
