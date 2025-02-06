package com.project.BugTracker.config.service;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.project.BugTracker.model.AdminModel;
import com.project.BugTracker.model.ManagerModel;
import com.project.BugTracker.model.UserModel;
import com.project.BugTracker.repository.AdminRepository;
import com.project.BugTracker.repository.ManagerRepository;
import com.project.BugTracker.repository.UserRepository;

@Service
public class UserDetailServiceImpl implements UserDetailsService {

	@Autowired
	AdminRepository adminRepo;
	@Autowired
	ManagerRepository managerRepo;
	@Autowired
	UserRepository userRepo;

	@Override
	public UserDetails loadUserByUsername(String email) {
		System.out.println(email);
		AdminModel admin = adminRepo.findByBugtrackerEmail(email).orElse(null);
		ManagerModel manager = managerRepo.findByBugtrackerEmail(email).orElse(null);
		UserModel user = userRepo.findByBugtrackerEmail(email).orElse(null);
		if (admin != null) {
			System.out.println("admin");
			UserDetailImpl userDetail = new UserDetailImpl(admin.getId(), admin.getToken(), admin.getBugTrackerEmail(),
					admin.getPassword(), Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
			return userDetail;
		} else if (manager != null) {
			System.out.println("manager");
			UserDetailImpl userDetail = new UserDetailImpl(manager.getId(), manager.getToken(), manager.getBugTrackerEmail(),
					manager.getPassword(), Collections.singletonList(new SimpleGrantedAuthority("ROLE_MANAGER")));
			return userDetail;
		} else if (user != null) {
			System.out.println("user");
			UserDetailImpl userDetail = new UserDetailImpl(user.getId(), user.getToken(), user.getBugTrackerEmail(),
					user.getPassword(), Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));
			return userDetail;
		}
		throw new UsernameNotFoundException("User not found for this email : " + email);
	}

}
