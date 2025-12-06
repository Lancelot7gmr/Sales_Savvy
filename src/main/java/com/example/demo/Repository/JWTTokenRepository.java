package com.example.demo.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.Entity.JWTToken;

import jakarta.transaction.Transactional;

public interface JWTTokenRepository extends JpaRepository<JWTToken, Integer> {

	@Query("SELECT t FROM JWTToken t WHERE t.user.user_id = :user_id")
	JWTToken findByUser(@Param("user_id") Integer user_id);

	Optional<JWTToken> findByToken(String token);

	@Modifying
	@Transactional
	@Query("DELETE FROM JWTToken t WHERE t.user.user_id = :user_id")
	void deleteByUserId(@Param("user_id") int userId);
	
}
