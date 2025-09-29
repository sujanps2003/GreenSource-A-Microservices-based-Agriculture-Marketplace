package com.vilt.tapti.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.vilt.tapti.dto.UpdateUserDetailsData;
import com.vilt.tapti.dto.UserRegisterRequestData;
import com.vilt.tapti.exceptions.DuplicateDataException;
import com.vilt.tapti.exceptions.UserNotFoundException;
import com.vilt.tapti.model.User;
import com.vilt.tapti.model.UserAuth;
import com.vilt.tapti.repository.UserAuthRepository;
import com.vilt.tapti.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService{
	
	private final UserRepository userRepository;
    private final UserAuthRepository userAuthRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,UserAuthRepository userAuthRepository,BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userAuthRepository = userAuthRepository;
        this.passwordEncoder = passwordEncoder;
    }

	public String registerUser(UserRegisterRequestData userData) {
		
		if (userRepository.existsByEmail(userData.getEmail())) {
            throw new DuplicateDataException("Email already exists: " + userData.getEmail());
		}
		if (userAuthRepository.existsByUsername(userData.getUsername())) {
            throw new DuplicateDataException("Username already taken: " + userData.getUsername());
		}
		if (userRepository.existsByPhone(userData.getPhone())) {
		    throw new DuplicateDataException("Phone number already exists" + userData.getPhone());
		}
		
		// Save User
        User user = new User();
        user.setFirstName(userData.getFirstName());
        user.setLastName(userData.getLastName());
        user.setEmail(userData.getEmail());
        user.setPhone(userData.getPhone());
        user.setAddress(userData.getAddress());

        User savedUser = userRepository.save(user);

        // Save UserAuth with hashed password
        UserAuth auth = new UserAuth();
        auth.setUser(savedUser);
        auth.setUsername(userData.getUsername());
        auth.setPassword(passwordEncoder.encode(userData.getPassword())); // hashed password
        auth.setRole(userData.getRole().toUpperCase());
        auth.setStatus("ACTIVE");
        
        savedUser.setUserAuth(auth);
        userAuthRepository.save(auth);

        return "User registered successfully!";
	}
	
	@Override
    @Transactional
    public void updateUser(UpdateUserDetailsData updateRequest) {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		Long userId = Long.valueOf(authentication.getName()); // because we stored sub = userId

	    User user = userRepository.findById(userId)
	            .orElseThrow(() -> new UserNotFoundException("User not found"));
	    if (updateRequest.getFirstName() != null) user.setFirstName(updateRequest.getFirstName());
	    if (updateRequest.getLastName() != null) user.setLastName(updateRequest.getLastName());
	    if (updateRequest.getEmail() != null) user.setEmail(updateRequest.getEmail());
	    if (updateRequest.getPhone() != null) user.setPhone(updateRequest.getPhone());
	    if (updateRequest.getAddress() != null) user.setAddress(updateRequest.getAddress());

	    userRepository.save(user);
    }

}
