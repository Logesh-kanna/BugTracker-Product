package com.project.BugTracker.controller.bug_managemenr;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.BugTracker.dto.TokenDto;
import com.project.BugTracker.dto.bug_management.ChangeAssigneeDto;
import com.project.BugTracker.dto.bug_management.ChangeStatusDto;
import com.project.BugTracker.dto.bug_management.CreateBugDto;
import com.project.BugTracker.dto.bug_management.ShowProjectBugsDto;
import com.project.BugTracker.dto.bug_management.ShowUserBugsDto;
import com.project.BugTracker.service.bug_management.BugManagementService;
import com.project.BugTracker.wrapper.HttpResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("api/bug")
public class BugManagementController {

	@Autowired
	BugManagementService bugManagementService;

	@PostMapping("create")
	public ResponseEntity<HttpResponse> createBug(@Valid @RequestBody CreateBugDto data) {
		return bugManagementService.createBug(data);
	}

	@PostMapping("show_project_bugs")
	public ResponseEntity<HttpResponse> showProjectBugs(@Valid @RequestBody ShowProjectBugsDto data) {
		return bugManagementService.showProjectBugs(data.getPage(), data.getSize(), data.getProject_token());
	}

	@PostMapping("show_user_bugs")
	public ResponseEntity<HttpResponse> showUserBugs(@Valid @RequestBody ShowUserBugsDto data) {
		return bugManagementService.showUserBugs(data.getPage(), data.getSize(), data.getAssignee_token());
	}

	@PostMapping("info")
	public ResponseEntity<HttpResponse> showBugInfo(@Valid @RequestBody TokenDto data) {
		return bugManagementService.showBugInfo(data);
	}

	@PostMapping("change_status")
	public ResponseEntity<HttpResponse> changeStatus(@Valid @RequestBody ChangeStatusDto data) {
		return bugManagementService.changeStatus(data);
	}

	@PostMapping("change_assignee")
	public ResponseEntity<HttpResponse> changeAssignee(@Valid @RequestBody ChangeAssigneeDto data) {
		return bugManagementService.changeAssignee(data);
	}
	
	@PostMapping("project_user")
	public ResponseEntity<HttpResponse> getProjectUser(@Valid @RequestBody TokenDto data) {
		return bugManagementService.getProjectUser(data);
	}

}
