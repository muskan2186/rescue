package com.example.FoodRescue.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "admins")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Admin {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "full_name", nullable = false)
	private String name;

	// legacy DB has a `name` column (non-null). Keep a mapped field so inserts
	// don't fail.
	@Column(name = "name")
	private String legacyName;
	@Column(unique = true, nullable = false)
	private String email;
	private String password;
	private String phone;
	private String username;

	private LocalDateTime createdAt = LocalDateTime.now();

	@PrePersist
	private void copyNameToLegacy() {
		// if the legacy column exists and is writable, this will ensure a value is
		// present
		if (this.legacyName == null) {
			this.legacyName = this.name;
		}
	}
}
