package com.project.BugTracker.model;

import java.time.LocalDateTime;
import java.util.Date;

import org.hibernate.annotations.CurrentTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "black_listed_token")
public class BlackListedTokenModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "bearer_token")
	private String bearerToken;
	@Column(name = "expiry_date")
	private Date expiryDate;
	@CurrentTimestamp
	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;

	public BlackListedTokenModel() {
		super();
	}

	public BlackListedTokenModel(int id, String bearerToken, Date expiryDate) {
		super();
		this.id = id;
		this.bearerToken = bearerToken;
		this.expiryDate = expiryDate;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getBearerToken() {
		return bearerToken;
	}

	public void setBearerToken(String bearerToken) {
		this.bearerToken = bearerToken;
	}

	public Date getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(Date expiryDate) {
		this.expiryDate = expiryDate;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

}
