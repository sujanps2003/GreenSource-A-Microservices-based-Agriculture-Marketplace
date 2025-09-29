package com.vilt.tapti.service;

import com.vilt.tapti.dto.UpdateUserDetailsData;
import com.vilt.tapti.dto.UserRegisterRequestData;

import jakarta.validation.Valid;

public interface UserService {
	String registerUser(UserRegisterRequestData userData);

	void updateUser(@Valid UpdateUserDetailsData updateData);
}
