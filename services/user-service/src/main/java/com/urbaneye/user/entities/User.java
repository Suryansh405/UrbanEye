package com.urbaneye.user.entities;

import java.time.LocalDate;

import com.urbaneye.user.enums.AccountStatus;
import com.urbaneye.user.enums.Gender;
import com.urbaneye.user.enums.Role;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User extends BaseEntity {
	
	@Column(name = "first_name", nullable = false, length = 50)
	private String firstName;
	
	@Column(name = "last_name", nullable = false, length = 50)
	private String lastName;
	
	@Column(nullable = false, length = 150)
	private String email;
	
	@Column(nullable = false, unique = true, length = 255)
	private String password;
	
	@Column(name="phone_number",unique = true, length = 15)
	private String phoneNumber;
	
	@Column(name = "date_of_birth")
	private LocalDate dateOfBirth;
	
	@Enumerated(EnumType.STRING)
	private Gender gender;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Role role = Role.USER;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "account_status",nullable = false)
	private AccountStatus accountStatus = AccountStatus.PENDING_VERIFICATION;
	
	@Column(name = "email_verified", nullable = false)
    private boolean emailVerified = false;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "region_id")
	private Region region;
}
