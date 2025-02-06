package com.project.BugTracker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.BugTracker.model.ManagerModel;
import com.project.BugTracker.model.UserModel;

@Repository
public interface UserRepository extends JpaRepository<UserModel, Integer> {

	@Query(nativeQuery = true, value = "SELECT * FROM users WHERE token = :token AND deleted_at IS NUll")
	Optional<UserModel> findByToken(@Param("token") String token);

	@Query(nativeQuery = true, value = "SELECT * FROM users WHERE email = :email AND deleted_at IS NUll")
	Optional<UserModel> findByEmail(@Param("email") String email);

	@Query(nativeQuery = true, value = "SELECT * FROM users WHERE bugtracker_email = :bugtrackerEmail AND deleted_at IS NUll")
	Optional<UserModel> findByBugtrackerEmail(@Param("bugtrackerEmail") String bugtrackerEmail);
	
	@Query(nativeQuery = true, value = "SELECT * FROM users WHERE deleted_at IS NULL")
	Page<UserModel> findAllUser(Pageable pageable);
	
	@Query(nativeQuery = true, value = "SELECT * FROM users WHERE deleted_at IS NULL")
	Optional<List<UserModel>> findAllUserNames();

}
