package com.hms.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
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

import com.hms.dto.request.DoctorRequest;
import com.hms.dto.response.DoctorResponse;
import com.hms.entity.Doctor;
import com.hms.exception.ResourceNotFoundException;
import com.hms.mapper.DoctorMapper;
import com.hms.repository.DoctorRepository;
import com.hms.service.impl.DoctorServiceImpl;

@ExtendWith(MockitoExtension.class)
class DoctorServiceImplTest {

	@Mock
	private DoctorRepository doctorRepository;

	@Spy
	private DoctorMapper doctorMapper = new DoctorMapper();

	@InjectMocks
	private DoctorServiceImpl doctorService;

	// Helper method to create DoctorRequest
	private DoctorRequest createDoctorRequest() {
		return new DoctorRequest("Dr. Rahul Sharma", "Cardiology", "9876543210", "rahul@gmail.com",
				new BigDecimal("500.00"), 10, true);
	}

	// Helper method to create Doctor entity
	private Doctor createDoctor() {
		Doctor doctor = new Doctor();

		doctor.setId(1L);
		doctor.setName("Dr. Rahul Sharma");
		doctor.setSpeciality("Cardiology");
		doctor.setPhone("9876543210");
		doctor.setEmail("rahul@gmail.com");
		doctor.setConsultationFee(new BigDecimal("500.00"));
		doctor.setExperience(10);
		doctor.setAvailable(true);

		return doctor;
	}

	// 1. Create Doctor
	@Test
	void shouldCreateDoctor() {

		DoctorRequest request = createDoctorRequest();
		Doctor doctor = createDoctor();

		when(doctorRepository.save(any(Doctor.class))).thenReturn(doctor);

		DoctorResponse response = doctorService.createDoctor(request);

		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("Dr. Rahul Sharma", response.getName());
		assertEquals("Cardiology", response.getSpeciality());

		verify(doctorRepository).save(any(Doctor.class));
	}

	// 2. Get All Doctors
	@Test
	void shouldGetAllDoctors() {

		List<Doctor> doctors = List.of(createDoctor());

		when(doctorRepository.findAll()).thenReturn(doctors);

		List<DoctorResponse> responses = doctorService.getAllDoctors();

		assertEquals(1, responses.size());
		assertEquals("Dr. Rahul Sharma", responses.get(0).getName());

		verify(doctorRepository).findAll();
	}

	// 3. Get All Doctors - Empty List
	@Test
	void shouldReturnEmptyListWhenNoDoctorsAvailable() {

		when(doctorRepository.findAll()).thenReturn(List.of());

		List<DoctorResponse> responses = doctorService.getAllDoctors();

		assertNotNull(responses);
		assertEquals(0, responses.size());

		verify(doctorRepository).findAll();
	}

	// 4. Get Doctor By ID
	@Test
	void shouldGetDoctorById() {

		Doctor doctor = createDoctor();

		when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));

		DoctorResponse response = doctorService.getDoctorById(1L);

		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("Dr. Rahul Sharma", response.getName());

		verify(doctorRepository).findById(1L);
	}

	// 5. Get Doctor By ID - Not Found
	@Test
	void shouldThrowExceptionWhenDoctorIdNotFound() {

		when(doctorRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> doctorService.getDoctorById(100L));

		verify(doctorRepository).findById(100L);
	}

	// 6. Update Doctor
	@Test
	void shouldUpdateDoctor() {

		Doctor existingDoctor = createDoctor();

		DoctorRequest request = new DoctorRequest("Dr. Amit Sharma", "Neurology", "9876543211", "amit@gmail.com",
				new BigDecimal("700.00"), 15, false);

		when(doctorRepository.findById(1L)).thenReturn(Optional.of(existingDoctor));

		when(doctorRepository.save(any(Doctor.class))).thenAnswer(invocation -> invocation.getArgument(0));

		DoctorResponse response = doctorService.updateDoctor(1L, request);

		assertNotNull(response);
		assertEquals("Dr. Amit Sharma", response.getName());
		assertEquals("Neurology", response.getSpeciality());
		assertEquals("9876543211", response.getPhone());
		assertEquals("amit@gmail.com", response.getEmail());
		assertEquals(new BigDecimal("700.00"), response.getConsultationFee());
		assertEquals(15, response.getExperience());
		assertEquals(false, response.getAvailable());

		verify(doctorRepository).findById(1L);
		verify(doctorRepository).save(existingDoctor);
	}

	// 7. Update Doctor - Not Found
	@Test
	void shouldThrowExceptionWhenUpdatingNonExistingDoctor() {

		when(doctorRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> doctorService.updateDoctor(100L, createDoctorRequest()));

		verify(doctorRepository, never()).save(any(Doctor.class));
	}

	// 8. Delete Doctor
	@Test
	void shouldDeleteDoctor() {

		Doctor doctor = createDoctor();

		when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));

		doctorService.deleteDoctor(1L);

		verify(doctorRepository).findById(1L);
		verify(doctorRepository).delete(doctor);
	}

	// 9. Delete Doctor - Not Found
	@Test
	void shouldThrowExceptionWhenDeletingNonExistingDoctor() {

		when(doctorRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> doctorService.deleteDoctor(100L));

		verify(doctorRepository, never()).delete(any(Doctor.class));
	}

	// 10. Pagination
	@Test
	void shouldGetDoctorsByPagination() {

		Doctor doctor = createDoctor();

		Page<Doctor> doctorPage = new PageImpl<>(List.of(doctor), PageRequest.of(0, 5), 1);

		when(doctorRepository.findAll(any(Pageable.class))).thenReturn(doctorPage);

		var response = doctorService.getAllDoctorsByPagination(0, 5);

		assertNotNull(response);
		assertEquals(1, response.getContent().size());
		assertEquals("Dr. Rahul Sharma", response.getContent().get(0).getName());
		assertEquals(5, response.getPageSize());

		verify(doctorRepository).findAll(any(Pageable.class));
	}

	// 11. Sorting - Ascending
	@Test
	void shouldGetDoctorsByAscendingOrder() {

		List<Doctor> doctors = List.of(createDoctor());

		when(doctorRepository.findAll(any(Sort.class))).thenReturn(doctors);

		List<DoctorResponse> responses = doctorService.getAllDoctorsBySorting("name", "asc");

		assertEquals(1, responses.size());
		assertEquals("Dr. Rahul Sharma", responses.get(0).getName());

		verify(doctorRepository).findAll(any(Sort.class));
	}

	// 12. Sorting - Descending
	@Test
	void shouldGetDoctorsByDescendingOrder() {

		List<Doctor> doctors = List.of(createDoctor());

		when(doctorRepository.findAll(any(Sort.class))).thenReturn(doctors);

		List<DoctorResponse> responses = doctorService.getAllDoctorsBySorting("name", "desc");

		assertEquals(1, responses.size());

		verify(doctorRepository).findAll(any(Sort.class));
	}

	// 13. Sorting - Invalid Field
	@Test
	void shouldThrowExceptionForInvalidSortField() {

		assertThrows(IllegalArgumentException.class, () -> doctorService.getAllDoctorsBySorting("invalidField", "asc"));

		verify(doctorRepository, never()).findAll(any(Sort.class));
	}

	// 14. Sorting - Invalid Direction
	@Test
	void shouldThrowExceptionForInvalidSortDirection() {

		assertThrows(IllegalArgumentException.class, () -> doctorService.getAllDoctorsBySorting("name", "invalid"));

		verify(doctorRepository, never()).findAll(any(Sort.class));
	}

	// 15. Search Doctor By Name
	@Test
	void shouldGetDoctorsByName() {

		when(doctorRepository.findByName("Dr. Rahul Sharma")).thenReturn(List.of(createDoctor()));

		List<DoctorResponse> responses = doctorService.getAllDoctorsByName("Dr. Rahul Sharma");

		assertEquals(1, responses.size());

		verify(doctorRepository).findByName("Dr. Rahul Sharma");
	}

	// 16. Search Doctor By Speciality
	@Test
	void shouldGetDoctorsBySpeciality() {

		when(doctorRepository.findBySpeciality("Cardiology")).thenReturn(List.of(createDoctor()));

		List<DoctorResponse> responses = doctorService.getAllDoctorsBySpeciality("Cardiology");

		assertEquals(1, responses.size());
		assertEquals("Cardiology", responses.get(0).getSpeciality());

		verify(doctorRepository).findBySpeciality("Cardiology");
	}

	// 17. Search Doctor By Phone
	@Test
	void shouldGetDoctorByPhone() {

		when(doctorRepository.findByPhone("9876543210")).thenReturn(Optional.of(createDoctor()));

		DoctorResponse response = doctorService.getDoctorByPhone("9876543210");

		assertNotNull(response);
		assertEquals("9876543210", response.getPhone());

		verify(doctorRepository).findByPhone("9876543210");
	}

	// 18. Search Doctor By Phone - Not Found
	@Test
	void shouldThrowExceptionWhenPhoneNotFound() {

		when(doctorRepository.findByPhone("1111111111")).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> doctorService.getDoctorByPhone("1111111111"));

		verify(doctorRepository).findByPhone("1111111111");
	}

	// 19. Search Doctor By Email
	@Test
	void shouldGetDoctorByEmail() {

		when(doctorRepository.findByEmail("rahul@gmail.com")).thenReturn(Optional.of(createDoctor()));

		DoctorResponse response = doctorService.getDoctorByEmail("rahul@gmail.com");

		assertNotNull(response);
		assertEquals("rahul@gmail.com", response.getEmail());

		verify(doctorRepository).findByEmail("rahul@gmail.com");
	}

	// 20. Search Doctor By Email - Not Found
	@Test
	void shouldThrowExceptionWhenEmailNotFound() {

		when(doctorRepository.findByEmail("unknown@gmail.com")).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> doctorService.getDoctorByEmail("unknown@gmail.com"));

		verify(doctorRepository).findByEmail("unknown@gmail.com");
	}

	// 21. Search Doctor By Consultation Fee
	@Test
	void shouldGetDoctorsByConsultationFee() {

		BigDecimal fee = new BigDecimal("500.00");

		when(doctorRepository.findByConsultationFee(fee)).thenReturn(List.of(createDoctor()));

		List<DoctorResponse> responses = doctorService.getAllDoctorsByConsultationFee(fee);

		assertEquals(1, responses.size());
		assertEquals(fee, responses.get(0).getConsultationFee());

		verify(doctorRepository).findByConsultationFee(fee);
	}

	// 22. Search Doctor By Experience
	@Test
	void shouldGetDoctorsByExperience() {

		when(doctorRepository.findByExperience(10)).thenReturn(List.of(createDoctor()));

		List<DoctorResponse> responses = doctorService.getAllDoctorsByExperience(10);

		assertEquals(1, responses.size());
		assertEquals(10, responses.get(0).getExperience());

		verify(doctorRepository).findByExperience(10);
	}

	// 23. Search Doctor By Availability
	@Test
	void shouldGetDoctorsByAvailability() {

		when(doctorRepository.findByAvailable(true)).thenReturn(List.of(createDoctor()));

		List<DoctorResponse> responses = doctorService.getAllDoctorsByAvailable(true);

		assertEquals(1, responses.size());
		assertEquals(true, responses.get(0).getAvailable());

		verify(doctorRepository).findByAvailable(true);
	}
}
