package com.project.BugTracker.config.dbConfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.project.BugTracker.config.jwt.JwtAuthenticationFilter;

@Configuration
public class FilterConfig {

    @Autowired
    private DynamicDataSourceFilter dynamicDataSourceFilter;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public FilterRegistrationBean<DynamicDataSourceFilter> dynamicDataSourceFilterRegistration() {
        FilterRegistrationBean<DynamicDataSourceFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(dynamicDataSourceFilter); // Set the Dynamic DataSource filter
        registrationBean.addUrlPatterns("/**"); // Apply to all URLs
        registrationBean.setOrder(1); // Set order to 1, so it runs first
        System.out.println("1");
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilterRegistration() {
        FilterRegistrationBean<JwtAuthenticationFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(jwtAuthenticationFilter); // Set the JWT Authentication filter
        registrationBean.addUrlPatterns("/**"); // Apply to all URLs
        registrationBean.setOrder(2); // Set order to 2, so it runs after DynamicDataSourceFilter
        System.out.println("2");
        return registrationBean;
    }
}

