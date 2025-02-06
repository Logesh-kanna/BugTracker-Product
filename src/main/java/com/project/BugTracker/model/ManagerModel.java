package com.project.BugTracker.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "managers", uniqueConstraints = { @UniqueConstraint(columnNames = {"token"}) })
public class ManagerModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "token", unique = true, length = 13)
	private String token;
	@Column(name = "name", length = 50)
	private String name;
	@Column(name = "bugtracker_email", length = 100)
	private String bugTrackerEmail;
	@JsonIgnore
	@Column(name = "password")
	private String password;
	@Column(name = "email", length = 100)
	private String email;
	@Enumerated(EnumType.STRING)
	private StatusEnum status;
	@JsonIgnore
	@CreationTimestamp
	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;
	@JsonIgnore
	@Column(name = "deleted_at", nullable = true)
	private LocalDateTime deletedAt;

	public ManagerModel() {
		super();
	}

	public ManagerModel(int id, String token, String name, String bugTrackerEmail, String password, String email, StatusEnum status,
			LocalDateTime createdAt, LocalDateTime deletedAt) {
		super();
		this.id = id;
		this.token = token;
		this.name = name;
		this.bugTrackerEmail = bugTrackerEmail;
		this.password = password;
		this.email = email;
		this.status = status;
		this.createdAt = createdAt;
		this.deletedAt = null;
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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	public String getBugTrackerEmail() {
		return bugTrackerEmail;
	}

	public void setBugTrackerEmail(String bugTrackerEmail) {
		this.bugTrackerEmail = bugTrackerEmail;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public StatusEnum getStatus() {
		return status;
	}

	public void setStatus(StatusEnum status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getDeletedAt() {
		return deletedAt;
	}

	public void markAsDeleted() {
		this.deletedAt = LocalDateTime.now();
	}

}
