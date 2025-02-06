package com.project.BugTracker.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.project.BugTracker.dto.CompanyNameDto;
import com.project.BugTracker.wrapper.DbCredentialWrapper;

import jakarta.validation.Valid;

@FeignClient("BUGTRACKER-ADMIN")
public interface BugTrackerAdminFeign {

	@PostMapping("show/db_credentials")
	DbCredentialWrapper showCredentials(@Valid @RequestBody CompanyNameDto data);
	
}
