package com.example.blog.controller;

import com.example.blog.dto.*;
import com.example.blog.entity.User;
import com.example.blog.repository.UserRepository;
import com.example.blog.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
	private final AuthenticationManager authManager;
	private final JwtUtil jwtUtil;
	private final UserRepository userRepo;
	private final PasswordEncoder passwordEncoder;

	public AuthController(AuthenticationManager am, JwtUtil jwt, UserRepository ur, PasswordEncoder pe) {
		this.authManager = am;
		this.jwtUtil = jwt;
		this.userRepo = ur;
		this.passwordEncoder = pe;
	}

	@PostMapping("/signup")
	public String signup(@Valid @RequestBody AuthRequest req) {
		if (userRepo.existsByUsername(req.getUsername())) {
			return "User already exists";
		}
		User u = new User();
		u.setUsername(req.getUsername());
		u.setPassword(passwordEncoder.encode(req.getPassword()));
		// Fixed: Use "USER" instead of "ROLE_USER"
		u.setRoles(Set.of("USER"));
		userRepo.save(u);
		return "User registered successfully";
	}

	@PostMapping("/login")
	public AuthResponse login(@Valid @RequestBody AuthRequest req) {
		authManager.authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
		String token = jwtUtil.generateToken(req.getUsername());
		return new AuthResponse(token);
	}
}