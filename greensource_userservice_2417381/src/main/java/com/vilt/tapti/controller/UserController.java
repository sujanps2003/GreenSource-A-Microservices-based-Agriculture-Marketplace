package com.vilt.tapti.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vilt.tapti.dto.*;
import com.vilt.tapti.service.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {
	
	private final UserService userService;
    private final UserAuthService authService;

    public UserController(UserService userService,UserAuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }
	
	@PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody UserRegisterRequestData userData) {
        return ResponseEntity.ok(userService.registerUser(userData));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequestData authData) {
    	String token = authService.login(authData);

        Map<String, String> response = new HashMap<>();
        response.put("token", token);

        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/update")
    public ResponseEntity<String> updateUser(@Valid @RequestBody UpdateUserDetailsData updateData) {
        userService.updateUser(updateData);
        return ResponseEntity.ok("User updated successfully");
    }
    
    @PutMapping("/block/{userId}")
    public ResponseEntity<String> blockUser(@PathVariable Long userId) {
    	authService.blockUser(userId);
        return ResponseEntity.ok("User blocked successfully");
    }
    
    @GetMapping("/role/{role}")
    public ResponseEntity<List<UserDetailsResponse>> getUsersByRole(@PathVariable String role) {
        List<UserDetailsResponse> users = authService.getUsersByRole(role);
        return ResponseEntity.ok(users);
    }

    

}
