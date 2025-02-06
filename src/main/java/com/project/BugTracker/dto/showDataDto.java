package com.project.BugTracker.dto;

public class showDataDto {

	private int page = 0;
	private int size = 10;

	public showDataDto(int page, int size) {
		super();
		this.page = page;
		this.size = size;
	}

	public showDataDto() {
		super();
	}

	public int getPage() {
		return page;
	}

	public void setPage(int page) {
		this.page = page;
	}

	public int getSize() {
		return size;
	}

	public void setSize(int size) {
		this.size = size;
	}

}
