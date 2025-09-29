package com.vilt.tapti.repository;

import com.vilt.tapti.model.UserAuth;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


public interface UserAuthRepository extends JpaRepository<UserAuth, Long>{
    Optional<UserAuth> findByUsername(String username);

	boolean existsByUsername(String username);

	Optional<UserAuth> findByUserUserId(Long userId);
	
	List<UserAuth> findByRole(String role);
}
