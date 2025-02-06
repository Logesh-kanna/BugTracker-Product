package com.project.BugTracker.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.project.BugTracker.config.dbConfig.DynamicDataSourceFilter;
import com.project.BugTracker.config.jwt.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

	@Autowired
	DynamicDataSourceFilter dynamicDataSourceFilter;
	@Autowired
	JwtAuthenticationFilter jwtAuthenticationFilter;
	@Autowired
	ErrorHandling errorHandler;

	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable()).authorizeHttpRequests(
				auth -> auth.requestMatchers("/api/auth/**", "/").permitAll().anyRequest().authenticated());
		http.addFilterBefore(dynamicDataSourceFilter, UsernamePasswordAuthenticationFilter.class);
		http.addFilterBefore(jwtAuthenticationFilter, DynamicDataSourceFilter.class);
		http.exceptionHandling(error -> error.authenticationEntryPoint(errorHandler).accessDeniedPage("/error"));
		return http.build();
	}
}
