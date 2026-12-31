package com.hms.mapper;

import org.springframework.stereotype.Component;

import com.hms.dto.request.PatientRequest;
import com.hms.dto.response.PatientResponse;
import com.hms.entity.Patient;

@Component
public class PatientMapper {

	public Patient toEntity(PatientRequest request) {
		Patient patient = new Patient();

		patient.setName(request.getName());
		patient.setGender(request.getGender());
		patient.setDateOfBirth(request.getDateOfBirth());
		patient.setPhone(request.getPhone());
		patient.setEmail(request.getEmail());
		patient.setAddress(request.getAddress());

		return patient;
	}

	public PatientResponse toResponse(Patient patient) {
		PatientResponse response = new PatientResponse();
		response.setId(patient.getId());
		response.setName(patient.getName());
		response.setGender(patient.getGender());
		response.setDateOfBirth(patient.getDateOfBirth());
		response.setPhone(patient.getPhone());
		response.setEmail(patient.getEmail());
		response.setAddress(patient.getAddress());
		return response;
	}
}
