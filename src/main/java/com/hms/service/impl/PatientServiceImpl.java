package com.hms.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.hms.dto.request.PatientRequest;
import com.hms.dto.response.PageResponse;
import com.hms.dto.response.PatientResponse;
import com.hms.entity.Patient;
import com.hms.exception.ResourceNotFoundException;
import com.hms.mapper.PatientMapper;
import com.hms.repository.PatientRepository;
import com.hms.service.PatientService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

	private final PatientRepository patientRepository;
	private final PatientMapper patientMapper;

	@Override
	public PatientResponse createPatient(@Valid PatientRequest patientRequest) {
		Patient patient = patientMapper.toEntity(patientRequest);
		Patient savedPatient = patientRepository.save(patient);
		return patientMapper.toResponse(savedPatient);
	}

	@Override
	public List<PatientResponse> getAllPatients() {
		List<Patient> patients = patientRepository.findAll();
		return patients.stream().map(patientMapper::toResponse).toList();
	}

	@Override
	public PatientResponse getPatientById(Long id) {
		Patient patient = patientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID " + id));
		return patientMapper.toResponse(patient);
	}

	@Override
	public PatientResponse updatePatientById(Long id, @Valid PatientRequest patientRequest) {
		Patient existingPatient = patientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID " + id));
		existingPatient.setName(patientRequest.getName());
		existingPatient.setGender(patientRequest.getGender());
		existingPatient.setDateOfBirth(patientRequest.getDateOfBirth());
		existingPatient.setPhone(patientRequest.getPhone());
		existingPatient.setEmail(patientRequest.getEmail());
		existingPatient.setAddress(patientRequest.getAddress());
		Patient savedPatient = patientRepository.save(existingPatient);
		return patientMapper.toResponse(savedPatient);
	}

	@Override
	public void deletePatientById(Long id) {
		Patient existingPatient = patientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID " + id));
		patientRepository.delete(existingPatient);
	}

	@Override
	public PageResponse<PatientResponse> getAllPatientsByPagination(int page, int size) {
		Pageable pageable = PageRequest.of(page, size);

		Page<Patient> patientPages = patientRepository.findAll(pageable);

		List<PatientResponse> patientList = patientPages.getContent().stream().map(patientMapper::toResponse).toList();

		PageResponse<PatientResponse> pageResponse = new PageResponse();

		pageResponse.setContent(patientList);
		pageResponse.setPageNumber(patientPages.getNumber());
		pageResponse.setPageSize(patientPages.getSize());
		pageResponse.setFirst(patientPages.isFirst());
		pageResponse.setLast(patientPages.isLast());
		pageResponse.setHasNext(patientPages.hasNext());
		pageResponse.setHasPrevious(patientPages.hasPrevious());
		return pageResponse;
	}

	@Override
	public List<PatientResponse> getAllPatientsBySorting(String sortBy, String direction) {
		List<String> allowedFields = List.of("id", "name", "gender", "phone", "email", "dateOfBirth", "address");

		if (!allowedFields.contains(sortBy)) {
			throw new IllegalArgumentException("Invalid sorting field: " + sortBy);
		}

		Sort sort;

		if ("asc".equalsIgnoreCase(direction)) {
			sort = Sort.by(sortBy).ascending();
		} else if ("desc".equalsIgnoreCase(direction)) {
			sort = Sort.by(sortBy).descending();
		} else {
			throw new IllegalArgumentException("Direction must be asc or desc");
		}

		if ("id".equals(sortBy)) {
			sort = sort.and(Sort.by("id").ascending());
		}

		List<Patient> patients = patientRepository.findAll(sort);
		return patients.stream().map(patientMapper::toResponse).toList();
	}

	@Override
	public List<PatientResponse> getPatientByName(String name) {
		List<Patient> patients = patientRepository.findByName(name);
		return patients.stream().map(patientMapper::toResponse).toList();
	}

	@Override
	public List<PatientResponse> getPatientByGender(String gender) {
		List<Patient> patients = patientRepository.findByGender(gender);
		return patients.stream().map(patientMapper::toResponse).toList();
	}

	@Override
	public List<PatientResponse> getPatientByDob(LocalDate dateOfBirth) {
		List<Patient> patients = patientRepository.findByDateOfBirth(dateOfBirth);
		return patients.stream().map(patientMapper::toResponse).toList();
	}

	@Override
	public PatientResponse getPatientByPhone(String phone) {
		Patient patient = patientRepository.findByPhone(phone)
				.orElseThrow(() -> new ResourceNotFoundException("Patient phone not found " + phone));
		return patientMapper.toResponse(patient);
	}

	@Override
	public PatientResponse getPatientByEmail(String email) {
		Patient patient = patientRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("Patient email not found " + email));
		return patientMapper.toResponse(patient);
	}

	@Override
	public List<PatientResponse> getPatientByAddress(String address) {
		List<Patient> patients = patientRepository.findByAddress(address);
		return patients.stream().map(patientMapper::toResponse).toList();
	}

}
