package com.project.BugTracker.wrapper;

public class DbCredentialWrapper {

	private String id;
	private String db_name;
	private String db_username;
	private String db_password;

	public DbCredentialWrapper(String id, String db_name, String db_username, String db_password) {
		super();
		this.id = id;
		this.db_name = db_name;
		this.db_username = db_username;
		this.db_password = db_password;
	}

	public DbCredentialWrapper() {
		super();
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDb_name() {
		return db_name;
	}

	public void setDb_name(String db_name) {
		this.db_name = db_name;
	}

	public String getDb_username() {
		return db_username;
	}

	public void setDb_username(String db_username) {
		this.db_username = db_username;
	}

	public String getDb_password() {
		return db_password;
	}

	public void setDb_password(String db_password) {
		this.db_password = db_password;
	}

}
