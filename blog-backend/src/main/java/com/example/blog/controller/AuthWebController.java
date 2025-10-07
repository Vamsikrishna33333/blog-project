package com.example.blog.controller;

import java.util.Set;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.example.blog.entity.User;
import com.example.blog.repository.UserRepository;

@Controller
public class AuthWebController {

	private final UserRepository userRepository;
	private final BCryptPasswordEncoder passwordEncoder;

	public AuthWebController(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@GetMapping("/register")
	public String showRegisterForm() {
		return "register";
	}

	@PostMapping("/register")
	public String registerUser(@RequestParam String username, @RequestParam String password, Model model) {
		if (userRepository.findByUsername(username).isPresent()) {
			model.addAttribute("message", "Username already exists!");
			return "register";
		}

		User user = new User();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(password));
		// Fixed: Use "USER" instead of "ROLE_USER"
		user.setRoles(Set.of("USER"));
		userRepository.save(user);

		model.addAttribute("message", "Registration successful! Please login.");
		return "login";
	}

	@GetMapping("/login")
	public String showLoginForm(@RequestParam(required = false) String error, Model model) {
		if (error != null) {
			model.addAttribute("message", "Invalid username or password!");
		}
		return "login";
	}
}