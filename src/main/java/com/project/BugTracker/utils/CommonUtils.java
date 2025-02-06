package com.project.BugTracker.utils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Random;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.project.BugTracker.model.AdminModel;
import com.project.BugTracker.model.BugModel;
import com.project.BugTracker.model.ManagerModel;
import com.project.BugTracker.model.ProjectModel;
import com.project.BugTracker.model.UserModel;
import com.project.BugTracker.repository.AdminRepository;
import com.project.BugTracker.repository.BugRepository;
import com.project.BugTracker.repository.ManagerRepository;
import com.project.BugTracker.repository.ProjectRepository;
import com.project.BugTracker.repository.UserRepository;
import com.project.BugTracker.wrapper.HttpResponse;

@Component
public class CommonUtils {

	@Autowired
	AdminRepository adminRepo;
	@Autowired
	ManagerRepository managerRepo;
	@Autowired
	UserRepository userRepo;
	@Autowired
	ProjectRepository projectRepo;
	@Autowired
	BugRepository bugRepo;

	public String generateToken() {
		final String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
		Random random = new Random();
		StringBuilder token = new StringBuilder();
		for (int i = 0; i < 12; i++) {
			int index = random.nextInt(alphabet.length());
			token.append(alphabet.charAt(index));
		}
		return token.toString();
	}

	public ResponseEntity<HttpResponse> response(int status, String message, List<?> data) {
		HttpResponse response = new HttpResponse(status, message, data);
		return new ResponseEntity<HttpResponse>(response, HttpStatusCode.valueOf(status));
	}

	public ResponseEntity<HttpResponse> response(int status, String message) {
		List<?> data = new ArrayList<>();
		HttpResponse response = new HttpResponse(status, message, data);
		return new ResponseEntity<HttpResponse>(response, HttpStatusCode.valueOf(status));
	}

	public ResponseEntity<HttpResponse> pageResponse(int status, String message, Page<?> data) {
		HttpResponse response = new HttpResponse(status, message, data);
		return new ResponseEntity<HttpResponse>(response, HttpStatusCode.valueOf(status));
	}

	public String generateEmail(String name, String companyName, String role) {
		if (role == "admin") {
			AdminModel adminExists;
			int num = 0;
			String bugTrackerEmail;
			do {
				if (num == 0) {
					bugTrackerEmail = "admin" + "@" + companyName + ".com";
				} else {
					bugTrackerEmail = "admin" + num + "@" + companyName + ".com";
				}
				adminExists = adminRepo.findByBugtrackerEmail(bugTrackerEmail).orElse(null);
				num++;
			} while (adminExists != null);
			return bugTrackerEmail;
		} else if (role == "manager") {
			ManagerModel managerExists;
			int num = 0;
			String bugTrackerEmail;
			do {
				if (num == 0) {
					bugTrackerEmail = name + "@" + companyName + ".com";
				} else {
					bugTrackerEmail = name + num + "@" + companyName + ".com";
				}
				managerExists = managerRepo.findByBugtrackerEmail(bugTrackerEmail).orElse(null);
				num++;
			} while (managerExists != null);
			return bugTrackerEmail;
		} else if (role == "user") {
			UserModel userExists;
			int num = 0;
			String bugTrackerEmail;
			do {
				if (num == 0) {
					bugTrackerEmail = name + "@" + companyName + ".com";
				} else {
					bugTrackerEmail = name + num + "@" + companyName + ".com";
				}
				userExists = userRepo.findByBugtrackerEmail(bugTrackerEmail).orElse(null);
				num++;
			} while (userExists != null);
			return bugTrackerEmail;
		} else {
			return "error";
		}
	}

	public String generateProjectId(String projectName) {
		String[] words = projectName.split(" ");
		StringBuilder result = new StringBuilder();
		for (String word : words) {
			if (!word.isEmpty()) {
				result.append(word.charAt(0));
			}
		}
		LocalDate currentDate = LocalDate.now();
		String date = currentDate.toString().replace("-", "").replace("/", "");
		int num = 0001;
		ProjectModel project;
		String projectId;
		do {
			projectId = result + "-" + date + "-" + num;
			project = projectRepo.findByProjectId(projectId).orElse(null);
			num++;
		} while (project != null);
		return projectId;
	}

	public String generateBugId(String projectName) {
		String[] words = projectName.split(" ");
		StringBuilder result = new StringBuilder();
		for (String word : words) {
			if (!word.isEmpty()) {
				result.append(word.charAt(0));
			}
		}
		Random random = new Random();
		int num = 0001;
		String name = result + "-BG" + random.nextInt(999);
		BugModel bug;
		String bugId;

		do {
			bugId = name + "-" + num;
			bug = bugRepo.findByBugId(bugId).orElse(null);
		} while (bug != null);
		return bugId;
	}

	private static final String ALGORITHM = "AES";
	private String KEY = "iy+yxDSzpq7gD1MaE0XWT8fPlRRrNZ+loF+BFceGWV0Mz/b+p8Sf1+JZek8TFZYj";

	public String decryptPassword(String encryptedPassword) throws Exception {
		byte[] key = Arrays.copyOf(KEY.getBytes("UTF-8"), 32);
		Cipher cipher = Cipher.getInstance(ALGORITHM);
		SecretKeySpec secretKey = new SecretKeySpec(key, ALGORITHM);
		cipher.init(Cipher.DECRYPT_MODE, secretKey);
		byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedPassword));
		return new String(decryptedBytes);
	}

	public String generatePassword(String name) {
		String nameReplace = name.replaceAll("\\s", "").toLowerCase();
		String password = nameReplace + "@123";
		return password;
	}

	public LocalDate formatDate(String date) {
		Instant instant = Instant.parse(date);
		ZonedDateTime zonedDateTime = instant.atZone(ZoneId.of("UTC"));
		LocalDate formattedDate = zonedDateTime.toLocalDate();
		return formattedDate;
	}

}
