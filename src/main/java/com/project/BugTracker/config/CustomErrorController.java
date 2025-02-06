package com.project.BugTracker.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.project.BugTracker.utils.CommonUtils;
import com.project.BugTracker.wrapper.HttpResponse;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class CustomErrorController implements ErrorController {

	@Autowired
	CommonUtils utils;
	
	@RequestMapping("/error")
    public ResponseEntity<HttpResponse> handleError(HttpServletRequest request) {
        String errorMessage = "Something went wrong!. Check every thing given correctly.";
        return utils.response(404, errorMessage);
    }
    
    public String getErrorPath() {
        return "/error";
    }
	
}
