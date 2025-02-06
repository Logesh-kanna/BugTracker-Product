package com.project.BugTracker.model;

import jakarta.persistence.*;

@Entity
@Table(name = "bug_images")
public class BugImageModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "bug_token", length = 13)
	private String bugToken;
	@Column(name = "image")
	private String image;

	public BugImageModel(int id, String bugToken, String image) {
		super();
		this.id = id;
		this.bugToken = bugToken;
		this.image = image;
	}

	public BugImageModel() {
		super();
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getBugToken() {
		return bugToken;
	}

	public void setBugToken(String bugToken) {
		this.bugToken = bugToken;
	}

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

}
