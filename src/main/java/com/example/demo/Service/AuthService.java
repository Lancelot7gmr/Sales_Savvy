package com.example.demo.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.Entity.JWTToken;
import com.example.demo.Entity.Users;
import com.example.demo.Repository.JWTTokenRepository;
import com.example.demo.Repository.UserRepository;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class AuthService {

	private final Key SIGNING_KEY;
	private final UserRepository userRepository;
	private final JWTTokenRepository jwtTokenRepository;
	private final BCryptPasswordEncoder passwordEncoder;
	
	@Autowired
	public AuthService(UserRepository userRepository, JWTTokenRepository jwtTokenRepository,
						@Value("${jwt.secret}") String jwtSecret) {
		
		this.userRepository = userRepository;
		this.jwtTokenRepository = jwtTokenRepository;
		this.passwordEncoder = new BCryptPasswordEncoder();
		
		if(jwtSecret.getBytes(StandardCharsets.UTF_8).length < 64) {
			throw new IllegalArgumentException("JWT_SECRET in application.properties must be atleast 64 bytes long for HS512.");
		}
		this.SIGNING_KEY = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
	}
	
	
	public AuthService(JWTTokenRepository jwtTokenRepository) {
		super();
		this.SIGNING_KEY = null;
		this.userRepository = null;
		this.jwtTokenRepository = jwtTokenRepository;
		this.passwordEncoder = new BCryptPasswordEncoder();
	}



	public Users authenticate(String username, String password) {
		Users user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("Invalid Username or Password"));
		if(!passwordEncoder.matches(password, user.getPassword())) {
			throw new RuntimeException("Invalid Username or Password");
		}
		return user;
	}
	
	public String generateToken(Users user) {
		String token;
		LocalDateTime now = LocalDateTime.now();
		JWTToken existingToken = jwtTokenRepository.findByUser(user.getUser_id());
		
		if(existingToken != null && now.isBefore(existingToken.getExpires_at())) {
			token = existingToken.getToken();
		} else {
			token = generateNewToken(user);
			if(existingToken != null) {
				jwtTokenRepository.delete(existingToken);
			}
			saveToken(user, token);
		}
		return token;
	}
	
	public String generateNewToken(Users user) {
		return Jwts.builder().subject(user.getUsername()).claim("role", user.getRole()).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + 3600000)).signWith(SIGNING_KEY).compact();
	}
	
	public void saveToken(Users user, String token) {
		JWTToken jwtToken = new JWTToken(user, token, LocalDateTime.now().plusHours(1));
		jwtTokenRepository.save(jwtToken);
	}
	
	public boolean validateToken(String token) {
		try {
			
			System.err.println("VALIDATING TOKEN...");
			Jwts.parser().verifyWith((SecretKey) SIGNING_KEY).build().parseSignedClaims(token);
			Optional<JWTToken> jwtToken = jwtTokenRepository.findByToken(token);
			
			if(jwtToken.isPresent()) {
				System.err.println("Token Expiry: " + jwtToken.get().getExpires_at());
				System.err.println("Current Time: " + LocalDateTime.now());
				return jwtToken.get().getExpires_at().isAfter(LocalDateTime.now());
			}
			
			return false;
		} catch (Exception e) {
			System.err.println("Token validation failed: " + e.getMessage());
			return false;
		}
	}
	
	public String extractUsername(String token) {
		return Jwts.parser().verifyWith((SecretKey) SIGNING_KEY).build().parseSignedClaims(token).getPayload().getSubject();
	}

	public void logout(Users user) {
		int userId = user.getUser_id();
		JWTToken token = jwtTokenRepository.findByUser(userId);
		
		if(token != null) {
			jwtTokenRepository.deleteByUserId(userId);
		}
	}
}
