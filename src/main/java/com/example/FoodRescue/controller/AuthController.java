package com.example.FoodRescue.controller;

import com.example.FoodRescue.model.Admin;
import com.example.FoodRescue.model.AppUser;
import com.example.FoodRescue.repository.AdminRepository;
import com.example.FoodRescue.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

	@Autowired
	private AppUserRepository appUserRepository;

	@Autowired
	private AdminRepository adminRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@GetMapping({ "/", "/login" })
	public String login() {
		return "login";
	}

	@GetMapping("/register-user")
	public String showUserRegister(Model model) {
		model.addAttribute("appUser", new AppUser());
		return "register-user";
	}

	@PostMapping("/register-user")
	public String registerUser(@ModelAttribute AppUser appUser) {
		appUser.setPassword(passwordEncoder.encode(appUser.getPassword()));
		appUserRepository.save(appUser);
		return "redirect:/login";
	}

	@GetMapping("/register-admin")
	public String showAdminRegister(Model model) {
		model.addAttribute("admin", new Admin());
		return "register-admin";
	}

	@PostMapping("/register-admin")
	public String registerAdmin(@ModelAttribute Admin admin) {
		admin.setPassword(passwordEncoder.encode(admin.getPassword()));
		adminRepository.save(admin);
		return "redirect:/login";
	}
}
