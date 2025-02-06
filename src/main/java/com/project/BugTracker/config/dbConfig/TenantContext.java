package com.project.BugTracker.config.dbConfig;

public class TenantContext {

	private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

	public static void setCurrentTenant(String dynamicDataSource) {
		CURRENT_TENANT.set(dynamicDataSource);
	}

	public static String getCurrentTenant() {
		return CURRENT_TENANT.get();
	}

	public static void clear() {
		CURRENT_TENANT.remove();
	}

}
