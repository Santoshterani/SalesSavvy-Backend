package com.example.demo.AdminService;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.Entity.Role;
import com.example.demo.Entity.User;
import com.example.demo.Repository.TokenRepository;
import com.example.demo.Repository.UserRepo;

@Service
public class AdminUserService {
	
	private UserRepo userrepository;
	private TokenRepository tokenRepository;
	
	
	
	public AdminUserService(UserRepo userrepository, TokenRepository tokenRepository) {
		this.userrepository = userrepository;
		this.tokenRepository = tokenRepository;
	}


	@Transactional
	public User modifyUser(Integer userId, String username, String email, String role) {
		// TODO Auto-generated method stub
		Optional<User> userOptional  = userrepository.findById(userId);
		if(userOptional.isEmpty()) {
			throw new IllegalArgumentException("User not found");
		}
		User existingUser = userOptional.get();
		
		if(username != null && !username.isEmpty()) {
			existingUser.setUsername(username);
		}
		
		if(email != null && !email.isEmpty()) {
			existingUser.setEmail(email);
		}
		
		if(role != null && !role.isEmpty()) {
			try {
				existingUser.setRole(Role.valueOf(role));
			} catch (IllegalArgumentException e) {
				throw new IllegalArgumentException("Invalid role: " + role);
			}
		}
		
		tokenRepository.deleteByUserId(userId);
		
		return userrepository.save(existingUser);
	}
	
	public User getUserById(Integer userId) {
		return userrepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("user not found"));
	}

}
