package com.project.BugTracker.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

@Entity
@Table(name = "admins", uniqueConstraints = { @UniqueConstraint(columnNames = { "token" }) })
public class AdminModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "token", unique = true, length = 13)
	private String token;
	@Column(name = "company_name", length = 100)
	private String companyName;
	@Column(name = "company_surname", length = 50)
	private String companysurname;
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

	public AdminModel() {
		super();
	}

	public AdminModel(int id, String token, String companyName, String companysurname, String bugTrackerEmail,
			String password, String email, StatusEnum status) {
		super();
		this.id = id;
		this.token = token;
		this.companyName = companyName;
		this.companysurname = companysurname;
		this.bugTrackerEmail = bugTrackerEmail;
		this.password = password;
		this.email = email;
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

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getCompanysurname() {
		return companysurname;
	}

	public void setCompanysurname(String companysurname) {
		this.companysurname = companysurname;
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
