package com.project.BugTracker.config.jwt;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import com.project.BugTracker.config.service.UserDetailServiceImpl;
import com.project.BugTracker.model.AdminModel;
import com.project.BugTracker.model.BlackListedTokenModel;
import com.project.BugTracker.model.ManagerModel;
import com.project.BugTracker.model.UserModel;
import com.project.BugTracker.repository.AdminRepository;
import com.project.BugTracker.repository.BlackListedTokenRepository;
import com.project.BugTracker.repository.ManagerRepository;
import com.project.BugTracker.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component("customJwtAuthenticationFilter")
@Order(2) 
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	@Autowired
	JwtService jwt;
	@Autowired
	UserDetailServiceImpl userDetailService;
	@Autowired
	AdminRepository adminRepo;
	@Autowired
	ManagerRepository managerRepo;
	@Autowired
	UserRepository userRepo;
	@Autowired
	BlackListedTokenRepository blackListedTokenRepo;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		System.out.println("JWT Authentication Filter Triggered"); 
		String authHeader = request.getHeader("Authorization");
		String username = null;
		String token = null;

		if (authHeader != null && authHeader.contains("Bearer ")) {
			token = authHeader.split(" ")[1].trim();
			username = jwt.extractUsername(token);
		}

		BlackListedTokenModel blackListedToken = blackListedTokenRepo.findByBearerToken(token).orElse(null);

		if (username != null && SecurityContextHolder.getContext().getAuthentication() == null
				&& blackListedToken == null) {
			UserDetails userDetails = userDetailService.loadUserByUsername(username);
			AdminModel admin = adminRepo.findByBugtrackerEmail(username).orElse(null);
			ManagerModel manager = managerRepo.findByBugtrackerEmail(username).orElse(null);
			UserModel user = userRepo.findByBugtrackerEmail(username).orElse(null);
			String email = null;
			if (admin != null) {
				email = admin.getBugTrackerEmail();
			} else if (manager != null) {
				email = manager.getBugTrackerEmail();
			} else if (user != null) {
				email = user.getBugTrackerEmail();
			} else {
				email = "";
				System.out.println("Data not found");
			}
			if (jwt.validToken(token, email)) {
				UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails,
						null, userDetails.getAuthorities());
				authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
				SecurityContextHolder.getContext().setAuthentication(authToken);
			}
		}
		filterChain.doFilter(request, response);
	}

}
