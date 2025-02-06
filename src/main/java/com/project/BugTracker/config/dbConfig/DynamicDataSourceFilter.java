package com.project.BugTracker.config.dbConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.sql.DataSource;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.BugTracker.config.dbConfig.SchemaMigration.SchemaMigrator;
import com.project.BugTracker.config.jwt.JwtService;
import com.project.BugTracker.wrapper.CachedBodyHttpServletRequestWrapper;
import com.project.BugTracker.wrapper.DbCredentialWrapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component("customDynamicDataSourceFilter")
@WebFilter("/*")
@Order(1)
public class DynamicDataSourceFilter extends OncePerRequestFilter {

	private static final String ALGORITHM = "AES";
	private String KEY = "iy+yxDSzpq7gD1MaE0XWT8fPlRRrNZ+loF+BFceGWV0Mz/b+p8Sf1+JZek8TFZYj";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		System.out.println("DynamicDataSourceFilter Filter Triggered");
		try {
			CachedBodyHttpServletRequestWrapper wrappedRequest = new CachedBodyHttpServletRequestWrapper(request);
			System.out.println(wrappedRequest.getBody());
			String authorizationHeader = wrappedRequest.getHeader("Authorization");
			String bugtrackerEmail = null;

			if (authorizationHeader != null && authorizationHeader.contains("Bearer ")) {
				bugtrackerEmail = getFromJwt(authorizationHeader);
			} else if (authorizationHeader == null) {
				bugtrackerEmail = getFromRequestBody(wrappedRequest);
			} else {
				throw new CustomException("Something went wrong! while connection database");
			}
			System.out.println(bugtrackerEmail);
			String companyName = extractCompanyName(bugtrackerEmail);
			DbCredentialWrapper responseData = dbCredentials(companyName);
			System.out.println(responseData);
			if (responseData != null) {
				TenantContext.setCurrentTenant(responseData.getDb_name());
			} else {
				TenantContext.setCurrentTenant("default");
				throw new CustomException("Company Not found!. Please check the email");
			}
			filterChain.doFilter(wrappedRequest, response);
		} catch (Exception e) {
			e.printStackTrace();
		}finally {
			TenantContext.clear();
		}
	}

	public String getFromJwt(String authHeader) {
		String username = null;
		String token = authHeader.split(" ")[1].trim();
		JwtService jwt = new JwtService();
		username = jwt.extractUsername(token);
		return username;
	}

	public String getFromRequestBody(HttpServletRequest request) throws IOException {
		BufferedReader reader = request.getReader();
		StringBuilder stringBuilder = new StringBuilder();
		String line;
		while ((line = reader.readLine()) != null) {
			stringBuilder.append(line);
		}

		String requestBody = stringBuilder.toString();
		System.out.println("Request Body: " + requestBody);
		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode rootNode = objectMapper.readTree(requestBody);
		JsonNode bugtrackerEmailNode = rootNode.get("bugtracker_email");

		return (bugtrackerEmailNode != null) ? bugtrackerEmailNode.asText() : null;
	}

	public String extractCompanyName(String email) {
		if (email == null || !email.contains("@")) {
			throw new IllegalArgumentException("Invalid email address");
		}
		String domain = email.split("@")[1]; // part after "@"
		String company = domain.split("\\.")[0]; // part before the first dot
		return company;
	}

	public DbCredentialWrapper dbCredentials(String companyName) throws Exception {

		String url = "jdbc:postgresql://monorail.proxy.rlwy.net:33231/bugtracker_admin";
		String username = "BugTracker_admin";
		String password = "BugTrackerAdmin";

		Connection connection = DriverManager.getConnection(url, username, password);
		Statement statement = connection.createStatement();

		String query = "SELECT * FROM clients_db_info WHERE db_name = '" + companyName + "';";
		ResultSet res = statement.executeQuery(query);

		DbCredentialWrapper wrapper = new DbCredentialWrapper();
		while (res.next()) {
			System.out.println(res.getString(1) + ", " + res.getString(2) + ", " + res.getString(3) + ", "
					+ res.getString(4) + ", " + res.getString(5));
			wrapper.setId(res.getString(1));
			wrapper.setDb_name(res.getString(2));
			wrapper.setDb_username(res.getString(4));
			String dbPassword = decryptPassword(res.getString(3));
			wrapper.setDb_password(dbPassword);
		}
		statement.close();
		connection.close();
		return wrapper;
	}

	public String decryptPassword(String encryptedPassword) throws Exception {
		byte[] key = Arrays.copyOf(KEY.getBytes("UTF-8"), 32);
		Cipher cipher = Cipher.getInstance(ALGORITHM);
		SecretKeySpec secretKey = new SecretKeySpec(key, ALGORITHM);
		cipher.init(Cipher.DECRYPT_MODE, secretKey);
		byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedPassword));
		return new String(decryptedBytes);
	}

}
