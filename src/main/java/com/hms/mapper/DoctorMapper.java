package com.hms.mapper;

import org.springframework.stereotype.Component;

import com.hms.dto.request.DoctorRequest;
import com.hms.dto.response.DoctorResponse;
import com.hms.entity.Doctor;

@Component
public class DoctorMapper {

	public Doctor toEntity(DoctorRequest request) {
		Doctor doctor = new Doctor();

		doctor.setName(request.getName());
		doctor.setSpeciality(request.getSpeciality());
		doctor.setPhone(request.getPhone());
		doctor.setEmail(request.getEmail());
		doctor.setConsultationFee(request.getConsultationFee());
		doctor.setExperience(request.getExperience());
		doctor.setAvailable(request.getAvailable());

		return doctor;
	}

	public DoctorResponse toResponse(Doctor doctor) {
		DoctorResponse response = new DoctorResponse();
		response.setId(doctor.getId());
		response.setName(doctor.getName());
		response.setSpeciality(doctor.getSpeciality());
		response.setPhone(doctor.getPhone());
		response.setEmail(doctor.getEmail());
		response.setConsultationFee(doctor.getConsultationFee());
		response.setExperience(doctor.getExperience());
		response.setAvailable(doctor.getAvailable());
		return response;
	}
}
