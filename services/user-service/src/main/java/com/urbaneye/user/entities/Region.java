package com.urbaneye.user.entities;

import com.urbaneye.user.enums.MunicipalCorporation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "regions")
@Getter
@Setter
@NoArgsConstructor
public class Region extends BaseEntity {
	
	@Column(unique = true, nullable = false, length = 100)
	private String name;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "municipal_corporation",nullable = false)
	private MunicipalCorporation municipalCorporation;
	
	@Column(nullable = false)
	private boolean active=true;
}
