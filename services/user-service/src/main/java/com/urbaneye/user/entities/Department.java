package com.urbaneye.user.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "departments")
@Getter
@Setter
@NoArgsConstructor
public class Department extends BaseEntity {
	
	@Column(unique = true, nullable = false, length = 100)
	private String name;
	
	@Column(length = 500)
	private String description;
	
	@Column(nullable = false)
	private boolean active=true;
}
