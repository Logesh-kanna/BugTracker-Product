package com.project.BugTracker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.BugTracker.model.BugImageModel;

@Repository
public interface BugImagesRepository extends JpaRepository<BugImageModel, Integer> {

	@Query(nativeQuery = true, value = "SELECT * FROM bug_images WHERE bug_token = :bugToken")
	Optional<List<BugImageModel>> findByBugToken(@Param("bugToken") String bugToken);
	
}
