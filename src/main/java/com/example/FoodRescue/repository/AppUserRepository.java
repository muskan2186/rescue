package com.example.FoodRescue.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.FoodRescue.model.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
	Optional<AppUser> findByUsername(String username);

	Optional<AppUser> findByEmail(String email);

	List<AppUser> findByCity(String city);
}
