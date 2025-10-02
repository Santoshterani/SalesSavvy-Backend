package com.example.demo.Services;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.Entity.User;
import com.example.demo.Repository.UserRepo;

@Service
public class Registration_service {
	UserRepo userrepo;
	BCryptPasswordEncoder passwordEncoder;
	
	public Registration_service(UserRepo userrepo) {
		this.userrepo = userrepo;
		this.passwordEncoder = new BCryptPasswordEncoder();
	}
	
	public User register(User user) {
		if(userrepo.findByUsername(user.getUsername()).isPresent()) {
			throw new RuntimeException("username already exists");
		}
		if(userrepo.findByEmail(user.getEmail()).isPresent()) {
			throw new RuntimeException("email already exists");
		}
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		return userrepo.save(user);
	}
}
