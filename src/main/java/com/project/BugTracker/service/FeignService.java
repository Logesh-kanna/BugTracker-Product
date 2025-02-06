package com.project.BugTracker.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.BugTracker.dto.CompanyNameDto;
import com.project.BugTracker.feign.BugTrackerAdminFeign;
import com.project.BugTracker.wrapper.DbCredentialWrapper;

@Service
public class FeignService {

	@Autowired
	BugTrackerAdminFeign bugTrackerAdminFeign;
	
	public DbCredentialWrapper getDbCredentials(CompanyNameDto data) {
		return bugTrackerAdminFeign.showCredentials(data);
	}
	
}
