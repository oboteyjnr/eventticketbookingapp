package com.example.eventticketbookingapp.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.eventticketbookingapp.repository.UserRepository;
import com.example.eventticketbookingapp.service.UserService;

@Configuration
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public JwtUtil jwtUtil() {
		return new JwtUtil();
	}

	@Bean
	public JwtFilter jwtFilter(JwtUtil jwtUtil, UserService userService) {
		return new JwtFilter(jwtUtil, userService);
	}

	@Bean
	public UserDetailsService userDetailsService(UserRepository userRepository) {
		return username -> userRepository.findByEmail(username)
				.map(user -> new org.springframework.security.core.userdetails.User(
						user.getEmail(),
						user.getPassword(),
						List.of(new SimpleGrantedAuthority("ROLE_" + (user.getRole() == null || user.getRole().isBlank() ? "USER" : user.getRole())))))
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtFilter jwtFilter) throws Exception {
		http.csrf(csrf -> csrf.disable())
				.cors(Customizer.withDefaults())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(authorize -> authorize
						.requestMatchers("/", "/index.html", "/styles.css", "/app.js", "/favicon.ico", "/error", "/dashboard.html", "/admin-create-event.html").permitAll()
						.requestMatchers("/auth/register", "/auth/login", "/auth/admin/login").permitAll()
						.requestMatchers(HttpMethod.GET, "/events/**").permitAll()
						.requestMatchers(HttpMethod.POST, "/events/**", "/events").hasRole("ADMIN")
						.requestMatchers(HttpMethod.PUT, "/events/**").hasRole("ADMIN")
						.requestMatchers(HttpMethod.DELETE, "/events/**").hasRole("ADMIN")
						.requestMatchers("/admin/**", "/admin/users/**").hasRole("ADMIN")
						.requestMatchers(HttpMethod.POST, "/bookings").authenticated()
						.anyRequest().authenticated())
				.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}
}