package com.project.BugTracker.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.BugTracker.model.AdminModel;

@Repository
public interface AdminRepository extends JpaRepository<AdminModel, Integer> {

	@Query(nativeQuery = true, value = "SELECT * FROM admins WHERE token = :token AND deleted_at IS NUll")
	Optional<AdminModel> findByToken(@Param("token") String token);

	@Query(nativeQuery = true, value = "SELECT * FROM admins WHERE email = :email AND deleted_at IS NUll")
	Optional<AdminModel> findByEmail(@Param("email") String email);

	@Query(nativeQuery = true, value = "SELECT * FROM admins WHERE bugtracker_email = :bugtrackerEmail AND deleted_at IS NUll")
	Optional<AdminModel> findByBugtrackerEmail(@Param("bugtrackerEmail") String bugtrackerEmail);
	
	@Query(nativeQuery = true, value = "SELECT company_surname FROM admins WHERE id=1 AND deleted_at IS NUll")
	Optional<String> findByCompanySurname();
	
	@Query(nativeQuery = true, value = "SELECT * FROM admins WHERE deleted_at IS NULL")
	Page<AdminModel> findAllAdmin(Pageable pageable);
}
