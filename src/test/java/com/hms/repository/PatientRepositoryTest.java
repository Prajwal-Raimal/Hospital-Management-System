package com.hms.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.hms.entity.Patient;

@DataJpaTest
@ActiveProfiles("test")
class PatientRepositoryTest {

	@Autowired
	private PatientRepository patientRepository;

	// Reusable test patient
	private Patient createPatient() {

		return Patient.builder().name("Rahul Sharma").gender("Male").dateOfBirth(LocalDate.of(2000, 5, 15))
				.phone("9876543210").email("rahul@gmail.com").address("Nagpur").build();
	}

	// Test 1: Save Patient
	@Test
	void shouldSavePatient() {

		// Arrange
		Patient patient = createPatient();

		// Act
		Patient savedPatient = patientRepository.save(patient);

		// Assert
		assertNotNull(savedPatient.getId());
		assertEquals("Rahul Sharma", savedPatient.getName());
		assertEquals("Male", savedPatient.getGender());
		assertEquals("9876543210", savedPatient.getPhone());
	}

	// Test 2: Find Patient By ID
	@Test
	void shouldFindPatientById() {

		// Arrange
		Patient patient = patientRepository.save(createPatient());

		// Act
		Optional<Patient> result = patientRepository.findById(patient.getId());

		// Assert
		assertTrue(result.isPresent());
		assertEquals(patient.getId(), result.get().getId());
		assertEquals("Rahul Sharma", result.get().getName());
	}

	// Test 3: Find Patient By Invalid ID
	@Test
	void shouldReturnEmptyWhenPatientIdDoesNotExist() {

		// Act
		Optional<Patient> result = patientRepository.findById(999L);

		// Assert
		assertTrue(result.isEmpty());
	}

	// Test 4: Find All Patients
	@Test
	void shouldFindAllPatients() {

		// Arrange
		Patient patient1 = createPatient();

		Patient patient2 = Patient.builder().name("Amit Patil").gender("Male").dateOfBirth(LocalDate.of(1998, 10, 20))
				.phone("9876543211").email("amit@gmail.com").address("Wardha").build();

		patientRepository.save(patient1);
		patientRepository.save(patient2);

		// Act
		List<Patient> patients = patientRepository.findAll();

		// Assert
		assertEquals(2, patients.size());
	}

	// Test 5: Delete Patient
	@Test
	void shouldDeletePatient() {

		// Arrange
		Patient patient = patientRepository.save(createPatient());

		Long patientId = patient.getId();

		// Act
		patientRepository.deleteById(patientId);

		// Assert
		Optional<Patient> result = patientRepository.findById(patientId);

		assertTrue(result.isEmpty());
	}

	// Test 6: Check Existing Phone
	@Test
	void shouldReturnTrueWhenPhoneExists() {

		// Arrange
		patientRepository.save(createPatient());

		// Act
		boolean result = patientRepository.existsByPhone("9876543210");

		// Assert
		assertTrue(result);
	}

	// Test 7: Find Patient By Name
	@Test
	void shouldFindPatientByName() {

		// Arrange
		patientRepository.save(createPatient());

		// Act
		List<Patient> patients = patientRepository.findByName("Rahul Sharma");

		// Assert
		assertEquals(1, patients.size());
		assertEquals("Rahul Sharma", patients.get(0).getName());
	}

	// Test 8: Find Patient By Gender
	@Test
	void shouldFindPatientByGender() {

		// Arrange
		patientRepository.save(createPatient());

		// Act
		List<Patient> patients = patientRepository.findByGender("Male");

		// Assert
		assertEquals(1, patients.size());
	}

	// Test 9: Find Patient By Phone
	@Test
	void shouldFindPatientByPhone() {

		// Arrange
		patientRepository.save(createPatient());

		// Act
		Optional<Patient> result = patientRepository.findByPhone("9876543210");

		// Assert
		assertTrue(result.isPresent());
		assertEquals("Rahul Sharma", result.get().getName());
	}

	// Test 10: Find Patient By Address
	@Test
	void shouldFindPatientByAddress() {

		// Arrange
		patientRepository.save(createPatient());

		// Act
		List<Patient> patients = patientRepository.findByAddress("Nagpur");

		// Assert
		assertEquals(1, patients.size());
	}

	// Test 11: Check Existing Email
	@Test
	void shouldReturnTrueWhenEmailExists() {

		patientRepository.save(createPatient());

		boolean result = patientRepository.existsByEmail("rahul@gmail.com");

		assertTrue(result);
	}

	// Test 12: Check Phone Excluding Current Patient
	@Test
	void shouldCheckPhoneExcludingCurrentPatient() {

		Patient patient = patientRepository.save(createPatient());

		boolean samePatient = patientRepository.existsByPhoneAndIdNot(patient.getPhone(), patient.getId());

		boolean anotherPatient = patientRepository.existsByPhoneAndIdNot(patient.getPhone(), 999L);

		assertFalse(samePatient);
		assertTrue(anotherPatient);
	}

	// Test 13: Check Email Excluding Current Patient
	@Test
	void shouldCheckEmailExcludingCurrentPatient() {

		Patient patient = patientRepository.save(createPatient());

		boolean samePatient = patientRepository.existsByEmailAndIdNot(patient.getEmail(), patient.getId());

		boolean anotherPatient = patientRepository.existsByEmailAndIdNot(patient.getEmail(), 999L);

		assertFalse(samePatient);
		assertTrue(anotherPatient);
	}

	// Test 14: Find Patient By Date Of Birth
	@Test
	void shouldFindPatientByDateOfBirth() {

		patientRepository.save(createPatient());

		List<Patient> patients = patientRepository.findByDateOfBirth(LocalDate.of(2000, 5, 15));

		assertEquals(1, patients.size());
	}

}
