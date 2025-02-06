package com.project.BugTracker.config.dbConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.sql.DataSource;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.project.BugTracker.config.dbConfig.SchemaMigration.SchemaMigrator;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManagerFactory;

@Configuration
@EnableJpaRepositories(basePackages = "com.project.BugTracker.repository", transactionManagerRef = "multiTransactionManager", entityManagerFactoryRef = "entityManager")
@EntityScan(basePackages = "com.project.BugTracker.model")
@EnableTransactionManagement
public class DataSourceConfig {

	private static final String ALGORITHM = "AES";
	private String KEY = "iy+yxDSzpq7gD1MaE0XWT8fPlRRrNZ+loF+BFceGWV0Mz/b+p8Sf1+JZek8TFZYj";

	private String driverClassName = "org.postgresql.Driver";
	// Default
	private String defaultUrl = "default";
	private String defaultUsername = "default_db";
	private String defaultPassword = "root";
	// Admin
	private String adminUrl = "jdbc:postgresql://monorail.proxy.rlwy.net:33231/bugtracker_admin";
	private String adminUsername = "BugTracker_admin";
	private String adminPassword = "BugTrackerAdmin";

	private final DynamicRoutingDataSource dynamicRoutingDataSource;

	public DataSourceConfig() {
		this.dynamicRoutingDataSource = new DynamicRoutingDataSource();
	}

	@Bean
	@Primary // Ensure this is the primary DataSource
	public DataSource dataSource() {
		 dynamicRoutingDataSource.afterPropertiesSet();
		 return dynamicRoutingDataSource;
	}

	@PostConstruct
	public synchronized void initializeDataSources() {
		// Initialize the data sources when the application starts
		initialize();
	}

	public synchronized void initialize() {
		Map<Object, Object> dataSources = new HashMap<>();
		// Add the default data source
		dataSources.put("default", createDataSource(this.defaultUrl, this.defaultUsername, this.defaultPassword));

		// Fetch company-specific data sources
		try (Connection connection = DriverManager.getConnection(this.adminUrl, this.adminUsername, this.adminPassword);
				Statement statement = connection.createStatement();
				ResultSet res = statement.executeQuery("SELECT * FROM clients_db_info")) {

			while (res.next()) {
				System.out.println(res.getString(2));
				String dbName = res.getString(2);
				String username = res.getString(4);
				String password = decryptPassword(res.getString(3));
				dataSources.put(dbName, createDataSource(dbName, username, password));
			}
		} catch (SQLException e) {
			throw new RuntimeException("Failed to initialize data sources", e);
		} catch (Exception e) {
			throw new RuntimeException("Error decrypting database password", e);
		}

		// Update the dynamic routing data source
		this.dynamicRoutingDataSource.setTargetDataSources(dataSources);
		this.dynamicRoutingDataSource.setDefaultTargetDataSource(dataSources.get("default"));
		this.dynamicRoutingDataSource.afterPropertiesSet();
	}

	private DataSource createDataSource(String dbName, String username, String password) {
		DriverManagerDataSource dataSource = new DriverManagerDataSource();
		dataSource.setDriverClassName(this.driverClassName);
		dataSource.setUrl("jdbc:postgresql://monorail.proxy.rlwy.net:33231/" + dbName);
		dataSource.setUsername(username);
		dataSource.setPassword(password);

		// Trigger schema migration
		validateAndMigrateSchema(dataSource);

		return dataSource;
	}

	private void validateAndMigrateSchema(DataSource dataSource) {
		LocalContainerEntityManagerFactoryBean entityManagerFactoryBean = new LocalContainerEntityManagerFactoryBean();
		entityManagerFactoryBean.setDataSource(dataSource);
		entityManagerFactoryBean.setPackagesToScan("com.project.BugTracker.model");
		entityManagerFactoryBean.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

		Properties properties = new Properties();
		properties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
		properties.put("hibernate.hbm2ddl.auto", "update"); // Ensures tables are created if they don't exist
		properties.put("hibernate.show_sql", "true");
		entityManagerFactoryBean.setJpaProperties(properties);

		// Initialize the factory to trigger schema validation and migration
		entityManagerFactoryBean.afterPropertiesSet();
	}

	public String decryptPassword(String encryptedPassword) throws Exception {
		byte[] key = Arrays.copyOf(KEY.getBytes("UTF-8"), 32);
		Cipher cipher = Cipher.getInstance(ALGORITHM);
		SecretKeySpec secretKey = new SecretKeySpec(key, ALGORITHM);
		cipher.init(Cipher.DECRYPT_MODE, secretKey);
		byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedPassword));
		return new String(decryptedBytes);
	}

	@Bean
	public DataSourceTransactionManager transactionManager(DataSource dataSource) {
		return new DataSourceTransactionManager(dataSource); // Use dynamic data source here
	}

	// EntityManagerFactory configuration
	@Bean(name = "entityManager")
	public LocalContainerEntityManagerFactoryBean entityManager(DataSource dataSource) {
		LocalContainerEntityManagerFactoryBean entityManagerFactory = new LocalContainerEntityManagerFactoryBean();
		entityManagerFactory.setDataSource(dataSource); // Use dynamic data source here
		entityManagerFactory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
		entityManagerFactory.setPackagesToScan("com.project.BugTracker.model");
		entityManagerFactory.setJpaProperties(hibernateProperties());
		return entityManagerFactory;
	}

	// TransactionManager for JPA
	@Bean(name = "multiTransactionManager")
	public PlatformTransactionManager multiTransactionManager(EntityManagerFactory entityManagerFactory) {
		JpaTransactionManager transactionManager = new JpaTransactionManager();
		transactionManager.setEntityManagerFactory(entityManagerFactory);
		return transactionManager;
	}

	private Properties hibernateProperties() {
		Properties properties = new Properties();
		properties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
		properties.put("hibernate.hbm2ddl.auto", "update");
		properties.put("hibernate.show_sql", "true");
		return properties;
	}

}
