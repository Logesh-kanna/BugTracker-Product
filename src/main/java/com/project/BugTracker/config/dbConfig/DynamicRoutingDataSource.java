package com.project.BugTracker.config.dbConfig;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

public class DynamicRoutingDataSource extends AbstractRoutingDataSource {

	@Override
	protected Object determineCurrentLookupKey() {
		System.out.println("Current Tenant ID: " + TenantContext.getCurrentTenant());
		return TenantContext.getCurrentTenant();
	}

}
