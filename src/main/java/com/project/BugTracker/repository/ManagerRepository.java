package com.project.BugTracker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.BugTracker.model.AdminModel;
import com.project.BugTracker.model.ManagerModel;

@Repository
public interface ManagerRepository extends JpaRepository<ManagerModel, Integer>  {
	
	@Query(nativeQuery = true, value="SELECT * FROM managers WHERE token = :token AND deleted_at IS NUll")
	Optional<ManagerModel> findByToken(@Param("token") String token);
	
	@Query(nativeQuery = true, value = "SELECT * FROM managers WHERE email = :email AND deleted_at IS NUll")
	Optional<ManagerModel> findByEmail(@Param("email") String email);

	@Query(nativeQuery = true, value = "SELECT * FROM managers WHERE bugtracker_email = :bugtrackerEmail AND deleted_at IS NUll")
	Optional<ManagerModel> findByBugtrackerEmail(@Param("bugtrackerEmail") String bugtrackerEmail);
	
	@Query(nativeQuery = true, value = "SELECT * FROM managers WHERE deleted_at IS NULL")
	Page<ManagerModel> findAllManager(Pageable pageable);
	
	@Query(nativeQuery = true, value = "SELECT * FROM managers WHERE deleted_at IS NULL")
	Optional<List<ManagerModel>> findAllManagerNames();

}
