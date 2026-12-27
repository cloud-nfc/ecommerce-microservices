package com.github.cloud_nfc.authentication_service_v2.jwt;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/*
 * Filters incoming requests to check for a valid JWT in the header, setting
 * the authentication context if the token is valid.  Extracts JWT from hte
 * request header, validates it, and configures the Spring Security context
 * with user details if the token is valid.
 * 
 */

@Component
public class AuthTokenFilter extends OncePerRequestFilter {

	private Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);
	
	private JwtUtils jwtUtils;
	private UserDetailsService userDetailsService;
	
	@Autowired
	public AuthTokenFilter(JwtUtils jwtUtils, UserDetailsService userDetailsService) {
		this.jwtUtils = jwtUtils;
		this.userDetailsService = userDetailsService;
	}
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

		logger.debug("AuthTokenFilter called for URI: {}", request.getRequestURI());
		
		try {
			String jwt = parseJwt(request);
			logger.debug("jwt {}", jwt);
			if(jwt != null && jwtUtils.validateJwtToken(jwt)) {
				String username = jwtUtils.getUserNameFromJwtToken(jwt);
				UserDetails userDetails = userDetailsService.loadUserByUsername(username);
				logger.debug("username : {}", username);
				UsernamePasswordAuthenticationToken authentication = 
					new UsernamePasswordAuthenticationToken(userDetails, 
						null, 
						userDetails.getAuthorities()
					);
				
				logger.debug("Roles from JWT: {}", userDetails.getAuthorities());
				
				authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

				SecurityContextHolder.getContext().setAuthentication(authentication);

			}
		}
		catch(Exception e) {
			logger.error("Cannot set user authentication: {}", e);
		}
		// continue processing any other filters
		filterChain.doFilter(request, response);
	}

	private String parseJwt(HttpServletRequest request) {
		String jwt = jwtUtils.getJwtFromHeader(request);
		logger.debug("AuthTokenFilter.java: {}", jwt);
		return jwt;
	}
}
