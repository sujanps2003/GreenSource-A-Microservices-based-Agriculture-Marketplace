package com.vilt.tapti.dto;

public record UserDetailsResponse(
	 Long userId,
     String firstName,
     String lastName,
     String email,
     String phone,
     String address,
     String username,
     String role,
     String status
){}
