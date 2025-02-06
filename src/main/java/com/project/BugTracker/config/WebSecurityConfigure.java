package com.project.BugTracker.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.client.RestTemplate;

import com.project.BugTracker.config.dbConfig.DynamicDataSourceFilter;
import com.project.BugTracker.config.jwt.JwtAuthenticationFilter;
import com.project.BugTracker.config.service.UserDetailServiceImpl;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, prePostEnabled = true)
@ServletComponentScan
public class WebSecurityConfigure {

	@Autowired
	ErrorHandling errorHandler;
	@Autowired
	CustomErrorController customError;
	@Autowired
	DynamicDataSourceFilter dynamicDataSourceFilter;
	@Autowired
	JwtAuthenticationFilter jwtAuthenticationFilter;
	@Autowired
	UserDetailServiceImpl userDetailService;

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.cors(Customizer.withDefaults()).csrf(csrf -> csrf.disable())
				.authorizeHttpRequests(
						auth -> auth.requestMatchers("/api/auth/**", "/").permitAll().anyRequest().authenticated())
				.exceptionHandling(error -> error.authenticationEntryPoint(errorHandler).accessDeniedPage("/error"));
		http.addFilterBefore(dynamicDataSourceFilter, UsernamePasswordAuthenticationFilter.class)
				.addFilterAfter(jwtAuthenticationFilter, DynamicDataSourceFilter.class);
		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public DaoAuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
		authenticationProvider.setUserDetailsService(userDetailService);
		authenticationProvider.setPasswordEncoder(passwordEncoder());
		return authenticationProvider;
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfiguration) throws Exception {
		return authConfiguration.getAuthenticationManager();
	}

	@Bean
	@LoadBalanced // Enables client-side load balancing with Eureka
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}

}
