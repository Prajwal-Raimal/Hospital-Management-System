package com.hms.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hms.entity.Doctor;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

	boolean existsByPhone(String phone);

	boolean existsByEmail(String email);

	boolean existsByPhoneAndIdNot(String phone, Long id);

	boolean existsByEmailAndIdNot(String email, Long id);

	List<Doctor> findByName(String name);

	List<Doctor> findBySpeciality(String speciality);

	Optional<Doctor> findByPhone(String phone);

	Optional<Doctor> findByEmail(String email);

	List<Doctor> findByConsultationFee(BigDecimal consultationFee);

	List<Doctor> findByExperience(Integer experience);

	List<Doctor> findByAvailable(Boolean available);

}
