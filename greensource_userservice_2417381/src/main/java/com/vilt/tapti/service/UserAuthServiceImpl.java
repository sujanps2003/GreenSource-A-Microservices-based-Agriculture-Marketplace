package com.vilt.tapti.service;

import java.util.List;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.vilt.tapti.config.JwtUtil;
import com.vilt.tapti.dto.*;
import com.vilt.tapti.exceptions.UserNotFoundException;
import com.vilt.tapti.model.UserAuth;
import com.vilt.tapti.repository.UserAuthRepository;

@Service
public class UserAuthServiceImpl implements UserAuthService {
	
	private final UserAuthRepository userAuthRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserAuthServiceImpl(UserAuthRepository userAuthRepository,BCryptPasswordEncoder passwordEncoder,JwtUtil jwtUtil) {
        this.userAuthRepository = userAuthRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

	public String login(LoginRequestData authData) {
		UserAuth auth = userAuthRepository.findByUsername(authData.getUsername())
                .orElseThrow(() -> new UserNotFoundException("Invalid username or password"));

        if (!passwordEncoder.matches(authData.getPassword(), auth.getPassword())) {
            throw new UserNotFoundException("Invalid username or password");
        }

        return jwtUtil.generateToken(auth.getUser().getUserId(), auth.getRole());
	}
	
	 public void blockUser(Long userId) {
	        UserAuth auth = userAuthRepository.findByUserUserId(userId)
	                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

	        auth.setStatus("BLOCKED");
	        userAuthRepository.save(auth);
	    }
	 
	 public List<UserDetailsResponse> getUsersByRole(String role) {
	        if (!role.equalsIgnoreCase("FARMER") && !role.equalsIgnoreCase("CONSUMER")) {
	            throw new IllegalArgumentException("Only FARMER or CONSUMER roles are allowed");
	 }

	        List<UserAuth> authList = userAuthRepository.findByRole(role.toUpperCase());

	        return authList.stream()
	                .map(auth -> new UserDetailsResponse(
	                        auth.getUser().getUserId(),
	                        auth.getUser().getFirstName(),
	                        auth.getUser().getLastName(),
	                        auth.getUser().getEmail(),
	                        auth.getUser().getPhone(),
	                        auth.getUser().getAddress(),
	                        auth.getUsername(),
	                        auth.getRole(),
	                        auth.getStatus()
	                ))
	                .toList();
	    }

}
