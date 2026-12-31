package com.hms.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.hms.dto.request.PatientRequest;
import com.hms.dto.response.PatientResponse;
import com.hms.entity.Patient;
import com.hms.exception.ResourceNotFoundException;
import com.hms.mapper.PatientMapper;
import com.hms.repository.PatientRepository;
import com.hms.service.impl.PatientServiceImpl;

@ExtendWith(MockitoExtension.class)
class PatientServiceImplTest {

	@Mock
	private PatientRepository patientRepository;

	@Spy
	private PatientMapper patientMapper = new PatientMapper();

	@InjectMocks
	private PatientServiceImpl patientService;

	private Patient createPatient() {
		return Patient.builder().id(1L).name("Rahul Sharma").gender("Male").dateOfBirth(LocalDate.of(2000, 5, 15))
				.phone("9876543210").email("rahul@gmail.com").address("Nagpur").build();
	}

	private PatientRequest createPatientRequest() {
		PatientRequest request = new PatientRequest();

		request.setName("Rahul Sharma");
		request.setGender("Male");
		request.setDateOfBirth(LocalDate.of(2000, 5, 15));
		request.setPhone("9876543210");
		request.setEmail("rahul@gmail.com");
		request.setAddress("Nagpur");

		return request;
	}

	@Test
	void shouldCreatePatient() {
		Patient patient = createPatient();

		when(patientRepository.save(any(Patient.class))).thenReturn(patient);

		PatientResponse response = patientService.createPatient(createPatientRequest());

		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("Rahul Sharma", response.getName());
		assertEquals("9876543210", response.getPhone());

		verify(patientRepository, times(1)).save(any(Patient.class));
	}

	@Test
	void shouldGetAllPatients() {
		List<Patient> patients = List.of(createPatient());

		when(patientRepository.findAll()).thenReturn(patients);

		List<PatientResponse> responses = patientService.getAllPatients();

		assertEquals(1, responses.size());
		assertEquals("Rahul Sharma", responses.get(0).getName());

		verify(patientRepository).findAll();
	}

	@Test
	void shouldReturnEmptyListWhenNoPatientsExist() {
		when(patientRepository.findAll()).thenReturn(List.of());

		List<PatientResponse> responses = patientService.getAllPatients();

		assertTrue(responses.isEmpty());
	}

	@Test
	void shouldGetPatientById() {
		Patient patient = createPatient();

		when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

		PatientResponse response = patientService.getPatientById(1L);

		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("Rahul Sharma", response.getName());

		verify(patientRepository).findById(1L);
	}

	@Test
	void shouldThrowExceptionWhenPatientIdDoesNotExist() {
		when(patientRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> patientService.getPatientById(999L));

		verify(patientRepository).findById(999L);
	}

	@Test
	void shouldUpdatePatient() {
		Patient existingPatient = createPatient();
		PatientRequest request = createPatientRequest();

		request.setName("Amit Sharma");
		request.setPhone("9876543211");

		when(patientRepository.findById(1L)).thenReturn(Optional.of(existingPatient));

		when(patientRepository.save(any(Patient.class))).thenReturn(existingPatient);

		PatientResponse response = patientService.updatePatientById(1L, request);

		assertEquals("Amit Sharma", response.getName());
		assertEquals("9876543211", response.getPhone());

		verify(patientRepository).findById(1L);
		verify(patientRepository).save(existingPatient);
	}

	@Test
	void shouldThrowExceptionWhenUpdatingNonExistingPatient() {
		when(patientRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class,
				() -> patientService.updatePatientById(999L, createPatientRequest()));

		verify(patientRepository, never()).save(any(Patient.class));
	}

	@Test
	void shouldDeletePatient() {
		Patient patient = createPatient();

		when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

		patientService.deletePatientById(1L);

		verify(patientRepository).findById(1L);
		verify(patientRepository).delete(patient);
	}

	@Test
	void shouldThrowExceptionWhenDeletingNonExistingPatient() {
		when(patientRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> patientService.deletePatientById(999L));

		verify(patientRepository, never()).delete(any(Patient.class));
	}

	@Test
	void shouldGetPatientsByPagination() {
		Patient patient = createPatient();

		Page<Patient> patientPage = new PageImpl<>(List.of(patient), PageRequest.of(0, 5), 1);

		when(patientRepository.findAll(any(Pageable.class))).thenReturn(patientPage);

		var response = patientService.getAllPatientsByPagination(0, 5);

		assertEquals(1, response.getContent().size());
		assertEquals(0, response.getPageNumber());
		assertEquals(5, response.getPageSize());
		assertTrue(response.isFirst());
		assertTrue(response.isLast());
		assertFalse(response.isHasNext());
		assertFalse(response.isHasPrevious());

		verify(patientRepository).findAll(any(Pageable.class));
	}

	@Test
	void shouldGetPatientsByAscendingSorting() {
		List<Patient> patients = List.of(createPatient());

		when(patientRepository.findAll(any(Sort.class))).thenReturn(patients);

		List<PatientResponse> responses = patientService.getAllPatientsBySorting("name", "asc");

		assertEquals(1, responses.size());

		verify(patientRepository).findAll(any(Sort.class));
	}

	@Test
	void shouldGetPatientsByDescendingSorting() {
		List<Patient> patients = List.of(createPatient());

		when(patientRepository.findAll(any(Sort.class))).thenReturn(patients);

		List<PatientResponse> responses = patientService.getAllPatientsBySorting("name", "desc");

		assertEquals(1, responses.size());

		verify(patientRepository).findAll(any(Sort.class));
	}

	@Test
	void shouldThrowExceptionForInvalidSortingField() {
		assertThrows(IllegalArgumentException.class,
				() -> patientService.getAllPatientsBySorting("invalidField", "asc"));

		verify(patientRepository, never()).findAll(any(Sort.class));
	}

	@Test
	void shouldThrowExceptionForInvalidSortingDirection() {
		assertThrows(IllegalArgumentException.class, () -> patientService.getAllPatientsBySorting("name", "invalid"));

		verify(patientRepository, never()).findAll(any(Sort.class));
	}

	@Test
	void shouldGetPatientsByName() {
		when(patientRepository.findByName("Rahul Sharma")).thenReturn(List.of(createPatient()));

		List<PatientResponse> responses = patientService.getPatientByName("Rahul Sharma");

		assertEquals(1, responses.size());
		assertEquals("Rahul Sharma", responses.get(0).getName());

		verify(patientRepository).findByName("Rahul Sharma");
	}

	@Test
	void shouldGetPatientsByGender() {
		when(patientRepository.findByGender("Male")).thenReturn(List.of(createPatient()));

		List<PatientResponse> responses = patientService.getPatientByGender("Male");

		assertEquals(1, responses.size());
		assertEquals("Male", responses.get(0).getGender());
	}

	@Test
	void shouldGetPatientsByDateOfBirth() {
		LocalDate dateOfBirth = LocalDate.of(2000, 5, 15);

		when(patientRepository.findByDateOfBirth(dateOfBirth)).thenReturn(List.of(createPatient()));

		List<PatientResponse> responses = patientService.getPatientByDob(dateOfBirth);

		assertEquals(1, responses.size());
	}

	@Test
	void shouldGetPatientByPhone() {
		Patient patient = createPatient();

		when(patientRepository.findByPhone("9876543210")).thenReturn(Optional.of(patient));

		PatientResponse response = patientService.getPatientByPhone("9876543210");

		assertEquals("Rahul Sharma", response.getName());
		assertEquals("9876543210", response.getPhone());
	}

	@Test
	void shouldThrowExceptionWhenPhoneDoesNotExist() {
		when(patientRepository.findByPhone("9999999999")).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> patientService.getPatientByPhone("9999999999"));
	}

	@Test
	void shouldGetPatientByEmail() {
		Patient patient = createPatient();

		when(patientRepository.findByEmail("rahul@gmail.com")).thenReturn(Optional.of(patient));

		PatientResponse response = patientService.getPatientByEmail("rahul@gmail.com");

		assertEquals("Rahul Sharma", response.getName());
		assertEquals("rahul@gmail.com", response.getEmail());

		verify(patientRepository).findByEmail("rahul@gmail.com");
	}

	@Test
	void shouldThrowExceptionWhenEmailDoesNotExist() {
		when(patientRepository.findByEmail("unknown@gmail.com")).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> patientService.getPatientByEmail("unknown@gmail.com"));
	}

	@Test
	void shouldGetPatientsByAddress() {
		when(patientRepository.findByAddress("Nagpur")).thenReturn(List.of(createPatient()));

		List<PatientResponse> responses = patientService.getPatientByAddress("Nagpur");

		assertEquals(1, responses.size());
		assertEquals("Nagpur", responses.get(0).getAddress());
	}
}
