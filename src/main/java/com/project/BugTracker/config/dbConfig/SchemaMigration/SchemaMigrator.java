package com.project.BugTracker.config.dbConfig.SchemaMigration;

import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.tool.hbm2ddl.SchemaExport;
import org.hibernate.tool.schema.TargetType;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.EnumSet;

@Component
public class SchemaMigrator {

    public void migrate(DataSource dataSource, String... entityPackages) {
        StandardServiceRegistry registry = null;
        try {
            // Build the Hibernate service registry
            registry = new StandardServiceRegistryBuilder()
                    .applySetting("hibernate.connection.datasource", dataSource)
                    .build();

            // Create metadata from entity packages
            MetadataSources metadataSources = new MetadataSources(registry);
            for (String packageName : entityPackages) {
                System.out.println("Adding entity package: " + packageName);
                metadataSources.addPackage(packageName); // Add package containing entities
            }

            // Build metadata
            Metadata metadata = metadataSources.buildMetadata();

            // Configure SchemaExport for schema generation
            SchemaExport schemaExport = new SchemaExport();
            schemaExport.setHaltOnError(true);  // Halt on error during schema export
            schemaExport.setFormat(true);  // Format the SQL output for readability

            System.out.println("Starting schema migration...");

            // Execute schema export to database
            schemaExport.execute(EnumSet.of(TargetType.DATABASE), // Apply directly to the database
                    SchemaExport.Action.CREATE, // Create schema in the database
                    metadata);

            System.out.println("Schema migration completed successfully.");

        } catch (Exception e) {
            System.out.println("Schema migration failed: " + e.getMessage());
            throw new RuntimeException("Schema migration failed", e);
        } finally {
            if (registry != null) {
                StandardServiceRegistryBuilder.destroy(registry); // Clean up resources
            }
        }
    }
}
