package com.hms.service;

import java.util.List;

import com.hms.dto.request.AppointmentRequest;
import com.hms.dto.request.AppointmentStatusRequest;
import com.hms.dto.response.AppointmentResponse;

import jakarta.validation.Valid;

public interface AppointmentService {

	AppointmentResponse createAppointment(AppointmentRequest appointmentRequest);

	List<AppointmentResponse> getAllAppointments();

	AppointmentResponse getAppointmentById(Long id);

	List<AppointmentResponse> getAppointmentByPatientId(Long id);

	List<AppointmentResponse> getAppointmentsByDoctorId(Long id);

	AppointmentResponse updateAppointmentById(Long id, AppointmentRequest appointmentRequest);

	AppointmentResponse updateAppointmentStatus(Long id, @Valid AppointmentStatusRequest statusRequest);

}
