package com.example.FoodRescue.service;

import com.example.FoodRescue.model.Admin;
import com.example.FoodRescue.model.AppUser;
import com.example.FoodRescue.repository.AdminRepository;
import com.example.FoodRescue.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	@Autowired
	private AdminRepository adminRepository;

	@Autowired
	private AppUserRepository appUserRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		// try admin
		Admin admin = adminRepository.findByEmail(username).orElse(null);
		if (admin != null) {
			return new SimpleUserDetails(admin.getEmail(), admin.getPassword(), "ADMIN");
		}

		AppUser user = appUserRepository.findByEmail(username).orElse(null);
		if (user != null) {
			return new SimpleUserDetails(user.getEmail(), user.getPassword(), user.getRole().name());
		}

		throw new UsernameNotFoundException("User not found: " + username);
	}
}
