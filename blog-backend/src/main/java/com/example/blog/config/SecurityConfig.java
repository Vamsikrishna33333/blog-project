package com.example.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.blog.security.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

	private final JwtAuthenticationFilter jwtFilter;

	public SecurityConfig(JwtAuthenticationFilter filter) {
		this.jwtFilter = filter;
	}

	// Improvement: Cleaned up configuration (removed commented duplicates); Enabled
	// CSRF for web forms while ignoring REST/H2
	// Recommendation: Add rate-limiting (e.g., via Spring Security or Bucket4j) for
	// auth endpoints to prevent brute-force
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**", "/api/v1/auth/**"))
				.headers(headers -> headers.frameOptions(frame -> frame.disable())).authorizeHttpRequests(auth -> auth
						// Swagger access
						.requestMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**").permitAll()
						// Public auth and H2
						.requestMatchers("/h2-console/**", "/api/v1/auth/**", "/register", "/login").permitAll()
						// Public get posts
						.requestMatchers(HttpMethod.GET, "/api/v1/posts", "/api/v1/posts/**").permitAll()
						// Secured endpoints (create/update/delete require auth)
						.requestMatchers("/api/v1/posts/**").hasAnyRole("USER", "ADMIN"))
				.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public AuthenticationManager authManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

	@Bean
	public BCryptPasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}