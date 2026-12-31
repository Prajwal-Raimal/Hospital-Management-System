package com.hms.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hms.dto.request.AppointmentRequest;
import com.hms.dto.request.AppointmentStatusRequest;
import com.hms.dto.response.AppointmentResponse;
import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.entity.Patient;
import com.hms.enums.AppointmentStatus;
import com.hms.exception.DuplicateResourceException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.mapper.AppointmentMapper;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PatientRepository;
import com.hms.service.impl.AppointmentServiceImpl;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceImplTest {

	@Mock
	private AppointmentRepository appointmentRepository;

	@Mock
	private PatientRepository patientRepository;

	@Mock
	private DoctorRepository doctorRepository;

	@Spy
	private AppointmentMapper appointmentMapper = new AppointmentMapper();

	@InjectMocks
	private AppointmentServiceImpl appointmentService;

	// Helper method to create Patient
	private Patient createPatient() {
		Patient patient = new Patient();
		patient.setId(1L);
		patient.setName("Rahul Sharma");
		patient.setGender("Male");
		patient.setPhone("9876543210");
		patient.setEmail("rahul@gmail.com");
		return patient;
	}

	// Helper method to create Doctor
	private Doctor createDoctor() {
		Doctor doctor = new Doctor();
		doctor.setId(2L);
		doctor.setName("Dr. Amit Patil");
		doctor.setSpeciality("Cardiology");
		doctor.setPhone("9876543211");
		doctor.setEmail("amit@gmail.com");
		doctor.setAvailable(true);
		return doctor;
	}

	// Helper method to create AppointmentRequest
	private AppointmentRequest createAppointmentRequest() {
		return new AppointmentRequest(1L, 2L, LocalDate.now().plusDays(10), LocalTime.of(10, 30),
				"Regular health checkup");
	}

	// Helper method to create Appointment entity
	private Appointment createAppointment() {
		Appointment appointment = new Appointment();
		appointment.setId(1L);
		appointment.setPatient(createPatient());
		appointment.setDoctor(createDoctor());
		appointment.setAppointmentDate(LocalDate.now().plusDays(10));
		appointment.setAppointmentTime(LocalTime.of(10, 30));
		appointment.setStatus(AppointmentStatus.BOOKED);
		appointment.setReason("Regular health checkup");
		return appointment;
	}

	// 1. Create Appointment
	@Test
	void shouldCreateAppointment() {

		AppointmentRequest request = createAppointmentRequest();

		when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));

		when(doctorRepository.findById(2L)).thenReturn(Optional.of(createDoctor()));

		when(appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(any(), any(), any(),
				any())).thenReturn(false);

		when(appointmentRepository.existsByPatientIdAndAppointmentDateAndAppointmentTimeAndStatusNot(any(), any(),
				any(), any())).thenReturn(false);

		when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> {
			Appointment appointment = invocation.getArgument(0);
			appointment.setId(1L);
			return appointment;
		});

		AppointmentResponse response = appointmentService.createAppointment(request);

		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals(1L, response.getPatientId());
		assertEquals(2L, response.getDoctorId());
		assertEquals(AppointmentStatus.BOOKED, response.getStatus());
		assertEquals("Regular health checkup", response.getReason());

		verify(appointmentRepository).save(any(Appointment.class));
	}

	// 2. Create Appointment - Patient Not Found
	@Test
	void shouldThrowExceptionWhenPatientNotFound() {

		when(patientRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class,
				() -> appointmentService.createAppointment(createAppointmentRequest()));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 3. Create Appointment - Doctor Not Found
	@Test
	void shouldThrowExceptionWhenDoctorNotFound() {

		when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));

		when(doctorRepository.findById(2L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class,
				() -> appointmentService.createAppointment(createAppointmentRequest()));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 4. Create Appointment - Doctor Unavailable
	@Test
	void shouldThrowExceptionWhenDoctorIsUnavailable() {

		Doctor doctor = createDoctor();
		doctor.setAvailable(false);

		when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));

		when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));

		assertThrows(DuplicateResourceException.class,
				() -> appointmentService.createAppointment(createAppointmentRequest()));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 5. Create Appointment - Past Date
	@Test
	void shouldThrowExceptionWhenAppointmentDateIsInPast() {

		AppointmentRequest request = createAppointmentRequest();
		request.setAppointmentDate(LocalDate.now().minusDays(1));

		when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));

		when(doctorRepository.findById(2L)).thenReturn(Optional.of(createDoctor()));

		assertThrows(IllegalArgumentException.class, () -> appointmentService.createAppointment(request));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 6. Create Appointment - Past Time Today
	@Test
	void shouldThrowExceptionWhenAppointmentTimeIsInPastToday() {

		AppointmentRequest request = createAppointmentRequest();
		request.setAppointmentDate(LocalDate.now());
		request.setAppointmentTime(LocalTime.now().minusMinutes(2));

		when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));

		when(doctorRepository.findById(2L)).thenReturn(Optional.of(createDoctor()));

		assertThrows(IllegalArgumentException.class, () -> appointmentService.createAppointment(request));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 7. Create Appointment - Doctor Already Booked
	@Test
	void shouldThrowExceptionWhenDoctorAlreadyBooked() {

		when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));

		when(doctorRepository.findById(2L)).thenReturn(Optional.of(createDoctor()));

		when(appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(any(), any(), any(),
				any())).thenReturn(true);

		assertThrows(DuplicateResourceException.class,
				() -> appointmentService.createAppointment(createAppointmentRequest()));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 8. Create Appointment - Patient Already Booked
	@Test
	void shouldThrowExceptionWhenPatientAlreadyBooked() {

		when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));

		when(doctorRepository.findById(2L)).thenReturn(Optional.of(createDoctor()));

		when(appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(any(), any(), any(),
				any())).thenReturn(false);

		when(appointmentRepository.existsByPatientIdAndAppointmentDateAndAppointmentTimeAndStatusNot(any(), any(),
				any(), any())).thenReturn(true);

		assertThrows(DuplicateResourceException.class,
				() -> appointmentService.createAppointment(createAppointmentRequest()));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 9. Get All Appointments
	@Test
	void shouldGetAllAppointments() {

		when(appointmentRepository.findAll()).thenReturn(List.of(createAppointment()));

		List<AppointmentResponse> responses = appointmentService.getAllAppointments();

		assertEquals(1, responses.size());
		assertEquals("Rahul Sharma", responses.get(0).getPatientName());
		assertEquals("Dr. Amit Patil", responses.get(0).getDoctorName());

		verify(appointmentRepository).findAll();
	}

	// 10. Get All Appointments - Empty List
	@Test
	void shouldReturnEmptyListWhenNoAppointmentsExist() {

		when(appointmentRepository.findAll()).thenReturn(List.of());

		List<AppointmentResponse> responses = appointmentService.getAllAppointments();

		assertNotNull(responses);
		assertEquals(0, responses.size());

		verify(appointmentRepository).findAll();
	}

	// 11. Get Appointment By ID
	@Test
	void shouldGetAppointmentById() {

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(createAppointment()));

		AppointmentResponse response = appointmentService.getAppointmentById(1L);

		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals(AppointmentStatus.BOOKED, response.getStatus());

		verify(appointmentRepository).findById(1L);
	}

	// 12. Get Appointment By ID - Not Found
	@Test
	void shouldThrowExceptionWhenAppointmentIdNotFound() {

		when(appointmentRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> appointmentService.getAppointmentById(100L));
	}

	// 13. Get Appointments By Patient ID
	@Test
	void shouldGetAppointmentsByPatientId() {

		when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));

		when(appointmentRepository.findByPatientId(1L)).thenReturn(List.of(createAppointment()));

		List<AppointmentResponse> responses = appointmentService.getAppointmentByPatientId(1L);

		assertEquals(1, responses.size());
		assertEquals(1L, responses.get(0).getPatientId());

		verify(appointmentRepository).findByPatientId(1L);
	}

	// 14. Get Appointments By Patient ID - Not Found
	@Test
	void shouldThrowExceptionWhenPatientIdNotFoundForAppointments() {

		when(patientRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> appointmentService.getAppointmentByPatientId(100L));
	}

	// 15. Get Appointments By Doctor ID
	@Test
	void shouldGetAppointmentsByDoctorId() {

		when(doctorRepository.findById(2L)).thenReturn(Optional.of(createDoctor()));

		when(appointmentRepository.findByDoctorId(2L)).thenReturn(List.of(createAppointment()));

		List<AppointmentResponse> responses = appointmentService.getAppointmentsByDoctorId(2L);

		assertEquals(1, responses.size());
		assertEquals(2L, responses.get(0).getDoctorId());

		verify(appointmentRepository).findByDoctorId(2L);
	}

	// 16. Get Appointments By Doctor ID - Not Found
	@Test
	void shouldThrowExceptionWhenDoctorIdNotFoundForAppointments() {

		when(doctorRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> appointmentService.getAppointmentsByDoctorId(100L));
	}

	// 17. Update Appointment
	@Test
	void shouldUpdateAppointment() {

		Appointment appointment = createAppointment();

		AppointmentRequest request = new AppointmentRequest(1L, 2L, LocalDate.now().plusDays(15), LocalTime.of(11, 30),
				"Follow-up consultation");

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

		when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));

		when(doctorRepository.findById(2L)).thenReturn(Optional.of(createDoctor()));

		when(appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(any(), any(), any(),
				any())).thenReturn(false);

		when(appointmentRepository.existsByPatientIdAndAppointmentDateAndAppointmentTimeAndStatusNot(any(), any(),
				any(), any())).thenReturn(false);

		when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

		AppointmentResponse response = appointmentService.updateAppointmentById(1L, request);

		assertNotNull(response);
		assertEquals(LocalDate.now().plusDays(15), response.getAppointmentDate());
		assertEquals(LocalTime.of(11, 30), response.getAppointmentTime());
		assertEquals("Follow-up consultation", response.getReason());

		verify(appointmentRepository).save(appointment);
	}

	// 18. Update Appointment - Not Found
	@Test
	void shouldThrowExceptionWhenUpdatingNonExistingAppointment() {

		when(appointmentRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class,
				() -> appointmentService.updateAppointmentById(100L, createAppointmentRequest()));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 19. Update Completed Appointment
	@Test
	void shouldThrowExceptionWhenUpdatingCompletedAppointment() {

		Appointment appointment = createAppointment();
		appointment.setStatus(AppointmentStatus.COMPLETED);

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

		assertThrows(IllegalArgumentException.class,
				() -> appointmentService.updateAppointmentById(1L, createAppointmentRequest()));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 20. Update Cancelled Appointment
	@Test
	void shouldThrowExceptionWhenUpdatingCancelledAppointment() {

		Appointment appointment = createAppointment();
		appointment.setStatus(AppointmentStatus.CANCELLED);

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

		assertThrows(IllegalArgumentException.class,
				() -> appointmentService.updateAppointmentById(1L, createAppointmentRequest()));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 21. Update Appointment - Doctor Unavailable
	@Test
	void shouldThrowExceptionWhenUpdatingWithUnavailableDoctor() {

		Appointment appointment = createAppointment();
		Doctor doctor = createDoctor();
		doctor.setAvailable(false);

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

		when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));

		when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));

		assertThrows(IllegalArgumentException.class,
				() -> appointmentService.updateAppointmentById(1L, createAppointmentRequest()));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 22. Update Appointment - Past Date
	@Test
	void shouldThrowExceptionWhenUpdatingWithPastDate() {

		AppointmentRequest request = createAppointmentRequest();
		request.setAppointmentDate(LocalDate.now().minusDays(1));

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(createAppointment()));

		when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));

		when(doctorRepository.findById(2L)).thenReturn(Optional.of(createDoctor()));

		assertThrows(IllegalArgumentException.class, () -> appointmentService.updateAppointmentById(1L, request));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 23. Update Appointment - Doctor Conflict
	@Test
	void shouldThrowExceptionWhenUpdatingWithDoctorBookingConflict() {

		Appointment appointment = createAppointment();

		AppointmentRequest request = new AppointmentRequest(1L, 2L, LocalDate.now().plusDays(20), LocalTime.of(12, 30),
				"Follow-up consultation");

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

		when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));

		when(doctorRepository.findById(2L)).thenReturn(Optional.of(createDoctor()));

		when(appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(any(), any(), any(),
				any())).thenReturn(true);

		assertThrows(DuplicateResourceException.class, () -> appointmentService.updateAppointmentById(1L, request));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 24. Update Appointment Status - BOOKED to CONFIRMED
	@Test
	void shouldChangeBookedAppointmentToConfirmed() {

		Appointment appointment = createAppointment();

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

		when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

		AppointmentResponse response = appointmentService.updateAppointmentStatus(1L,
				new AppointmentStatusRequest(AppointmentStatus.CONFIRMED));

		assertEquals(AppointmentStatus.CONFIRMED, response.getStatus());

		verify(appointmentRepository).save(appointment);
	}

	// 25. Update Appointment Status - BOOKED to CANCELLED
	@Test
	void shouldChangeBookedAppointmentToCancelled() {

		Appointment appointment = createAppointment();

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

		when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

		AppointmentResponse response = appointmentService.updateAppointmentStatus(1L,
				new AppointmentStatusRequest(AppointmentStatus.CANCELLED));

		assertEquals(AppointmentStatus.CANCELLED, response.getStatus());
	}

	// 26. Update Appointment Status - CONFIRMED to COMPLETED
	@Test
	void shouldChangeConfirmedAppointmentToCompleted() {

		Appointment appointment = createAppointment();
		appointment.setStatus(AppointmentStatus.CONFIRMED);

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

		when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

		AppointmentResponse response = appointmentService.updateAppointmentStatus(1L,
				new AppointmentStatusRequest(AppointmentStatus.COMPLETED));

		assertEquals(AppointmentStatus.COMPLETED, response.getStatus());
	}

	// 27. Update Appointment Status - CONFIRMED to NO_SHOW
	@Test
	void shouldChangeConfirmedAppointmentToNoShow() {

		Appointment appointment = createAppointment();
		appointment.setStatus(AppointmentStatus.CONFIRMED);

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

		when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

		AppointmentResponse response = appointmentService.updateAppointmentStatus(1L,
				new AppointmentStatusRequest(AppointmentStatus.NO_SHOW));

		assertEquals(AppointmentStatus.NO_SHOW, response.getStatus());
	}

	// 28. Update Appointment Status - Same Status
	@Test
	void shouldThrowExceptionWhenUpdatingToSameStatus() {

		Appointment appointment = createAppointment();

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

		assertThrows(IllegalArgumentException.class, () -> appointmentService.updateAppointmentStatus(1L,
				new AppointmentStatusRequest(AppointmentStatus.BOOKED)));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 29. Update Appointment Status - Invalid Transition
	@Test
	void shouldThrowExceptionForInvalidStatusTransition() {

		Appointment appointment = createAppointment();

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

		assertThrows(IllegalArgumentException.class, () -> appointmentService.updateAppointmentStatus(1L,
				new AppointmentStatusRequest(AppointmentStatus.COMPLETED)));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 30. Update Appointment Status - Terminal Status
	@Test
	void shouldThrowExceptionWhenChangingCompletedAppointmentStatus() {

		Appointment appointment = createAppointment();
		appointment.setStatus(AppointmentStatus.COMPLETED);

		when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

		assertThrows(IllegalArgumentException.class, () -> appointmentService.updateAppointmentStatus(1L,
				new AppointmentStatusRequest(AppointmentStatus.CONFIRMED)));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	// 31. Update Appointment Status - Not Found
	@Test
	void shouldThrowExceptionWhenUpdatingStatusOfNonExistingAppointment() {

		when(appointmentRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> appointmentService.updateAppointmentStatus(100L,
				new AppointmentStatusRequest(AppointmentStatus.CONFIRMED)));

		verify(appointmentRepository, never()).save(any(Appointment.class));
	}
}
