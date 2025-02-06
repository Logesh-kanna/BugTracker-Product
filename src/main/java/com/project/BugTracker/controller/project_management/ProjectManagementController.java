package com.project.BugTracker.controller.project_management;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.BugTracker.dto.TokenDto;
import com.project.BugTracker.dto.project_management.AddMemberDto;
import com.project.BugTracker.dto.project_management.CreateProjectDto;
import com.project.BugTracker.dto.project_management.ShowProjectDto;
import com.project.BugTracker.service.project_management.ProjectManagementService;
import com.project.BugTracker.wrapper.HttpResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("api/project")
public class ProjectManagementController {

	@Autowired
	ProjectManagementService projectManagementService;

	@PostMapping("create")
	@PreAuthorize("hasRole('MANAGER')")
	public ResponseEntity<HttpResponse> createProject(@Valid @RequestBody CreateProjectDto data) {
		return projectManagementService.createProject(data);
	}

	@PostMapping("show")
	public ResponseEntity<HttpResponse> showUserProjects(@Valid @RequestBody ShowProjectDto data) {
		return projectManagementService.showUserProjects(data.getPage(), data.getSize(), data.getMember_token());
	}

	@PostMapping("delete")
	@PreAuthorize("hasRole('MANAGER')")
	public ResponseEntity<HttpResponse> deleteProject(@Valid @RequestBody TokenDto data) {
		return projectManagementService.deleteProject(data);
	}
	
	@PostMapping("user/delete")
	@PreAuthorize("hasAnyRole('MANAGER', 'USER')")
	public ResponseEntity<HttpResponse> deleteMemberProject(@Valid @RequestBody AddMemberDto data) {
		return projectManagementService.deleteMemberProject(data);
	}
	
	@PostMapping("add/member")
	@PreAuthorize("hasRole('MANAGER')")
	public ResponseEntity<HttpResponse> addMember(@Valid @RequestBody AddMemberDto data) {
		return projectManagementService.addMember(data);
	}
	
	@PostMapping("show/manager")
	@PreAuthorize("hasRole('MANAGER')")
	public ResponseEntity<HttpResponse> showManage() {
		return projectManagementService.showManager();
	}
	
	@PostMapping("show/user")
	@PreAuthorize("hasRole('MANAGER')")
	public ResponseEntity<HttpResponse> showUser() {
		return projectManagementService.showUser();
	}

}
