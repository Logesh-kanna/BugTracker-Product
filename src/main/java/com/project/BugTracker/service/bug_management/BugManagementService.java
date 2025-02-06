package com.project.BugTracker.service.bug_management;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.project.BugTracker.dto.TokenDto;
import com.project.BugTracker.dto.bug_management.ChangeAssigneeDto;
import com.project.BugTracker.dto.bug_management.ChangeStatusDto;
import com.project.BugTracker.dto.bug_management.CreateBugDto;
import com.project.BugTracker.model.BugImageModel;
import com.project.BugTracker.model.BugModel;
import com.project.BugTracker.model.BugModel.Severity;
import com.project.BugTracker.model.BugModel.Status;
import com.project.BugTracker.model.ManagerModel;
import com.project.BugTracker.model.ProjectMemberModel;
import com.project.BugTracker.model.ProjectModel;
import com.project.BugTracker.model.UserModel;
import com.project.BugTracker.repository.AddMemberRepository;
import com.project.BugTracker.repository.BugImagesRepository;
import com.project.BugTracker.repository.BugRepository;
import com.project.BugTracker.repository.ManagerRepository;
import com.project.BugTracker.repository.ProjectRepository;
import com.project.BugTracker.repository.UserRepository;
import com.project.BugTracker.utils.CommonUtils;
import com.project.BugTracker.wrapper.HttpResponse;

@Service
public class BugManagementService {

	@Autowired
	CommonUtils utils;
	@Autowired
	ProjectRepository projectRepo;
	@Autowired
	UserRepository userRepo;
	@Autowired
	ManagerRepository managerRepo;
	@Autowired
	BugRepository bugRepo;
	@Autowired
	BugImagesRepository bugImageRepo;
	@Autowired
	AddMemberRepository addMemberRepo;

	public ResponseEntity<HttpResponse> createBug(CreateBugDto data) {
		try {
			BugModel bug = new BugModel();
			// Generate Token
			String token;
			BugModel tokenExists;
			do {
				token = utils.generateToken();
				tokenExists = bugRepo.findByToken(token).orElse(null);
			} while (tokenExists != null);
			// Check project token
			ProjectModel project = projectRepo.findByToken(data.getProject_token()).orElse(null);
			if (project == null) {
				return utils.response(400, "Project not found");
			}
			// Generate Bug Id
			String bugId = utils.generateBugId(project.getProjectName());
			// Check assignee token
			ManagerModel assigneeManager = managerRepo.findByToken(data.getAssignee_token()).orElse(null);
			UserModel assigneeUser = userRepo.findByToken(data.getAssignee_token()).orElse(null);
			if (assigneeManager == null && assigneeUser == null) {
				return utils.response(400, "Assignee not found");
			}
			// Check reporter token
			ManagerModel reporterManager = managerRepo.findByToken(data.getReporter_token()).orElse(null);
			UserModel reporterUser = userRepo.findByToken(data.getReporter_token()).orElse(null);
			if (reporterManager == null && reporterUser == null) {
				return utils.response(400, "Reporter not found");
			}
			bug.setToken(token);
			bug.setBugId(bugId);
			bug.setBugName(data.getBug_name());
			bug.setDescription(data.getDescription());
			bug.setAssigneeToken(data.getAssignee_token());
			bug.setProjectToken(data.getProject_token());
			bug.setReporterToken(data.getReporter_token());
			switch (data.getStatus()) {
			case Open:
				bug.setStatus(Status.Open);
				break;
			case InProgress:
				bug.setStatus(Status.InProgress);
				break;
			case ToBeTested:
				bug.setStatus(Status.ToBeTested);
				break;
			case Closed:
				bug.setStatus(Status.Closed);
				break;
			case ReOpen:
				bug.setStatus(Status.ReOpen);
				break;
			}
			LocalDate dueDate = null;
			switch (data.getSeverity()) {
			case ShowsTopper:
				bug.setSeverity(Severity.ShowsTopper);
				dueDate = LocalDate.now().plusDays(2);
				break;
			case Critical:
				bug.setSeverity(Severity.Critical);
				dueDate = LocalDate.now().plusDays(5);
				break;
			case Major:
				bug.setSeverity(Severity.Major);
				dueDate = LocalDate.now().plusDays(14);
				break;
			case Minor:
				bug.setSeverity(Severity.Minor);
				dueDate = LocalDate.now().plusDays(30);
				break;
			}
			bug.setDueDate(dueDate);
			if (data.getImages() != null) {
				for (Object img : data.getImages()) {
					BugImageModel bugImg = new BugImageModel();
					bugImg.setBugToken(token);
					bugImg.setImage(img.toString());
					System.out.println(img.toString());
					bugImageRepo.save(bugImg);
				}
			} else {
				System.out.println("No Images");
			}
			bugRepo.save(bug);
			return utils.response(200, "Bug created successfully");
		} catch (Exception e) {
			return utils.response(400, e.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> showProjectBugs(int page, int size, String projectToken) {
		try {
			Pageable pageable = PageRequest.of(page, size);
			Page<BugModel> data = bugRepo.findAllBugsByProjectToken(pageable, projectToken);
			List<?> bugData = data.getContent().stream().map(bug -> {
				// Assignee
				UserModel userAssignee = userRepo.findByToken(bug.getAssigneeToken()).orElse(null);
				ManagerModel managerAssignee = managerRepo.findByToken(bug.getAssigneeToken()).orElse(null);
				String assigneeName = (userAssignee != null) ? userAssignee.getName()
						: (managerAssignee != null ? managerAssignee.getName() : "");
				// Reporter
				UserModel userReporter = userRepo.findByToken(bug.getReporterToken()).orElse(null);
				ManagerModel managerReporter = managerRepo.findByToken(bug.getReporterToken()).orElse(null);
				String reporterName = (userReporter != null) ? userReporter.getName()
						: (managerReporter != null ? managerReporter.getName() : "");
				// Project
				ProjectModel project = projectRepo.findByToken(bug.getProjectToken()).orElse(null);
				String projectName = (project != null) ? project.getProjectName() : "";
				Map<String, Object> bugs = new LinkedHashMap<String, Object>();
				bugs.put("token", bug.getToken());
				bugs.put("bug_id", bug.getBugId());
				bugs.put("bug_name", bug.getBugName());
				bugs.put("project_token", bug.getProjectToken());
				bugs.put("project_name", projectName);
				bugs.put("assignee_token", bug.getAssigneeToken());
				bugs.put("assignee_name", assigneeName);
				bugs.put("reporter_token", bug.getReporterToken());
				bugs.put("reporter_name", reporterName);
				bugs.put("severity", bug.getSeverity());
				bugs.put("status", bug.getStatus());
				bugs.put("created_date", bug.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
				bugs.put("due_date", bug.getDueDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
				return bugs;
			}).collect(Collectors.toList());
			List<Object> responseData = new ArrayList<>();
			Map<String, Object> response = new HashMap<>();
			response.put("content", bugData);
			response.put("pageable", data.getPageable());
			response.put("totalElements", data.getTotalElements());
			response.put("totalPages", data.getTotalPages());
			response.put("currentPage", data.getNumber());
			response.put("size", data.getSize());
			response.put("numberOfElements", data.getNumberOfElements());
			response.put("first", data.isFirst());
			response.put("last", data.isLast());
			responseData.add(response);
			return utils.response(200, "Success", responseData);
		} catch (Exception e) {
			return utils.response(400, e.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> showUserBugs(int page, int size, String assigneetoken) {
		try {
			Pageable pageable = PageRequest.of(page, size);
			Page<BugModel> data = bugRepo.findAllBugsByAssigneeToken(pageable, assigneetoken);
			List<?> bugData = data.getContent().stream().map(bug -> {
				// Assignee
				UserModel userAssignee = userRepo.findByToken(bug.getAssigneeToken()).orElse(null);
				ManagerModel managerAssignee = managerRepo.findByToken(bug.getAssigneeToken()).orElse(null);
				String assigneeName = (userAssignee != null) ? userAssignee.getName()
						: (managerAssignee != null ? managerAssignee.getName() : "");
				// Reporter
				UserModel userReporter = userRepo.findByToken(bug.getReporterToken()).orElse(null);
				ManagerModel managerReporter = managerRepo.findByToken(bug.getReporterToken()).orElse(null);
				String reporterName = (userReporter != null) ? userReporter.getName()
						: (managerReporter != null ? managerReporter.getName() : "");
				// Project
				ProjectModel project = projectRepo.findByToken(bug.getProjectToken()).orElse(null);
				String projectName = (project != null) ? project.getProjectName() : "";
				Map<String, Object> bugs = new LinkedHashMap<String, Object>();
				bugs.put("token", bug.getToken());
				bugs.put("bug_id", bug.getBugId());
				bugs.put("bug_name", bug.getBugName());
				bugs.put("project_token", bug.getProjectToken());
				bugs.put("project_name", projectName);
				bugs.put("assignee_token", bug.getAssigneeToken());
				bugs.put("assignee_name", assigneeName);
				bugs.put("reporter_token", bug.getReporterToken());
				bugs.put("reporter_name", reporterName);
				bugs.put("severity", bug.getSeverity());
				bugs.put("status", bug.getStatus());
				bugs.put("created_date", bug.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
				bugs.put("due_date", bug.getDueDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
				return bugs;
			}).collect(Collectors.toList());
			List<Object> responseData = new ArrayList<>();
			Map<String, Object> response = new HashMap<>();
			response.put("content", bugData);
			response.put("pageable", data.getPageable());
			response.put("totalElements", data.getTotalElements());
			response.put("totalPages", data.getTotalPages());
			response.put("currentPage", data.getNumber());
			response.put("size", data.getSize());
			response.put("numberOfElements", data.getNumberOfElements());
			response.put("first", data.isFirst());
			response.put("last", data.isLast());
			responseData.add(response);
			return utils.response(200, "Success", responseData);
		} catch (Exception e) {
			return utils.response(400, e.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> showBugInfo(TokenDto data) {
		try {
			BugModel bug = bugRepo.findByToken(data.getToken()).orElse(null);
			if (bug == null) {
				return utils.response(400, "Bug not found");
			}
			// Assignee
			UserModel userAssignee = userRepo.findByToken(bug.getAssigneeToken()).orElse(null);
			ManagerModel managerAssignee = managerRepo.findByToken(bug.getAssigneeToken()).orElse(null);
			String assigneeName = (userAssignee != null) ? userAssignee.getName()
					: (managerAssignee != null ? managerAssignee.getName() : "");
			// Reporter
			UserModel userReporter = userRepo.findByToken(bug.getReporterToken()).orElse(null);
			ManagerModel managerReporter = managerRepo.findByToken(bug.getReporterToken()).orElse(null);
			String reporterName = (userReporter != null) ? userReporter.getName()
					: (managerReporter != null ? managerReporter.getName() : "");
			// Project Name
			ProjectModel project = projectRepo.findByToken(bug.getProjectToken()).orElse(null);
			String projectName = (project != null) ? project.getProjectName() : "";
			List<Object> budInfo = new ArrayList<>();
			Map<String, Object> bugs = new LinkedHashMap<String, Object>();
			bugs.put("token", bug.getToken());
			bugs.put("bug_id", bug.getBugId());
			bugs.put("bug_name", bug.getBugName());
			bugs.put("description", bug.getDescription());
			bugs.put("project_token", bug.getProjectToken());
			bugs.put("project_name", projectName);
			bugs.put("assignee_token", bug.getAssigneeToken());
			bugs.put("assignee_name", assigneeName);
			bugs.put("reporter_token", bug.getReporterToken());
			List<BugImageModel> bugImgs = bugImageRepo.findByBugToken(data.getToken()).orElse(null);
			int i = 0;
			// Img
			if (bugImgs != null) {
				for (BugImageModel img : bugImgs) {
					i++;
					bugs.put("image" + i, img.getImage());
				}
			}
			bugs.put("imageLength", i);
			bugs.put("reporter_name", reporterName);
			bugs.put("severity", bug.getSeverity());
			bugs.put("status", bug.getStatus());
			bugs.put("created_date", bug.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
			bugs.put("due_date", bug.getDueDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
			budInfo.add(bugs);
			return utils.response(200, "Success", budInfo);
		} catch (Exception e) {
			return utils.response(400, e.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> changeStatus(ChangeStatusDto data) {
		try {
			BugModel bug = bugRepo.findByToken(data.getBug_token()).orElse(null);
			if (bug == null) {
				return utils.response(400, "Bug not found");
			}
			if (!bug.getAssigneeToken().equals(data.getAssignee_token())) {
				return utils.response(400, "Only bug assignee can change the status");
			}
			switch (data.getStatus()) {
			case Open:
				bug.setStatus(Status.Open);
				break;
			case InProgress:
				bug.setStatus(Status.InProgress);
				break;
			case ToBeTested:
				bug.setStatus(Status.ToBeTested);
				break;
			case Closed:
				bug.setStatus(Status.Closed);
				break;
			case ReOpen:
				bug.setStatus(Status.ReOpen);
				break;
			}
			bugRepo.save(bug);
			return utils.response(200, "Status changed successfully");
		} catch (Exception e) {
			return utils.response(400, e.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> changeAssignee(ChangeAssigneeDto data) {
		try {
			BugModel bug = bugRepo.findByToken(data.getBug_token()).orElse(null);
			if (bug == null) {
				return utils.response(400, "Bug not found");
			}
			// Assignee
			UserModel userAssignee = userRepo.findByToken(bug.getAssigneeToken()).orElse(null);
			ManagerModel managerAssignee = managerRepo.findByToken(bug.getAssigneeToken()).orElse(null);
			if (userAssignee == null && managerAssignee == null) {
				return utils.response(400, "Assignee not found");
			}
			bug.setAssigneeToken(data.getAssignee_token());
			bugRepo.save(bug);
			return utils.response(200, "Assignee changed successfully");
		} catch (Exception e) {
			return utils.response(400, e.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> getProjectUser(TokenDto data) {
		try {
			List<ProjectMemberModel> projectMember = addMemberRepo.findProject(data.getToken()).orElse(null);
			List<?> members = projectMember.stream().map(project -> {
				ManagerModel manager = managerRepo.findByToken(project.getMemberToken()).orElse(null);
				UserModel user = userRepo.findByToken(project.getMemberToken()).orElse(null);
				if (manager != null) {
					Map<String, Object> memberData = new HashMap<>();
					memberData.put("token", manager.getToken());
					memberData.put("name", manager.getName());
					return memberData;
				} else if (user != null) {
					Map<String, Object> memberData = new HashMap<>();
					memberData.put("token", user.getToken());
					memberData.put("name", user.getName());
					return memberData;
				} else {
					return new HashMap<>();
				}
			}).collect(Collectors.toList());
			return utils.response(200, "Success", members);
		} catch (Exception e) {
			return utils.response(400, e.getMessage());
		}
	}
	
	public ResponseEntity<HttpResponse> dashboardInfo(TokenDto data) {
		try {
			int projectCount = addMemberRepo.getProjectCount(data.getToken()).orElse(0);
			int statusOpen = bugRepo.getStatusOpen(data.getToken()).orElse(0);
			int statusInProgress = bugRepo.getStatusInProgress(data.getToken()).orElse(0);
			int statusToBeTested = bugRepo.getStatusToBeTested(data.getToken()).orElse(0);
			int statusClosed = bugRepo.getStatusClosed(data.getToken()).orElse(0);
			int statusReOpen = bugRepo.getStatusReOpen(data.getToken()).orElse(0);
			int severityMinor = bugRepo.getSeverityMinor(data.getToken()).orElse(0);
			int severityMajor = bugRepo.getSeverityMajor(data.getToken(), "Major").orElse(0);
			int severityCritical = bugRepo.getSeverityCritical(data.getToken()).orElse(0);
			int severityShowsTopper = bugRepo.getSeverityShowsTopper(data.getToken()).orElse(0);
			List<Object> response = new ArrayList<>();
			Map<String, Object> responseData = new HashMap<>();
			responseData.put("project", projectCount);
			responseData.put("status_open", statusOpen);
			responseData.put("status_closed", statusClosed);
			Map<String, Object> statusData = new HashMap<>();
			statusData.put("open", statusOpen);
			statusData.put("in_progress", statusInProgress);
			statusData.put("to_be_tested", statusToBeTested);
			statusData.put("closed", statusClosed);
			statusData.put("reopen", statusReOpen);
			Map<String, Object> severityData = new HashMap<>();
			severityData.put("minor", severityMinor);
			severityData.put("major", severityMajor);
			severityData.put("critical", severityCritical);
			severityData.put("shows_topper", severityShowsTopper);
			responseData.put("status", statusData);
			responseData.put("severity", severityData);
			response.add(responseData);
			return utils.response(200, "Success", response);
		} catch (Exception e) {
			return utils.response(400, e.getMessage());
		}
	}

}
