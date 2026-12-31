package com.hms.mapper;

import org.springframework.stereotype.Component;

import com.hms.dto.request.AppointmentRequest;
import com.hms.dto.response.AppointmentResponse;
import com.hms.entity.Appointment;

@Component
public class AppointmentMapper {

	public Appointment toEntity(AppointmentRequest request) {

		Appointment appointment = new Appointment();

		appointment.setAppointmentDate(request.getAppointmentDate());
		appointment.setAppointmentTime(request.getAppointmentTime());
		appointment.setReason(request.getReason());

		return appointment;
	}

	public AppointmentResponse toResponse(Appointment appointment) {

		AppointmentResponse response = new AppointmentResponse();

		response.setId(appointment.getId());

		response.setPatientId(appointment.getPatient().getId());
		response.setPatientName(appointment.getPatient().getName());

		response.setDoctorId(appointment.getDoctor().getId());
		response.setDoctorName(appointment.getDoctor().getName());
		response.setDoctorSpeciality(appointment.getDoctor().getSpeciality());

		response.setAppointmentDate(appointment.getAppointmentDate());
		response.setAppointmentTime(appointment.getAppointmentTime());
		response.setStatus(appointment.getStatus());
		response.setReason(appointment.getReason());

		return response;
	}
}
