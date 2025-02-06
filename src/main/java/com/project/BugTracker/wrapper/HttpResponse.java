package com.project.BugTracker.wrapper;

import java.util.List;

import org.springframework.data.domain.Page;

import com.fasterxml.jackson.annotation.JsonInclude;

public class HttpResponse {

	private int status;
	private String message;
	@JsonInclude(JsonInclude.Include.NON_NULL)
	private List<?> data;
	@JsonInclude(JsonInclude.Include.NON_NULL)
	private Page<?> pageData;

	public HttpResponse(int status, String message, List<?> data) {
		super();
		this.status = status;
		this.message = message;
		this.data = data;
	}

	public HttpResponse(int status, String message, Page<?> pageData) {
		super();
		this.status = status;
		this.message = message;
		this.pageData = pageData;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public List<?> getData() {
		return data;
	}

	public void setData(List<?> data) {
		this.data = data;
	}

	public Page<?> getPageData() {
		return pageData;
	}

	public void setPageData(Page<?> pageData) {
		this.pageData = pageData;
	}

}
