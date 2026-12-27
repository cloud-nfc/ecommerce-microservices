package com.github.cloud_nfc.authentication_service_v2.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.github.cloud_nfc.authentication_service_v2.jwt.AuthEntryPointJwt;
import com.github.cloud_nfc.authentication_service_v2.jwt.AuthTokenFilter;

/*
 * Configures Spring Security filters and rules for the application.  Sets
 * up the security filter chain, permitting or denying access based on paths
 * and roles.  It also configures session management to stateless which is
 * crucial for JWT.
 */

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // @PreAuthorize only works if method-level security is enabled
public class SecurityConfig {

	// Spring will see that we're using H2 db dependency from pom.xml and will get the
	// credentials from application.properties and create a DataSource bean and
	// inject it here.

	private AuthEntryPointJwt unauthorizedHandler;
	private AuthTokenFilter authTokenFilter;
	
	@Autowired
	public SecurityConfig(AuthEntryPointJwt unauthorizedHandler, AuthTokenFilter authTokenFilter) {
		this.unauthorizedHandler = unauthorizedHandler;
		this.authTokenFilter = authTokenFilter;
	}
	
	@Bean
	SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(authorizeRequests ->
			authorizeRequests.requestMatchers("/signin").permitAll()
				.anyRequest().authenticated());
		
		// Session has to be stateless when working with JWT
		http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

		// Add our custom exception handler for authentication exceptions
		http.exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler));

		// ✅ Disable CSRF 
		http.csrf(csrf -> csrf.disable());

		// ✅ Allow H2 console to render in frames
		http.headers(headers -> headers
			.frameOptions(frame -> frame.sameOrigin())//disable())
		);

		// We need to add our custom filter (authenticationJwtTokenFilter()) to the filter chain.
		// Otherwise the filter will never get executed.  You must add custom filters to the filter chain.
		// We are setting it before the UsernamePasswordAuthenticationFilter in built filter
		// Our authTokenFilter will run before UsernamePasswordAuthenticationFilter
		http.addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();

	}
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration builder) throws Exception {
		return builder.getAuthenticationManager();
	}	
}
