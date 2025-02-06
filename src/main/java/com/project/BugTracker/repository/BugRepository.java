package com.project.BugTracker.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.BugTracker.model.BugModel;

@Repository
public interface BugRepository extends JpaRepository<BugModel, Integer> {

	@Query(nativeQuery = true, value = "SELECT * FROM bugs WHERE token = :token AND deleted_at IS NUll")
	Optional<BugModel> findByToken(@Param("token") String token);

	@Query(nativeQuery = true, value = "SELECT COUNT('status') FROM bugs WHERE status = :status AND deleted_at IS NUll GROUP BY status")
	Optional<BugModel> getBugsCountByStatus(@Param("status") String status);

	@Query(nativeQuery = true, value = "SELECT COUNT('token') FROM bugs WHERE deleted_at IS NUll GROUP BY token")
	Optional<BugModel> getAllBugsCount();

	@Query(nativeQuery = true, value = "SELECT * FROM bugs WHERE bug_id = :bugId AND deleted_at IS NUll")
	Optional<BugModel> findByBugId(@Param("bugId") String bugId);

	@Query(value = "SELECT * FROM Bugs WHERE project_token = :projectToken AND deleted_at IS NULL", nativeQuery = true)
	Page<BugModel> findAllBugsByProjectToken(Pageable pageable, @Param("projectToken") String projectToken);

	@Query(value = "SELECT * FROM Bugs WHERE assignee_token = :assigneeToken AND deleted_at IS NULL", nativeQuery = true)
	Page<BugModel> findAllBugsByAssigneeToken(Pageable pageable, @Param("assigneeToken") String assigneeToken);
	
	@Query(nativeQuery=true, value = "SELECT count(status) FROM bugs WHERE"
			+ " assignee_token = :assigneeToken AND status = 'Open' AND deleted_at IS NULL")
	Optional<Integer> getStatusOpen(@Param("assigneeToken") String assigneeToken);
	
	@Query(nativeQuery=true, value = "SELECT count(status) FROM bugs WHERE"
			+ " assignee_token = :assigneeToken AND status = 'InProgress' AND deleted_at IS NULL")
	Optional<Integer> getStatusInProgress(@Param("assigneeToken") String assigneeToken);
	
	@Query(nativeQuery=true, value = "SELECT count(status) FROM bugs WHERE"
			+ " assignee_token = :assigneeToken AND status = 'ToBeTested' AND deleted_at IS NULL")
	Optional<Integer> getStatusToBeTested(@Param("assigneeToken") String assigneeToken);
	
	@Query(nativeQuery=true, value = "SELECT count(status) FROM bugs "
			+ "WHERE assignee_token = :assigneeToken AND status = 'Closed' AND deleted_at IS NULL")
	Optional<Integer> getStatusClosed(@Param("assigneeToken") String assigneeToken);
	
	@Query(nativeQuery=true, value = "SELECT count(status) FROM bugs WHERE"
			+ " assignee_token = :assigneeToken AND status = 'ReOpen' AND deleted_at IS NULL")
	Optional<Integer> getStatusReOpen(@Param("assigneeToken") String assigneeToken);

	@Query(nativeQuery=true, value = "SELECT count(severity) FROM bugs WHERE"
			+ " assignee_token = :assigneeToken AND severity = 'Minor' AND deleted_at IS NULL")
	Optional<Integer> getSeverityMinor(@Param("assigneeToken") String assigneeToken);
	
	@Query(nativeQuery=true, value = "SELECT count(severity) FROM bugs "
			+ "WHERE assignee_token = :assigneeToken AND severity = :severity AND deleted_at IS NULL")
	Optional<Integer> getSeverityMajor(@Param("assigneeToken") String assigneeToken, @Param("severity") String severity);
	
	@Query(nativeQuery=true, value = "SELECT count(severity) FROM bugs "
			+ "WHERE assignee_token = :assigneeToken AND severity = 'Critical' AND deleted_at IS NULL")
	Optional<Integer> getSeverityCritical(@Param("assigneeToken") String assigneeToken);
	
	@Query(nativeQuery=true, value = "SELECT count(severity) FROM bugs WHERE"
			+ " assignee_token = :assigneeToken AND severity = 'ShowsTopper' AND deleted_at IS NULL")
	Optional<Integer> getSeverityShowsTopper(@Param("assigneeToken") String assigneeToken);

	
}
