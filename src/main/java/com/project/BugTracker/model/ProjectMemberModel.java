package com.project.BugTracker.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

@Entity
@Table(name = "project_members")
public class ProjectMemberModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "project_token", length = 13)
	private String projectToken;
	@Column(name = "member_token", length = 13)
	private String memberToken;
	@JsonIgnore
	@CreationTimestamp
	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;
	@JsonIgnore
	@Column(name = "deleted_at", nullable = true)
	private LocalDateTime deletedAt;

	public ProjectMemberModel(int id, String projectToken, String memberToken) {
		super();
		this.id = id;
		this.projectToken = projectToken;
		this.memberToken = memberToken;
	}

	public ProjectMemberModel() {
		super();
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getProjectToken() {
		return projectToken;
	}

	public void setProjectToken(String projectToken) {
		this.projectToken = projectToken;
	}

	public String getMemberToken() {
		return memberToken;
	}

	public void setMemberToken(String memberToken) {
		this.memberToken = memberToken;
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
