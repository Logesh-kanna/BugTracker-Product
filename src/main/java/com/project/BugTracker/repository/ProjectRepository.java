package com.project.BugTracker.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.BugTracker.model.ProjectModel;

@Repository
public interface ProjectRepository extends JpaRepository<ProjectModel, Integer> {

	@Query(nativeQuery = true, value = "SELECT * FROM projects WHERE token = :token AND deleted_at IS NUll")
	Optional<ProjectModel> findByToken(@Param("token") String token);

	@Query(nativeQuery = true, value = "SELECT * FROM projects WHERE project_id = :projectId AND deleted_at IS NUll")
	Optional<ProjectModel> findByProjectId(@Param("projectId") String projectId);

	@Query(value = "SELECT * FROM projects WHERE deleted_at IS NULL", nativeQuery = true)
	Page<ProjectModel> findAllWithPagination(Pageable pageable);

}
