package com.example.FoodRescue.config;

import com.example.FoodRescue.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Autowired
	private CustomUserDetailsService userDetailsService;

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.csrf(csrf -> csrf
						.ignoringRequestMatchers("/api/**")) // Disable CSRF for API endpoints only
				.authorizeHttpRequests(auth -> auth
						// Public resources
						.requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/uploads/**").permitAll()
						// Public pages
						.requestMatchers("/", "/login", "/register-user", "/register-admin", "/explore", "/error")
						.permitAll()
						// API endpoints with separate security
						.requestMatchers("/api/**").authenticated()
						// Role-based access
						.requestMatchers("/admin/**").hasRole("ADMIN")
						.requestMatchers("/user/**").hasRole("USER")
						.anyRequest().authenticated())
				.formLogin(form -> form
						.loginPage("/login")
						.loginProcessingUrl("/perform_login")
						.defaultSuccessUrl("/", true)
						.failureUrl("/login?error=true")
						.permitAll())
				.logout(logout -> logout
						.logoutUrl("/perform_logout")
						.deleteCookies("JSESSIONID")
						.logoutSuccessUrl("/login?logout")
						.permitAll())
				.rememberMe(remember -> remember
						.key("uniqueAndSecret")
						.tokenValiditySeconds(86400)) // 1 day
				.sessionManagement(session -> session
						.maximumSessions(1)
						.expiredUrl("/login?expired"));

		return http.build();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}
}
