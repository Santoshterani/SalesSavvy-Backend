package com.example.demo.Controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.DTO.LoginRequest;
import com.example.demo.Entity.User;
import com.example.demo.Services.AuthService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/auth")
public class AuthController {
	
	private AuthService authService;

	public AuthController(AuthService authService) {
		super();
		this.authService = authService;
	}
	
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest, HttpServletResponse res) {
		try {
			User user = authService.authenticate(loginRequest.getUsername(), loginRequest.getPassword());
			String token = authService.generateToken(user);
			
			Cookie cookie = new Cookie("authtoken",token);
			cookie.setHttpOnly(true);
			cookie.setSecure (false); // Set to true if using HTTPS
			cookie.setPath("/");
			cookie.setMaxAge (3600);// 1 hour
			cookie.setDomain ("localhost");
			res.addCookie (cookie);// Optional but useful
			res.addHeader("Set-Cookie",
			String.format("authToken=%s; HttpOnly; Path=/; Max-Age=3600; SameSite=None",
			token));
			
			Map<String,Object> responseBody = new HashMap<>();
			responseBody.put("message", "Login sucessful");
			responseBody.put("role", user.getRole().name());
			responseBody.put("username", user.getUsername());
			
			return ResponseEntity.ok(responseBody);
		} catch (Exception e) {
			// TODO: handle exception
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error",e.getMessage()));
		}
	}
	
	@PostMapping("/logout")
	public ResponseEntity<Map<String, String>> logout(HttpServletRequest request, HttpServletResponse response) {
		try {
		User user = (User) request.getAttribute("authenticatedUser");
		
		authService.logout(user);
		
		Cookie cookie = new Cookie("authToken",null);
		cookie.setHttpOnly(true);
		cookie.setMaxAge(0);
		cookie.setPath("/");
		
		response.addCookie(cookie);
		
		
		Map<String, String> responseBody = new HashMap<>();
		responseBody.put("message","Logout successfull");
		return ResponseEntity.ok(responseBody);
		} catch(RuntimeException e) {
			Map<String,String> error = new HashMap<>();
			error.put("error","logout failed");
			return ResponseEntity.status(500).body(error);
		}
	}
}
