package com.project.BugTracker.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

import org.hibernate.annotations.CurrentTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

@Entity
@Table(name = "projects", uniqueConstraints = { @UniqueConstraint(columnNames = { "token" }) })
public class ProjectModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "token", unique = true, length = 13)
	private String token;
	@Column(name = "project_id", length = 50)
	private String projectId;
	@Column(name = "project_name", length = 100)
	private String projectName;
	@Column(name = "description", columnDefinition = "TEXT")
	private String description;
	@Column(name = "manager_token")
	private String managerToken;
	@Column(name = "start_date")
	private LocalDate startDate;
	@Column(name = "end_date")
	private LocalDate endDate;
	@JsonIgnore
	@CurrentTimestamp
	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;
	@JsonIgnore
	@Column(name = "deleted_at", nullable = true)
	private LocalDateTime deletedAt;

	public ProjectModel() {
		super();
	}

	public ProjectModel(int id, String token, String projectId, String projectName, String description,
			String managerToken, LocalDate startDate, LocalDate endDate) {
		super();
		this.id = id;
		this.token = token;
		this.projectId = projectId;
		this.projectName = projectName;
		this.description = description;
		this.managerToken = managerToken;
		this.startDate = startDate;
		this.endDate = endDate;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getProjectId() {
		return projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	public String getProjectName() {
		return projectName;
	}

	public void setProjectName(String projectName) {
		this.projectName = projectName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getManagerToken() {
		return managerToken;
	}

	public void setManagerToken(String managerToken) {
		this.managerToken = managerToken;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getDeletedAt() {
		return deletedAt;
	}

	public void markAsDelete() {
		this.deletedAt = LocalDateTime.now();
	}

}
