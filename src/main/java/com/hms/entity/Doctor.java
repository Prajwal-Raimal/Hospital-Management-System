package com.hms.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "doctors")
public class Doctor {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "name", nullable = false, length = 100)
	private String name;

	@Column(name = "speciality", nullable = false, length = 100)
	private String speciality;

	@Column(name = "phone", nullable = false, unique = true, length = 15)
	private String phone;

	@Column(name = "email", nullable = false, unique = true, length = 100)
	private String email;

	@Column(name = "consultation_fee", nullable = false, precision = 10, scale = 2)
	private BigDecimal consultationFee;

	@Column(name = "experience", nullable = false)
	private Integer experience;

	@Column(name = "available", nullable = false)
	private Boolean available;
}