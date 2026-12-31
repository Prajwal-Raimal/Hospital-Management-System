package com.hms.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.entity.Patient;
import com.hms.enums.AppointmentStatus;

@DataJpaTest
@ActiveProfiles("test")
class AppointmentRepositoryTest {

	@Autowired
	private AppointmentRepository appointmentRepository;

	@Autowired
	private PatientRepository patientRepository;

	@Autowired
	private DoctorRepository doctorRepository;

	private Patient createPatient() {
		return patientRepository
				.save(Patient.builder().name("Rahul Sharma").gender("Male").dateOfBirth(LocalDate.of(2000, 5, 15))
						.phone("9876543210").email("rahul@gmail.com").address("Nagpur").build());
	}

	private Doctor createDoctor() {
		return doctorRepository.save(Doctor.builder().name("Dr. Amit Patil").speciality("Cardiologist")
				.phone("9876543211").email("amit@gmail.com").consultationFee(new BigDecimal("500.00")).experience(10)
				.available(true).build());
	}

	private Appointment createAppointment() {
		Patient patient = createPatient();
		Doctor doctor = createDoctor();

		return Appointment.builder().patient(patient).doctor(doctor).appointmentDate(LocalDate.of(2026, 12, 30))
				.appointmentTime(LocalTime.of(10, 30)).status(AppointmentStatus.BOOKED).reason("Regular checkup")
				.build();
	}

	@Test
	void shouldSaveAppointment() {
		Appointment appointment = appointmentRepository.save(createAppointment());

		assertNotNull(appointment.getId());
		assertEquals("Rahul Sharma", appointment.getPatient().getName());
		assertEquals("Dr. Amit Patil", appointment.getDoctor().getName());
		assertEquals(AppointmentStatus.BOOKED, appointment.getStatus());
	}

	@Test
	void shouldFindAppointmentById() {
		Appointment appointment = appointmentRepository.save(createAppointment());

		Optional<Appointment> result = appointmentRepository.findById(appointment.getId());

		assertTrue(result.isPresent());
		assertEquals(appointment.getId(), result.get().getId());
	}

	@Test
	void shouldReturnEmptyWhenAppointmentIdDoesNotExist() {
		Optional<Appointment> result = appointmentRepository.findById(999L);

		assertTrue(result.isEmpty());
	}

	@Test
	void shouldFindAllAppointments() {

		Patient patient = createPatient();
		Doctor doctor = createDoctor();

		Appointment appointment1 = Appointment.builder().patient(patient).doctor(doctor)
				.appointmentDate(LocalDate.of(2026, 12, 30)).appointmentTime(LocalTime.of(10, 30))
				.status(AppointmentStatus.BOOKED).reason("Regular checkup").build();

		Appointment appointment2 = Appointment.builder().patient(patient).doctor(doctor)
				.appointmentDate(LocalDate.of(2026, 12, 30)).appointmentTime(LocalTime.of(11, 30))
				.status(AppointmentStatus.CONFIRMED).reason("Follow-up").build();

		appointmentRepository.save(appointment1);
		appointmentRepository.save(appointment2);

		List<Appointment> appointments = appointmentRepository.findAll();

		assertEquals(2, appointments.size());
	}

	@Test
	void shouldDeleteAppointment() {
		Appointment appointment = appointmentRepository.save(createAppointment());
		Long appointmentId = appointment.getId();

		appointmentRepository.deleteById(appointmentId);

		Optional<Appointment> result = appointmentRepository.findById(appointmentId);

		assertTrue(result.isEmpty());
	}

	@Test
	void shouldFindAppointmentsByPatientId() {
		Appointment appointment = appointmentRepository.save(createAppointment());

		List<Appointment> appointments = appointmentRepository.findByPatientId(appointment.getPatient().getId());

		assertEquals(1, appointments.size());
		assertEquals(appointment.getPatient().getId(), appointments.get(0).getPatient().getId());
	}

	@Test
	void shouldFindAppointmentsByDoctorId() {
		Appointment appointment = appointmentRepository.save(createAppointment());

		List<Appointment> appointments = appointmentRepository.findByDoctorId(appointment.getDoctor().getId());

		assertEquals(1, appointments.size());
		assertEquals(appointment.getDoctor().getId(), appointments.get(0).getDoctor().getId());
	}

	@Test
	void shouldReturnTrueWhenDoctorHasAppointmentSlotConflict() {
		Appointment appointment = appointmentRepository.save(createAppointment());

		boolean result = appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
				appointment.getDoctor().getId(), appointment.getAppointmentDate(), appointment.getAppointmentTime(),
				AppointmentStatus.CANCELLED);

		assertTrue(result);
	}

	@Test
	void shouldReturnFalseWhenDoctorHasNoAppointmentSlotConflict() {
		Appointment appointment = appointmentRepository.save(createAppointment());

		boolean result = appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
				appointment.getDoctor().getId(), appointment.getAppointmentDate(), appointment.getAppointmentTime(),
				AppointmentStatus.BOOKED);

		assertFalse(result);
	}

	@Test
	void shouldReturnTrueWhenPatientHasAppointmentSlotConflict() {
		Appointment appointment = appointmentRepository.save(createAppointment());

		boolean result = appointmentRepository.existsByPatientIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
				appointment.getPatient().getId(), appointment.getAppointmentDate(), appointment.getAppointmentTime(),
				AppointmentStatus.CANCELLED);

		assertTrue(result);
	}

	@Test
	void shouldReturnFalseWhenPatientHasNoAppointmentSlotConflict() {
		Appointment appointment = appointmentRepository.save(createAppointment());

		boolean result = appointmentRepository.existsByPatientIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
				appointment.getPatient().getId(), appointment.getAppointmentDate(), appointment.getAppointmentTime(),
				AppointmentStatus.BOOKED);

		assertFalse(result);
	}
}
