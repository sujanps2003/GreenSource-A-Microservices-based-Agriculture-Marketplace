package com.vilt.tapti.service;

import java.util.List;

import com.vilt.tapti.dto.LoginRequestData;
import com.vilt.tapti.dto.UserDetailsResponse;

public interface UserAuthService {
	String login(LoginRequestData authData);

	void blockUser(Long userId);

	List<UserDetailsResponse> getUsersByRole(String role);

}
