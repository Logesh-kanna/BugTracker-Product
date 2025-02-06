package com.project.BugTracker.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.BugTracker.model.BlackListedTokenModel;

@Repository
public interface BlackListedTokenRepository extends JpaRepository<BlackListedTokenModel, Integer>{

	@Query(nativeQuery = true, value="SELECT * FROM black_listed_token WHERE bearer_token = :bearerToken")
	Optional<BlackListedTokenModel> findByBearerToken(@Param("bearerToken") String bearerToken);
	
}
