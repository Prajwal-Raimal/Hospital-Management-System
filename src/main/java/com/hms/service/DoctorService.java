package com.hms.service;

import java.math.BigDecimal;
import java.util.List;

import com.hms.dto.request.DoctorRequest;
import com.hms.dto.response.DoctorResponse;
import com.hms.dto.response.PageResponse;

import jakarta.validation.Valid;

public interface DoctorService {

	DoctorResponse createDoctor( DoctorRequest doctorRequest);

	List<DoctorResponse> getAllDoctors();

	DoctorResponse getDoctorById(Long id);

	DoctorResponse updateDoctor(Long id,  DoctorRequest doctorRequest);

	void deleteDoctor(Long id);

	PageResponse<DoctorResponse> getAllDoctorsByPagination(int page, int size);

	List<DoctorResponse> getAllDoctorsBySorting(String sortBy, String direction);

	List<DoctorResponse> getAllDoctorsByName(String name);

	List<DoctorResponse> getAllDoctorsBySpeciality(String speciality);

	DoctorResponse getDoctorByPhone(String phone);

	DoctorResponse getDoctorByEmail(String email);

	List<DoctorResponse> getAllDoctorsByConsultationFee(BigDecimal consultationFee);

	List<DoctorResponse> getAllDoctorsByExperience(Integer experience);

	List<DoctorResponse> getAllDoctorsByAvailable(Boolean available);

}
