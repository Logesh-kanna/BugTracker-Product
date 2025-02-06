package com.project.BugTracker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.BugTracker.model.ProjectMemberModel;

import jakarta.persistence.Tuple;

@Repository
public interface AddMemberRepository extends JpaRepository<ProjectMemberModel, Integer> {

	@Query(nativeQuery = true, value = "SELECT b.token, b.project_id, b.project_name, b.description, b.manager_token, b.start_date, b.end_date "
			+ "FROM project_members as a " + "JOIN projects as b ON a.project_token = b.token "
			+ "WHERE a.member_token = :userToken AND a.deleted_at IS NULL AND b.deleted_at IS NULL")
	Page<Tuple> findMemberProjects(Pageable pageable, @Param("userToken") String userToken);

	@Query(nativeQuery = true, value = "SELECT * FROM project_members WHERE project_token = :projectToken "
			+ "AND member_token = :memberToken " + "AND deleted_at IS NULL;")
	Optional<ProjectMemberModel> findData(@Param("projectToken") String projectToken,
			@Param("memberToken") String memberToken);

	@Query(nativeQuery = true, value = "SELECT * FROM project_members WHERE project_token = :projectToken "
			+ "AND deleted_at IS NULL;")
	Optional<List<ProjectMemberModel>> findProject(@Param("projectToken") String projectToken);
	
	@Query(nativeQuery=true, value = "SELECT count(project_token) FROM project_members "
			+ "WHERE member_token = :memberToken AND deleted_at IS NULL")
	Optional<Integer> getProjectCount(@Param("memberToken") String memberToken);

}
