package com.project.BugTracker.service.auth;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.project.BugTracker.config.jwt.JwtService;
import com.project.BugTracker.config.service.UserDetailImpl;
import com.project.BugTracker.dto.TokenDto;
import com.project.BugTracker.dto.auth.AdminSignUpDto;
import com.project.BugTracker.dto.auth.SignInDto;
import com.project.BugTracker.dto.auth.SignUpDto;
import com.project.BugTracker.model.AdminModel;
import com.project.BugTracker.model.BlackListedTokenModel;
import com.project.BugTracker.model.ManagerModel;
import com.project.BugTracker.model.StatusEnum;
import com.project.BugTracker.model.UserModel;
import com.project.BugTracker.repository.AdminRepository;
import com.project.BugTracker.repository.BlackListedTokenRepository;
import com.project.BugTracker.repository.ManagerRepository;
import com.project.BugTracker.repository.UserRepository;
import com.project.BugTracker.utils.CommonUtils;
import com.project.BugTracker.utils.MailService;
import com.project.BugTracker.wrapper.HttpResponse;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class AuthService {

	@Autowired
	CommonUtils utils;
	@Autowired
	MailService mail;
	@Autowired
	JwtService jwt;
	@Autowired
	PasswordEncoder passwordEncoder;
	@Autowired
	AdminRepository adminRepo;
	@Autowired
	ManagerRepository managerRepo;
	@Autowired
	UserRepository userRepo;
	@Autowired
	AuthenticationManager authenticationManager;
	@Autowired
	BlackListedTokenRepository blackListedTokenRepo;

	public ResponseEntity<HttpResponse> adminSignUp(AdminSignUpDto signupData) {
		try {
			AdminModel emailExists = adminRepo.findByEmail(signupData.getEmail()).orElse(null);
			if (emailExists != null) {
				return utils.response(400, "Email already Exists");
			}
			AdminModel admin = new AdminModel();
			String token;
			AdminModel tokenExists;
			do {
				token = utils.generateToken();
				tokenExists = adminRepo.findByToken(token).orElse(null);
			} while (tokenExists != null);
			String companySurname = signupData.getCompany_surname().replaceAll("\\s", "").toLowerCase();
//			String bugtrackerEmail = utils.generateEmail("", companySurname, "admin");
//			if (bugtrackerEmail == "error") {
//				return utils.response(400, "Something went wrong while generating bugtracker email");
//			}
			String password = passwordEncoder.encode(signupData.getPassword());
			admin.setCompanyName(signupData.getCompany_name());
			admin.setCompanysurname(signupData.getCompany_surname());
			admin.setEmail(signupData.getEmail());
			admin.setToken(token);
			admin.setBugTrackerEmail(signupData.getBugtracker_email());
			admin.setPassword(password);
			admin.setStatus(StatusEnum.Active);
			adminRepo.save(admin);
			return utils.response(200, "Admin Created Successfully");
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> adminSignIn(SignInDto signinData) {
		try {
			Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
					signinData.getBugtracker_email(), signinData.getPassword()));
			SecurityContextHolder.getContext().setAuthentication(authentication);
			String bearerToken = jwt.generateToken(authentication);
			UserDetailImpl authData = (UserDetailImpl) authentication.getPrincipal();

			AdminModel admin = adminRepo.findByBugtrackerEmail(authData.getUsername()).orElse(null);
			if (admin == null) {
				return utils.response(400, "Invalid Bugtracker Email");
			}
			List<Object> adminData = new ArrayList<>();
			Map<String, Object> data = new HashMap<>();
			data.put("token", admin.getToken());
			data.put("bearer_token", bearerToken);
			data.put("company_name", admin.getCompanyName());
			data.put("company_surname", admin.getCompanysurname());
			data.put("email", admin.getEmail());
			data.put("bugtracker_email", admin.getBugTrackerEmail());
			data.put("role", "admin");
			data.put("status", admin.getStatus());
			adminData.add(data);
			return utils.response(200, "Success", adminData);
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> showAdmin(int page, int size) {
		try {
			Pageable pageable = PageRequest.of(page, size);
			Page<AdminModel> data = adminRepo.findAllAdmin(pageable);
			return  utils.pageResponse(200, "Success", data);
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> managerSignUp(SignUpDto signupData) {
		try {
			ManagerModel emailExists = managerRepo.findByEmail(signupData.getEmail()).orElse(null);
			String company_surname = adminRepo.findByCompanySurname().orElse(null);
			if (emailExists != null) {
				return utils.response(400, "Email already Exists");
			}
			ManagerModel manager = new ManagerModel();
			String token;
			ManagerModel tokenExists;
			do {
				token = utils.generateToken();
				tokenExists = managerRepo.findByToken(token).orElse(null);
			} while (tokenExists != null);
			String companySurname = company_surname.replaceAll("\\s", "").toLowerCase();
			String bugtrackerEmail = utils.generateEmail(signupData.getName().replaceAll("\\s", "").toLowerCase(), companySurname, "manager");
			if (bugtrackerEmail == "error") {
				return utils.response(400, "Something went wrong while generating bugtracker email");
			}
			String generatedPassword = utils.generatePassword(signupData.getName());
			String password = passwordEncoder.encode(generatedPassword);
			manager.setName(signupData.getName());
			manager.setEmail(signupData.getEmail());
			manager.setToken(token);
			manager.setBugTrackerEmail(bugtrackerEmail);
			manager.setPassword(password);
			manager.setStatus(StatusEnum.Active);
			mail.sendMail(signupData.getEmail(), "Bug Tracker Credentials", bugtrackerEmail, generatedPassword, signupData.getName());
			managerRepo.save(manager);
			return utils.response(200, "Manager Created Successfully");
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> managerSignIn(SignInDto signinData) {
		try {
			Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
					signinData.getBugtracker_email(), signinData.getPassword()));
			SecurityContextHolder.getContext().setAuthentication(authentication);
			String bearerToken = jwt.generateToken(authentication);
			UserDetailImpl authData = (UserDetailImpl) authentication.getPrincipal();

			ManagerModel manager = managerRepo.findByBugtrackerEmail(authData.getUsername()).orElse(null);
			String company_surname = adminRepo.findByCompanySurname().orElse(null);
			if (manager == null) {
				return utils.response(400, "Invalid Bugtracker Email");
			}
			List<Object> managerData = new ArrayList<>();
			Map<String, Object> data = new HashMap<>();
			data.put("token", manager.getToken());
			data.put("name", manager.getName());
			data.put("bearer_token", bearerToken);
			data.put("company", company_surname);
			data.put("email", manager.getEmail());
			data.put("bugtracker_email", manager.getBugTrackerEmail());
			data.put("role", "manager");
			data.put("status", manager.getStatus());
			managerData.add(data);
			return utils.response(200, "Success", managerData);
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}
	
	public ResponseEntity<HttpResponse> showManager(int page, int size) {
		try {
			Pageable pageable = PageRequest.of(page, size);
			Page<ManagerModel> data = managerRepo.findAllManager(pageable);
			return  utils.pageResponse(200, "Success", data);
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> deleteManager(TokenDto data) {
		try {
			ManagerModel manager = managerRepo.findByToken(data.getToken()).orElse(null);
			if (manager == null) {
				return utils.response(400, "Manager not found");
			}
			manager.markAsDeleted();
			managerRepo.save(manager);
			return utils.response(200, "Manager deleted successfully");
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> userSignUp(SignUpDto signupData) {
		try {
			UserModel emailExists = userRepo.findByEmail(signupData.getEmail()).orElse(null);
			String company_surname = adminRepo.findByCompanySurname().orElse(null);
			if (emailExists != null) {
				return utils.response(400, "Email already Exists");
			}
			UserModel manager = new UserModel();
			String token;
			UserModel tokenExists;
			do {
				token = utils.generateToken();
				tokenExists = userRepo.findByToken(token).orElse(null);
			} while (tokenExists != null);
			String companySurname = company_surname.replaceAll("\\s", "").toLowerCase();
			String bugtrackerEmail = utils.generateEmail(signupData.getName().replaceAll("\\s", "").toLowerCase(), companySurname, "user");
			if (bugtrackerEmail == "error") {
				return utils.response(400, "Something went wrong while generating bugtracker email");
			}
			String generatedPassword = utils.generatePassword(signupData.getName());
			String password = passwordEncoder.encode(generatedPassword);
			manager.setName(signupData.getName());
			manager.setEmail(signupData.getEmail());
			manager.setToken(token);
			manager.setBugTrackerEmail(bugtrackerEmail);
			manager.setPassword(password);
			manager.setStatus(StatusEnum.Active);
			mail.sendMail(signupData.getEmail(), "Bug Tracker Credentials", bugtrackerEmail, generatedPassword, signupData.getName());
			userRepo.save(manager);
			return utils.response(200, "User Created Successfully");
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> userSignIn(SignInDto signinData) {
		try {
			Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
					signinData.getBugtracker_email(), signinData.getPassword()));
			SecurityContextHolder.getContext().setAuthentication(authentication);
			String bearerToken = jwt.generateToken(authentication);
			UserDetailImpl authData = (UserDetailImpl) authentication.getPrincipal();

			UserModel user = userRepo.findByBugtrackerEmail(authData.getUsername()).orElse(null);
			String company_surname = adminRepo.findByCompanySurname().orElse(null);
			if (user == null) {
				return utils.response(400, "Invalid Bugtracker Email");
			}
			List<Object> userData = new ArrayList<>();
			Map<String, Object> data = new HashMap<>();
			data.put("token", user.getToken());
			data.put("name", user.getName());
			data.put("bearer_token", bearerToken);
			data.put("email", user.getEmail());
			data.put("company", company_surname);
			data.put("bugtracker_email", user.getBugTrackerEmail());
			data.put("role", "user");
			data.put("status", user.getStatus());
			userData.add(data);
			return utils.response(200, "Success", userData);
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		} catch (Error er) {
			return utils.response(400, er.getMessage());
		}
	}
	
	public ResponseEntity<HttpResponse> showUser(int page, int size) {
		try {Pageable pageable = PageRequest.of(page, size);
		Page<UserModel> data = userRepo.findAllUser(pageable);
		return  utils.pageResponse(200, "Success", data);

		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}
	
	public ResponseEntity<HttpResponse> deleteUser(TokenDto data) {
		try {
			UserModel user = userRepo.findByToken(data.getToken()).orElse(null);
			if (user == null) {
				return utils.response(400, "Manager not found");
			}
			user.markAsDeleted();
			userRepo.save(user);
			return utils.response(200, "User deleted successfully");
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

	public ResponseEntity<HttpResponse> logout(HttpServletRequest request) {
		try {
			String authHeader = request.getHeader("Authorization");
			String username = null;
			String bearerToken = null;
			Date expiryDate = null;
			if (authHeader != null && authHeader.contains("Bearer ")) {
				bearerToken = authHeader.split(" ")[1].trim();
				username = jwt.extractUsername(bearerToken);
				expiryDate = jwt.extractExpiration(bearerToken);
			} else {
				return utils.response(401, "Authorization required");
			}
			BlackListedTokenModel blacklisted = new BlackListedTokenModel();
			blacklisted.setBearerToken(bearerToken);
			blacklisted.setExpiryDate(expiryDate);
			blackListedTokenRepo.save(blacklisted);
			return utils.response(200, "Logout Successfull");
		} catch (Exception ex) {
			return utils.response(400, ex.getMessage());
		}
	}

}
