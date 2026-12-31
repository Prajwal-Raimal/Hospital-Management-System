package com.hms.service;

import java.time.LocalDate;
import java.util.List;

import com.hms.dto.request.PatientRequest;
import com.hms.dto.response.PageResponse;
import com.hms.dto.response.PatientResponse;

public interface PatientService {

	PatientResponse createPatient(PatientRequest patientRequest);

	List<PatientResponse> getAllPatients();

	PatientResponse getPatientById(Long id);

	PatientResponse updatePatientById(Long id, PatientRequest patientRequest);

	void deletePatientById(Long id);

	PageResponse<PatientResponse> getAllPatientsByPagination(int page, int size);

	List<PatientResponse> getAllPatientsBySorting(String sortBy, String direction);

	List<PatientResponse> getPatientByName(String name);

	List<PatientResponse> getPatientByGender(String gender);

	List<PatientResponse> getPatientByDob(LocalDate dateOfBirth);

	PatientResponse getPatientByPhone(String phone);

	PatientResponse getPatientByEmail(String email);

	List<PatientResponse> getPatientByAddress(String address);

}
