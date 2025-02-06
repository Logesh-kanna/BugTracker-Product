package com.project.BugTracker.model;

import jakarta.persistence.*;

@Entity
@Table(name = "project_status")
public class ProjectStatusModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int Id;
	@OneToOne
	@JoinColumn(name = "project_token", referencedColumnName = "token", nullable = false)
	private ProjectModel projectToken;
	@Column(name = "status")
	private int status;
	
}
