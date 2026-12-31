package com.hms.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.hms.entity.Doctor;

@DataJpaTest
@ActiveProfiles("test")
class DoctorRepositoryTest {

	@Autowired
	private DoctorRepository doctorRepository;

	// Reusable test doctor
	private Doctor createDoctor() {

		return Doctor.builder().name("Dr. Rahul Sharma").speciality("Cardiologist").phone("9876543210")
				.email("rahul@gmail.com").consultationFee(new BigDecimal("800.00")).experience(10).available(true)
				.build();
	}

	// Test 1: Save Doctor
	@Test
	void shouldSaveDoctor() {

		// Arrange
		Doctor doctor = createDoctor();

		// Act
		Doctor savedDoctor = doctorRepository.save(doctor);

		// Assert
		assertNotNull(savedDoctor.getId());
		assertEquals("Dr. Rahul Sharma", savedDoctor.getName());
		assertEquals("Cardiologist", savedDoctor.getSpeciality());
		assertEquals("9876543210", savedDoctor.getPhone());
		assertEquals(new BigDecimal("800.00"), savedDoctor.getConsultationFee());
	}

	// Test 2: Find Doctor By ID
	@Test
	void shouldFindDoctorById() {

		// Arrange
		Doctor doctor = doctorRepository.save(createDoctor());

		// Act
		Optional<Doctor> result = doctorRepository.findById(doctor.getId());

		// Assert
		assertTrue(result.isPresent());
		assertEquals(doctor.getId(), result.get().getId());
		assertEquals("Dr. Rahul Sharma", result.get().getName());
	}

	// Test 3: Find Doctor By Invalid ID
	@Test
	void shouldReturnEmptyWhenDoctorIdDoesNotExist() {

		// Act
		Optional<Doctor> result = doctorRepository.findById(999L);

		// Assert
		assertTrue(result.isEmpty());
	}

	// Test 4: Find All Doctors
	@Test
	void shouldFindAllDoctors() {

		// Arrange
		Doctor doctor1 = createDoctor();

		Doctor doctor2 = Doctor.builder().name("Dr. Amit Patil").speciality("Neurologist").phone("9876543211")
				.email("amit@gmail.com").consultationFee(new BigDecimal("1000.00")).experience(8).available(false)
				.build();

		doctorRepository.save(doctor1);
		doctorRepository.save(doctor2);

		// Act
		List<Doctor> doctors = doctorRepository.findAll();

		// Assert
		assertEquals(2, doctors.size());
	}

	// Test 5: Delete Doctor
	@Test
	void shouldDeleteDoctor() {

		// Arrange
		Doctor doctor = doctorRepository.save(createDoctor());

		Long doctorId = doctor.getId();

		// Act
		doctorRepository.deleteById(doctorId);

		// Assert
		Optional<Doctor> result = doctorRepository.findById(doctorId);

		assertTrue(result.isEmpty());
	}

	// Test 6: Check Existing Phone
	@Test
	void shouldReturnTrueWhenPhoneExists() {

		// Arrange
		doctorRepository.save(createDoctor());

		// Act
		boolean result = doctorRepository.existsByPhone("9876543210");

		// Assert
		assertTrue(result);
	}

	// Test 7: Check Existing Email
	@Test
	void shouldReturnTrueWhenEmailExists() {

		// Arrange
		doctorRepository.save(createDoctor());

		// Act
		boolean result = doctorRepository.existsByEmail("rahul@gmail.com");

		// Assert
		assertTrue(result);
	}

	// Test 8: Check Phone Excluding Current Doctor
	@Test
	void shouldCheckPhoneExcludingCurrentDoctor() {

		// Arrange
		Doctor doctor = doctorRepository.save(createDoctor());

		// Act
		boolean sameDoctor = doctorRepository.existsByPhoneAndIdNot(doctor.getPhone(), doctor.getId());

		boolean anotherDoctor = doctorRepository.existsByPhoneAndIdNot(doctor.getPhone(), 999L);

		// Assert
		assertFalse(sameDoctor);
		assertTrue(anotherDoctor);
	}

	// Test 9: Check Email Excluding Current Doctor
	@Test
	void shouldCheckEmailExcludingCurrentDoctor() {

		// Arrange
		Doctor doctor = doctorRepository.save(createDoctor());

		// Act
		boolean sameDoctor = doctorRepository.existsByEmailAndIdNot(doctor.getEmail(), doctor.getId());

		boolean anotherDoctor = doctorRepository.existsByEmailAndIdNot(doctor.getEmail(), 999L);

		// Assert
		assertFalse(sameDoctor);
		assertTrue(anotherDoctor);
	}

	// Test 10: Find Doctor By Name
	@Test
	void shouldFindDoctorByName() {

		// Arrange
		doctorRepository.save(createDoctor());

		// Act
		List<Doctor> doctors = doctorRepository.findByName("Dr. Rahul Sharma");

		// Assert
		assertEquals(1, doctors.size());
		assertEquals("Dr. Rahul Sharma", doctors.get(0).getName());
	}

	// Test 11: Find Doctor By Speciality
	@Test
	void shouldFindDoctorBySpeciality() {

		// Arrange
		doctorRepository.save(createDoctor());

		// Act
		List<Doctor> doctors = doctorRepository.findBySpeciality("Cardiologist");

		// Assert
		assertEquals(1, doctors.size());
		assertEquals("Cardiologist", doctors.get(0).getSpeciality());
	}

	// Test 12: Find Doctor By Phone
	@Test
	void shouldFindDoctorByPhone() {

		// Arrange
		doctorRepository.save(createDoctor());

		// Act
		Optional<Doctor> result = doctorRepository.findByPhone("9876543210");

		// Assert
		assertTrue(result.isPresent());
		assertEquals("Dr. Rahul Sharma", result.get().getName());
	}

	// Test 13: Find Doctor By Email
	@Test
	void shouldFindDoctorByEmail() {

		// Arrange
		doctorRepository.save(createDoctor());

		// Act
		Optional<Doctor> result = doctorRepository.findByEmail("rahul@gmail.com");

		// Assert
		assertTrue(result.isPresent());
		assertEquals("Dr. Rahul Sharma", result.get().getName());
	}

	// Test 14: Find Doctor By Consultation Fee
	@Test
	void shouldFindDoctorByConsultationFee() {

		// Arrange
		doctorRepository.save(createDoctor());

		// Act
		List<Doctor> doctors = doctorRepository.findByConsultationFee(new BigDecimal("800.00"));

		// Assert
		assertEquals(1, doctors.size());
		assertEquals(new BigDecimal("800.00"), doctors.get(0).getConsultationFee());
	}

	// Test 15: Find Doctor By Experience
	@Test
	void shouldFindDoctorByExperience() {

		// Arrange
		doctorRepository.save(createDoctor());

		// Act
		List<Doctor> doctors = doctorRepository.findByExperience(10);

		// Assert
		assertEquals(1, doctors.size());
		assertEquals(10, doctors.get(0).getExperience());
	}

	// Test 16: Find Doctor By Availability
	@Test
	void shouldFindDoctorByAvailability() {

		// Arrange
		doctorRepository.save(createDoctor());

		// Act
		List<Doctor> doctors = doctorRepository.findByAvailable(true);

		// Assert
		assertEquals(1, doctors.size());
		assertTrue(doctors.get(0).getAvailable());
	}

}
