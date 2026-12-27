package com.github.cloud_nfc.authentication_service_v2.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.github.cloud_nfc.authentication_service_v2.dto.LoginRequest;
import com.github.cloud_nfc.authentication_service_v2.dto.LoginResponse;
import com.github.cloud_nfc.authentication_service_v2.jwt.JwtUtils;

@RestController
public class AuthenticationController {
	
	private JwtUtils jwtUtils;
	private AuthenticationManager authenticationManager;

	public AuthenticationController(JwtUtils jwtUtils, AuthenticationManager authenticationManager) {
		this.jwtUtils = jwtUtils;
		this.authenticationManager = authenticationManager;
	}

	@PostMapping("/signin")
	public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
		Authentication authentication;
		try {
			//let's authenticate the username and password.  A token is created if authenticated
			authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
		}
		catch (AuthenticationException exception) {
			Map<String, Object> map = new HashMap<>();
			map.put("message", "Bad credentials");
			map.put("status", false);
			return new ResponseEntity<Object>(map, HttpStatus.NOT_FOUND);
		}
		// User was authenticated successfully.  Let's set the securityContext for the session.
		// It officially marks that the user has been authenticated in the Spring Security Context.
		// the Context is what is referred to everytime the user hits an endpoint
		SecurityContextHolder.getContext().setAuthentication(authentication);

		// We need to retrieve the userDetails in order to create the JWT Token
		UserDetails userDetails = (UserDetails) authentication.getPrincipal();
		String jwtToken = jwtUtils.generateTokenFromUsername(userDetails);

		List<String> roles = userDetails.getAuthorities().stream()
			.map(item -> item.getAuthority())
			.collect(Collectors.toList());

		LoginResponse response = new LoginResponse(userDetails.getUsername(), roles, jwtToken);

		return ResponseEntity.ok(response);
	}

}
