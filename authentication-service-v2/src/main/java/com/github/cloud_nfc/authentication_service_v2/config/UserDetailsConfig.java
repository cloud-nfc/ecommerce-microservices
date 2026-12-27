package com.github.cloud_nfc.authentication_service_v2.config;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

@Configuration
public class UserDetailsConfig {
	
	// Let's return JdbcUserDetailsManager which points to our database
	// it also creates the tables
	@Bean
	public UserDetailsService userDetailsService(DataSource dataSource) {		
		return new JdbcUserDetailsManager(dataSource);
	}
}
