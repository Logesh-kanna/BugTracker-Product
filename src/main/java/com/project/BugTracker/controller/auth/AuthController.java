package com.project.BugTracker.controller.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.BugTracker.config.dbConfig.DataSourceConfig;
import com.project.BugTracker.dto.TokenDto;
import com.project.BugTracker.dto.showDataDto;
import com.project.BugTracker.dto.auth.AdminSignUpDto;
import com.project.BugTracker.dto.auth.SignInDto;
import com.project.BugTracker.dto.auth.SignUpDto;
import com.project.BugTracker.service.auth.AuthService;
import com.project.BugTracker.service.bug_management.BugManagementService;
import com.project.BugTracker.utils.CommonUtils;
import com.project.BugTracker.wrapper.HttpResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("api/auth")
public class AuthController {

	@Autowired
	AuthService authService;
	@Autowired
	BugManagementService bugManagementService;
	@Autowired
	DataSourceConfig dataSourceCnfig;

	@PostMapping("admin/signup")
	public ResponseEntity<HttpResponse> adminSignUp(@Valid @RequestBody AdminSignUpDto signupData) {
//		dataSourceCnfig.initializeDataSources();
		return authService.adminSignUp(signupData);
	}

	@PostMapping("admin/signin")
	public ResponseEntity<HttpResponse> adminSignIn(@Valid @RequestBody SignInDto signinData) {
		return authService.adminSignIn(signinData);
	}

	@PostMapping("admin/show")
	@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
	public ResponseEntity<HttpResponse> showAdmin(@Valid @RequestBody showDataDto data) {
		return authService.showAdmin(data.getPage(), data.getSize());
	}

	@PostMapping("manager/signup")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<HttpResponse> managerSignUp(@Valid @RequestBody SignUpDto signupData) {
		return authService.managerSignUp(signupData);
	}

	@PostMapping("manager/signin")
	public ResponseEntity<HttpResponse> managerSignIn(@Valid @RequestBody SignInDto signinData) {
		return authService.managerSignIn(signinData);
	}

	@PostMapping("manager/show")
	@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
	public ResponseEntity<HttpResponse> showManager(@Valid @RequestBody showDataDto data) {
		return authService.showManager(data.getPage(), data.getSize());
	}

	@PostMapping("manager/delete")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<HttpResponse> deleteManager(@Valid @RequestBody TokenDto data) {
		return authService.deleteManager(data);
	}

	@PostMapping("user/signup")
	@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
	public ResponseEntity<HttpResponse> userSignUp(@Valid @RequestBody SignUpDto signupData) {
		return authService.userSignUp(signupData);
	}

	@PostMapping("user/signin")
	public ResponseEntity<HttpResponse> userSignIn(@Valid @RequestBody SignInDto signinData) {
		return authService.userSignIn(signinData);
	}

	@PostMapping("user/show")
	@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
	public ResponseEntity<HttpResponse> showUser(@Valid @RequestBody showDataDto data) {
		return authService.showUser(data.getPage(), data.getSize());
	}

	@PostMapping("user/delete")
	@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
	public ResponseEntity<HttpResponse> deleteUser(@Valid @RequestBody TokenDto data) {
		return authService.deleteUser(data);
	}
	
	@PostMapping("dashboard")
	public ResponseEntity<HttpResponse> dashboardInfo(@Valid @RequestBody TokenDto data) {
		return bugManagementService.dashboardInfo(data);
	}

	@PostMapping("logout")
	@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
	public ResponseEntity<HttpResponse> logout(HttpServletRequest request) {
		return authService.logout(request);
	}

	@GetMapping("feign/get")
	public String getData() {
		return "Api hitted";
	}
	
}
