package com.example.demo.AdminControllers;

import com.example.demo.Entity.Users;
import com.example.demo.AdminServices.AdminUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/user")
public class AdminUserController {
	 private final AdminUserService adminUserService;
	 public AdminUserController(AdminUserService adminUserService) {
	     this.adminUserService = adminUserService;
	 }
	
	 @PutMapping("/modify")
	 public ResponseEntity<?> modifyUser(@RequestBody Map<String, Object> userRequest) {
	 	 try {
	          Integer userId = (Integer) userRequest.get("userId");
	          String username = (String) userRequest.get("username");
	          String email = (String) userRequest.get("email");
	          String role = (String) userRequest.get("role");
	          Users updatedUser = adminUserService.modifyUser(userId, username, email, role);
	          Map<String, Object> response = new HashMap<>();
	          response.put("userId", updatedUser.getUser_id());
	          response.put("username", updatedUser.getUsername());
	          response.put("email", updatedUser.getEmail());
	          response.put("role", updatedUser.getRole().name());
	          response.put("createdAt", updatedUser.getCreated_at());
	          response.put("updatedAt", updatedUser.getUpdated_at());
	          return ResponseEntity.status(HttpStatus.OK).body(response);
	      } catch (IllegalArgumentException e) {
	          return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
	      } catch (Exception e) {
	          return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong");
	      }
	 }
	
	 @GetMapping("/getbyid")
	 public ResponseEntity<?> getUserById(@RequestParam Integer userId) {
	     try {
	         Users user = adminUserService.getUserById(userId);
	         return ResponseEntity.ok(user);
	     } catch (IllegalArgumentException e) {
	         return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
	     } catch (Exception e) {
	         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong");
	     }
	 }
}
