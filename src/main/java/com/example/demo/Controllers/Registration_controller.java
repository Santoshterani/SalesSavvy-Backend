package com.example.demo.Controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Entity.User;
import com.example.demo.Services.Registration_service;

@RestController
@CrossOrigin("http://localhost:5173")
@RequestMapping("/api/user")
public class Registration_controller {

	private Registration_service service;
	
	@Autowired
	public Registration_controller(Registration_service service) {
		this.service=service;
	}
	
	@PostMapping("/register")
	public ResponseEntity<?> registration(@RequestBody User user) {
	try {
		System.out.println(user);
		User registeredUser = service.register(user);
		return ResponseEntity.ok(Map.of("message","user registerd succesfully", "user", registeredUser));
	} catch (Exception e) {
		return ResponseEntity.badRequest().body (Map.of("error",e.getMessage()));
	}
	}
}
