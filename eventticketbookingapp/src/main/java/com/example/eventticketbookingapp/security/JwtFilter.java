package com.example.eventticketbookingapp.security;

import com.example.eventticketbookingapp.model.User;
import com.example.eventticketbookingapp.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtFilter extends OncePerRequestFilter {

	private final JwtUtil jwtUtil;
	private final UserService userService;

	public JwtFilter(JwtUtil jwtUtil, UserService userService) {
		this.jwtUtil = jwtUtil;
		this.userService = userService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String authorizationHeader = request.getHeader("Authorization");
		if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
			String token = authorizationHeader.substring(7);
			try {
				String email = jwtUtil.extractUsername(token);
				if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
					userService.findByEmail(email).ifPresent(user -> authenticateRequest(request, user, token));
				}
			} catch (Exception ignored) {
				// Ignore invalid tokens and continue without authentication.
			}
		}
		filterChain.doFilter(request, response);
	}

	private void authenticateRequest(HttpServletRequest request, User user, String token) {
		if (!jwtUtil.validateToken(token, user.getEmail())) {
			return;
		}
		String role = user.getRole() == null || user.getRole().isBlank() ? "USER" : user.getRole();
		List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
		UserDetails principal = new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPassword(), authorities);
		UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
				principal,
				null,
				authorities);
		authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
		SecurityContextHolder.getContext().setAuthentication(authentication);
	}
}