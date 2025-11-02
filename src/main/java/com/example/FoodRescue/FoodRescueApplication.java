package com.example.FoodRescue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

import com.example.FoodRescue.model.Admin;
import com.example.FoodRescue.model.AppUser;
import com.example.FoodRescue.model.FoodItem;
import java.time.LocalDateTime;
import com.example.FoodRescue.repository.AdminRepository;
import com.example.FoodRescue.repository.AppUserRepository;
import com.example.FoodRescue.repository.FoodRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class FoodRescueApplication {

	public static void main(String[] args) {
		SpringApplication.run(FoodRescueApplication.class, args);
	}

	@Bean
	public CommandLineRunner seedData(AdminRepository adminRepository, AppUserRepository appUserRepository,
			FoodRepository foodRepository) {
		return args -> {
			if (adminRepository.count() == 0) {
				BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
				Admin a = Admin.builder().name("Sample Restaurant").email("admin@restaurant.com")
						.password(encoder.encode("password")).phone("+1234567890").username("admin").build();
				adminRepository.save(a);

				AppUser u = AppUser.builder().name("Sample User").email("user@example.com")
						.password(encoder.encode("password")).phone("+1987654321").build();
				appUserRepository.save(u);

				FoodItem f = FoodItem.builder()
						.name("Sandwiches")
						.quantity(20)
						.unit("plates")
						.imagePath("/images/placeholder.png")
						.admin(a)
						.expiryTimestamp(LocalDateTime.now().plusDays(2))
						.status(FoodItem.FoodStatus.APPROVED)
						.build();
				foodRepository.save(f);
			}
		};
	}

}
