package com.hms.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hms.entity.Appointment;
import com.hms.enums.AppointmentStatus;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

	List<Appointment> findByPatientId(Long patientId);

	List<Appointment> findByDoctorId(Long doctorId);

	boolean existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(Long doctorId, LocalDate appointmentDate,
			LocalTime appontmentTime, AppointmentStatus status);

	boolean existsByPatientIdAndAppointmentDateAndAppointmentTimeAndStatusNot(Long patientId, LocalDate appontmentDate,
			LocalTime appointmentTime, AppointmentStatus status);

}
