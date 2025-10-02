package com.example.demo.AdminController;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.AdminService.AdminUserService;
import com.example.demo.Entity.User;

@RestController
@CrossOrigin(origins = "http://localhost:5173" ,allowCredentials = "true")
@RequestMapping("/admin/user")
public class AdminUserController {
	private AdminUserService adminUserService;

	public AdminUserController(AdminUserService adminUserService) {
		this.adminUserService = adminUserService;
	}
	
	@PutMapping("/modify")
	public ResponseEntity<?> modifyuser(@RequestBody Map<String, Object> userRequest) {
		try {
			Integer userId = (Integer) userRequest.get("userId");
			String username = (String) userRequest.get("username");
			String email = (String) userRequest.get("email");
			String role = (String) userRequest.get("role");
			User updatedUser = adminUserService.modifyUser(userId, username, email, role);
			Map<String, Object> response = new HashMap<>();
			response.put("userId", updatedUser.getUserId());
			response.put("username", updatedUser.getUsername());
			response.put("email", updatedUser.getEmail());
			response.put("role", updatedUser.getRole().name());
			response.put("createdAt", updatedUser.getCreated_at());
			response.put("updatedAt", updatedUser.getUpdated_at());
			return ResponseEntity.status (HttpStatus.OK).body (response);
		} catch(IllegalArgumentException e) {
			return ResponseEntity.status (HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
		catch (Exception e) {
			// TODO: handle exception
			return ResponseEntity.status (HttpStatus.INTERNAL_SERVER_ERROR).body("something went wrong");
		}
	}
	
	@PostMapping("/getbyid")
	public ResponseEntity<?> getUserByid(@RequestBody Map<String,Integer> userRequest) {
		try {
			Integer userId = userRequest.get("userId");
			User user = adminUserService.getUserById(userId);
			return ResponseEntity.status (HttpStatus.OK).body(user);
		} catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}catch (Exception e) {
			// TODO: handle exception
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("something went wrong");
		}
	}
	
	

}
