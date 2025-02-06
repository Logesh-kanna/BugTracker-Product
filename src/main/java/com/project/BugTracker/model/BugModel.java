package com.project.BugTracker.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

@Entity
@Table(name = "bugs", uniqueConstraints = { @UniqueConstraint(columnNames = { "token" }) })
public class BugModel {

	public enum Severity {
		Minor, Major, Critical, ShowsTopper
	}

	public enum Status {
		Open, InProgress, ToBeTested, Closed, ReOpen
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "token", unique = true, length = 13)
	private String token;
	@Column(name = "project_token", nullable = false)
	private String projectToken;
	@Column(name = "bug_id", length = 30)
	private String bugId;
	@Column(name = "bug_name")
	private String bugName;
	@Column(name = "description", columnDefinition = "TEXT")
	private String description;
	@Column(name = "reporter_token", length = 13)
	private String reporterToken;
	@Column(name = "assignee_token", length = 13)
	private String assigneeToken;
	@Column(name = "due_date")
	private LocalDate dueDate;
	@Enumerated(EnumType.STRING)
	private Severity severity;
	@Enumerated(EnumType.STRING)
	private Status status;
	@JsonIgnore
	@CreationTimestamp
	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;
	@JsonIgnore
	@Column(name = "deleted_at", nullable = true)
	private LocalDateTime deletedAt;

	public BugModel() {
		super();
	}

	public BugModel(int id, String token, String projectToken, String bugId, String bugName, String description,
			String reporterToken, String assigneeToken, LocalDate dueDate, Severity severity, Status status) {
		super();
		this.id = id;
		this.token = token;
		this.projectToken = projectToken;
		this.bugId = bugId;
		this.bugName = bugName;
		this.description = description;
		this.reporterToken = reporterToken;
		this.assigneeToken = assigneeToken;
		this.dueDate = dueDate;
		this.severity = severity;
		this.status = status;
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

	public String getProjectToken() {
		return projectToken;
	}

	public void setProjectToken(String projectToken) {
		this.projectToken = projectToken;
	}

	public String getBugId() {
		return bugId;
	}

	public void setBugId(String bugId) {
		this.bugId = bugId;
	}

	public String getBugName() {
		return bugName;
	}

	public void setBugName(String bugName) {
		this.bugName = bugName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getReporterToken() {
		return reporterToken;
	}

	public void setReporterToken(String reporterToken) {
		this.reporterToken = reporterToken;
	}

	public String getAssigneeToken() {
		return assigneeToken;
	}

	public void setAssigneeToken(String assigneeToken) {
		this.assigneeToken = assigneeToken;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}

	public Severity getSeverity() {
		return severity;
	}

	public void setSeverity(Severity severity) {
		this.severity = severity;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void markAsDeleted() {
		this.deletedAt = LocalDateTime.now();
	}

}
