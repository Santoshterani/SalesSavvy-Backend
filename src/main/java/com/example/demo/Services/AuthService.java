package com.example.demo.Services;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.Repository.UserRepo;
import com.example.demo.Entity.*;
import com.example.demo.Repository.TokenRepository;


@Service
public class AuthService {
	private  Key SIGNING_KEY;
	private UserRepo userRepo;
	private TokenRepository tokenRepository;
	private BCryptPasswordEncoder passwordencoder;
	
	
	public AuthService(UserRepo userRepo, TokenRepository tokenRepository, @Value("${jwt.secret}") String jwtSecret) {
		this.userRepo = userRepo;
		this.tokenRepository = tokenRepository;
		this.passwordencoder = new BCryptPasswordEncoder();
	
	if (jwtSecret.getBytes (StandardCharsets.UTF_8).length < 64) {
		throw new IllegalArgumentException("JWT_SECRET in application.properties must be at least 64 bytes long for HS512.");
		}
		this.SIGNING_KEY = Keys.hmacShaKeyFor(jwtSecret.getBytes (StandardCharsets.UTF_8));
	}
		public User authenticate(String username, String password) {
		User user = userRepo.findByUsername (username)
		.orElseThrow(() -> new RuntimeException("Invalid username or password"));
		if (!passwordencoder.matches (password, user.getPassword())) {
		throw new RuntimeException("Invalid username or password");
		}
		return user;
		}
		
		public String generateToken (User user) {
			String token;
			LocalDateTime now = LocalDateTime.now();
			JWTTOKEN existingToken = tokenRepository.findByUserId(user.getUserId());
			if (existingToken != null && now.isBefore(existingToken.getExpiresAt())) {
			token = existingToken.getToken();
			} else {
			token = generateNewToken(user);
			if (existingToken != null) {
				tokenRepository.delete(existingToken);
			}
			saveToken (user, token);
			}
			return token;
			}
			private String generateNewToken(User user) {
			return Jwts.builder()
			.setSubject(user.getUsername())
			.claim("role", user.getRole().name())
			.setIssuedAt(new Date())
			.setExpiration (new Date(System.currentTimeMillis() + 3600000)) // 1 hour
			.signWith(SIGNING_KEY, SignatureAlgorithm.HS512)
			.compact();
			}
			public void saveToken (User user, String token) {
			JWTTOKEN jwtToken = new JWTTOKEN(user, token, LocalDateTime.now().plusHours(1));
			tokenRepository.save(jwtToken);
}
			public boolean validateToken(String token) {
				try {
					System.err.println("Validating Token...");
					
					//parse and validate token
					Jwts.parserBuilder()
					.setSigningKey(SIGNING_KEY)
					.build()
					.parseClaimsJws(token);
					
					// Check if the token exists in the database and is not expired
					Optional<JWTTOKEN> jwtToken = tokenRepository.findByToken(token);
					if(jwtToken.isPresent()) {
						System.err.println("Token Expiry: "+ jwtToken.get().getExpiresAt());
						System.err.println("Current Time: " + LocalDateTime.now());
						return jwtToken.get().getExpiresAt().isAfter(LocalDateTime.now());
					}
					
					return false;
				} catch (Exception e) {
					System.err.println("token validation failed: " + e.getMessage());
					return false;
				}
			}
			public String extractUsername(String token) {
				return Jwts.parserBuilder()
						.setSigningKey(SIGNING_KEY)
						.build()
						.parseClaimsJws(token)
						.getBody()
						.getSubject();
			}
			public void logout(User user) {
				// TODO Auto-generated method stub
				int userid = user.getUserId();
				
			JWTTOKEN token = tokenRepository.findByUserId(userid);
			
			if(token != null) {
				tokenRepository.delete(token);
			}
				
			}
}

