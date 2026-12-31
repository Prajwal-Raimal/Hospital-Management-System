package com.hms.service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import com.hms.service.AppointmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

	private final AppointmentRepository appointmentRepository;
	private final AppointmentMapper appointmentMapper;
	private final PatientRepository patientRepository;
	private final DoctorRepository doctorRepository;

	@Override
	@Transactional
	public AppointmentResponse createAppointment(AppointmentRequest appointmentRequest) {

		Patient patient = patientRepository.findById(appointmentRequest.getPatientId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Patient not found With that ID" + appointmentRequest.getPatientId()));

		Doctor doctor = doctorRepository.findById(appointmentRequest.getDoctorId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Doctor not found with that ID" + appointmentRequest.getDoctorId()));

		if (!Boolean.TRUE.equals(doctor.getAvailable())) {
			throw new DuplicateResourceException("Doctor is currently unavailable");
		}

		LocalDate appointmentDate = appointmentRequest.getAppointmentDate();
		if (appointmentDate.isBefore(LocalDate.now())) {
			throw new IllegalArgumentException("Appointment Date cannot be in the past");
		}

		if (appointmentDate.isEqual(LocalDate.now())
				&& appointmentRequest.getAppointmentTime().isBefore(LocalTime.now())) {
			throw new IllegalArgumentException("Appointment time cannot be in the past");
		}

		boolean doctorAlreadyBooked = appointmentRepository
				.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(doctor.getId(), appointmentDate,
						appointmentRequest.getAppointmentTime(), AppointmentStatus.CANCELLED);
		if (doctorAlreadyBooked) {
			throw new DuplicateResourceException("Doctor already has an appointment at this date and time");
		}

		boolean patientAlreadyBooked = appointmentRepository
				.existsByPatientIdAndAppointmentDateAndAppointmentTimeAndStatusNot(patient.getId(), appointmentDate,
						appointmentRequest.getAppointmentTime(), AppointmentStatus.CANCELLED);

		if (patientAlreadyBooked) {
			throw new DuplicateResourceException("Patient already has an appointment at this date and time");
		}

		Appointment appointment = appointmentMapper.toEntity(appointmentRequest);

		appointment.setPatient(patient);
		appointment.setDoctor(doctor);

		appointment.setStatus(AppointmentStatus.BOOKED);

		Appointment savedAppointment = appointmentRepository.save(appointment);

		return appointmentMapper.toResponse(savedAppointment);
	}

	@Override
	public List<AppointmentResponse> getAllAppointments() {
		List<Appointment> existingAppointment = appointmentRepository.findAll();
		return existingAppointment.stream().map(appointmentMapper::toResponse).toList();
	}

	@Override
	public AppointmentResponse getAppointmentById(Long id) {
		Appointment appointment = appointmentRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Appointment not found With ID" + id));
		return appointmentMapper.toResponse(appointment);
	}

	@Override
	public List<AppointmentResponse> getAppointmentByPatientId(Long id) {
		patientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID " + id));
		List<Appointment> appointments = appointmentRepository.findByPatientId(id);
		return appointments.stream().map(appointmentMapper::toResponse).toList();
	}

	@Override
	public List<AppointmentResponse> getAppointmentsByDoctorId(Long id) {
		doctorRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID " + id));
		List<Appointment> appointments = appointmentRepository.findByDoctorId(id);
		return appointments.stream().map(appointmentMapper::toResponse).toList();
	}

	@Override
	public AppointmentResponse updateAppointmentById(Long id, AppointmentRequest appointmentRequest) {
		Appointment appointment = appointmentRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Appointment Not found With Id " + id));

		if (appointment.getStatus() == AppointmentStatus.COMPLETED
				|| appointment.getStatus() == AppointmentStatus.CANCELLED) {
			throw new IllegalArgumentException("Completed or cancelled appointments cannot be updated");
		}

		Patient patient = patientRepository.findById(appointmentRequest.getPatientId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Patient not found With that ID" + appointmentRequest.getPatientId()));

		Doctor doctor = doctorRepository.findById(appointmentRequest.getDoctorId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Doctor not found with that ID" + appointmentRequest.getDoctorId()));

		if (!Boolean.TRUE.equals(doctor.getAvailable())) {
			throw new IllegalArgumentException("Doctor is currently unavailable");
		}

		LocalDate appointmentDate = appointmentRequest.getAppointmentDate();
		LocalTime appointmentTime = appointmentRequest.getAppointmentTime();

		if (appointmentDate.isBefore(LocalDate.now())) {
			throw new IllegalArgumentException("Appointment date cannot be in the past");
		}

		if (appointmentDate.isEqual(LocalDate.now()) && appointmentTime.isBefore(LocalTime.now())) {
			throw new IllegalArgumentException("Appointment time cannot be in the past");
		}

		boolean doctorAlreadyBooked = appointmentRepository
				.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(doctor.getId(), appointmentDate,
						appointmentTime, AppointmentStatus.CANCELLED);

		if (doctorAlreadyBooked && (!appointment.getDoctor().getId().equals(doctor.getId())
				|| !appointment.getAppointmentDate().equals(appointmentDate)
				|| !appointment.getAppointmentTime().equals(appointmentTime))) {
			throw new DuplicateResourceException("Doctor already has an appointment at this date and time");
		}

		boolean patientAlreadyBooked = appointmentRepository
				.existsByPatientIdAndAppointmentDateAndAppointmentTimeAndStatusNot(patient.getId(), appointmentDate,
						appointmentTime, AppointmentStatus.CANCELLED);

		if (patientAlreadyBooked && (!appointment.getPatient().getId().equals(patient.getId())
				|| !appointment.getAppointmentDate().equals(appointmentDate)
				|| !appointment.getAppointmentTime().equals(appointmentTime))) {
			throw new DuplicateResourceException("Patient already has an appointment at this date and time");
		}

		appointment.setPatient(patient);
		appointment.setDoctor(doctor);
		appointment.setAppointmentDate(appointmentDate);
		appointment.setAppointmentTime(appointmentTime);
		appointment.setReason(appointmentRequest.getReason());

		Appointment updatedAppointment = appointmentRepository.save(appointment);

		return appointmentMapper.toResponse(updatedAppointment);
	}

	@Override
	public AppointmentResponse updateAppointmentStatus(Long id, @Valid AppointmentStatusRequest statusRequest) {
		Appointment appointment = appointmentRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Appointment Not found With Id " + id));

		AppointmentStatus currentStatus = appointment.getStatus();
		AppointmentStatus newStatus = statusRequest.getStatus();

		if (currentStatus == newStatus) {
			throw new IllegalArgumentException("Appointment already has status: " + currentStatus);
		}

		boolean validTransition = switch (currentStatus) {
		case BOOKED -> newStatus == AppointmentStatus.CONFIRMED || newStatus == AppointmentStatus.CANCELLED;

		case CONFIRMED -> newStatus == AppointmentStatus.COMPLETED || newStatus == AppointmentStatus.CANCELLED
				|| newStatus == AppointmentStatus.NO_SHOW;

		case CANCELLED, COMPLETED, NO_SHOW -> false;
		};

		if (!validTransition) {
			throw new IllegalArgumentException(
					"Cannot change appointment status from " + currentStatus + " to " + newStatus);
		}

		appointment.setStatus(newStatus);

		Appointment updatedAppointment = appointmentRepository.save(appointment);

		return appointmentMapper.toResponse(updatedAppointment);
	}

}
