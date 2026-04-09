package com.example.main.filter;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.main.security.CustomUserDetailsService;
import com.example.main.util.JwtUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

	// 1. we have to extract the token
	// 2. then validate tocken in springContexHolder
	// 3. after verification then continue filtering

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private CustomUserDetailsService customUserDetailsService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		// extract the token from header in request postman will sent with
		// "authorization"
		String authHeader = request.getHeader("authorization");
		String token = null;
		String username = null;

		// check if authHeader null before extracting
		// every time post man will send token start with "Bearer " this seven 7 chars

		if (authHeader != null && authHeader.startsWith("Bearer ")) {
			token = authHeader.substring(7); // because everytime it will startwith (Bearer ) by postman
			username = jwtUtil.extractUsername(token);
		}

		// after username from token
		// now check the username present in DB or not
		// and also check the same object present in the securityContextHolder
		// username should not null and inSecurityHolder there is no authentication
		// object means load in DB
		if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
			UserDetails userdetails = customUserDetailsService.loadUserByUsername(username);

			// now validate the token
			if (jwtUtil.validateToken(username, userdetails, token)) {
				UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
						userdetails, null, userdetails.getAuthorities());
				//we will store all the details of the request inside the on auth token(u/pauthToken)
				//this is just some extra information about request
				usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
				
				//set our authentication object into the contectHolder
				SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
			}

		}
		
		//continue to next filter
		filterChain.doFilter(request, response);
	}

}
