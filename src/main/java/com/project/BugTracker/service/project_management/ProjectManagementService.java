package com.project.BugTracker.service.project_management;

import java.sql.Date;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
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
import com.project.BugTracker.dto.project_management.AddMemberDto;
import com.project.BugTracker.dto.project_management.CreateProjectDto;
import com.project.BugTracker.model.ManagerModel;
import com.project.BugTracker.model.ProjectMemberModel;
import com.project.BugTracker.model.ProjectModel;
import com.project.BugTracker.model.UserModel;
import com.project.BugTracker.repository.AddMemberRepository;
import com.project.BugTracker.repository.BugRepository;
import com.project.BugTracker.repository.ManagerRepository;
import com.project.BugTracker.repository.ProjectRepository;
import com.project.BugTracker.repository.UserRepository;
import com.project.BugTracker.utils.CommonUtils;
import com.project.BugTracker.wrapper.HttpResponse;
import com.project.BugTracker.wrapper.ProjectDataWrapper;

import jakarta.persistence.Tuple;

@Service
public class ProjectManagementService {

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
	AddMemberRepository addMemberRepo;

	public ResponseEntity<HttpResponse> createProject(CreateProjectDto data) {
		try {
			ProjectModel project = new ProjectModel();
			ManagerModel manager = managerRepo.findByToken(data.getManager_token()).orElse(null);
			if (manager == null) {
				return utils.response(400, "Manager not found!");
			}
			String token;
			ProjectModel tokenExists;
			do {
				token = utils.generateToken();
				tokenExists = projectRepo.findByToken(token).orElse(null);
			} while (tokenExists != null);
			String projectId = utils.generateProjectId(data.getProject_name());
			project.setToken(token);
			project.setProjectId(projectId);
			project.setManagerToken(manager.getToken());
			project.setProjectName(data.getProject_name());
			project.setDescription(data.getDescription());
			project.setStartDate(utils.formatDate(data.getStart_date()));
			project.setEndDate(utils.formatDate(data.getEnd_date()));
			ProjectMemberModel addMember = new ProjectMemberModel();
			addMember.setMemberToken(manager.getToken());
			addMember.setProjectToken(token);
			addMemberRepo.save(addMember);
			projectRepo.save(project);
			return utils.response(200, "Project created successfully");
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> showUserProjects(int page, int size, String memberToken) {
		try {
			Pageable pageable = PageRequest.of(page, size);
			Page<Tuple> data = addMemberRepo.findMemberProjects(pageable, memberToken);
			List<Object> responseData = new ArrayList<>();
			List<?> projectData = data.getContent().stream().map(project -> {
				ManagerModel manager = managerRepo.findByToken(project.get("manager_token", String.class)).orElse(null);
				String managerName = (manager != null) ? manager.getName() : "";
				Map<String, Object> mapData = new HashMap<>();
				mapData.put("token", project.get("token", String.class));
				mapData.put("project_id", project.get("project_id", String.class));
				mapData.put("project_name", project.get("project_name", String.class));
				mapData.put("manager_token", project.get("manager_token", String.class));
				mapData.put("manager_name", managerName);
				mapData.put("description", project.get("description", String.class));
				mapData.put("start_date", project.get("start_date", Date.class));
				mapData.put("end_date", project.get("end_date", Date.class));
				return mapData;
			}).collect(Collectors.toList());
			Map<String, Object> response = new HashMap<>();
			response.put("content", projectData);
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
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> deleteProject(TokenDto data) {
		try {
			ProjectModel project = projectRepo.findByToken(data.getToken()).orElse(null);
			if (project == null) {
				return utils.response(400, "Project not found");
			}
			List<ProjectMemberModel> projectMembers = addMemberRepo.findProject(data.getToken()).orElse(null);
			for (ProjectMemberModel projectMember : projectMembers) {
				projectMember.markAsDeleted();
				addMemberRepo.save(projectMember);
			}
			project.markAsDelete();
			projectRepo.save(project);
			return utils.response(200, "Deleted Successfully");
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> deleteMemberProject(AddMemberDto data) {
		try {
			ProjectMemberModel projectMemberData = addMemberRepo
					.findData(data.getProject_token(), data.getMember_token()).orElse(null);
			if (projectMemberData == null) {
				return utils.response(400, "This project was not found for this user");
			}
			projectMemberData.markAsDeleted();
			addMemberRepo.save(projectMemberData);
			return utils.response(200, "Project deleted successfully");
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> addMember(AddMemberDto data) {
		try {
			ProjectModel project = projectRepo.findByToken(data.getProject_token()).orElse(null);
			if (project == null) {
				return utils.response(400, "Project not found");
			}
			ProjectMemberModel alreadyExists = addMemberRepo.findData(data.getProject_token(), data.getMember_token())
					.orElse(null);
			if (alreadyExists != null) {
				return utils.response(400, "User already exists in this project");
			}
			UserModel user = userRepo.findByToken(data.getMember_token()).orElse(null);
			ManagerModel manager = managerRepo.findByToken(data.getMember_token()).orElse(null);
			if (user != null && manager != null) {
				return utils.response(400, "Member not found");
			}
			ProjectMemberModel projectMember = new ProjectMemberModel();
			projectMember.setProjectToken(data.getProject_token());
			projectMember.setMemberToken(data.getMember_token());
			addMemberRepo.save(projectMember);
			return utils.response(200, "Added Successfully");
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> showManager() {
		try {
			List<ManagerModel> manager = managerRepo.findAllManagerNames().orElse(null);
			return utils.response(200, "Success", manager);
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> showUser() {
		try {
			List<UserModel> user = userRepo.findAllUserNames().orElse(null);
			return utils.response(200, "Success", user);
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

}
