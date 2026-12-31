package com.hms.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hms.entity.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    boolean existsByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);

	List<Patient> findByName(String name);

	List<Patient> findByGender(String gender);

	List<Patient> findByDateOfBirth(LocalDate dateOfBirth);

	Optional<Patient> findByPhone(String phone);

	List<Patient> findByAddress(String address);

	Optional<Patient> findByEmail(String email);

	
}