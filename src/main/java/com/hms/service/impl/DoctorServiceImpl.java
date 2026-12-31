package com.hms.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.hms.dto.request.DoctorRequest;
import com.hms.dto.response.DoctorResponse;
import com.hms.dto.response.PageResponse;
import com.hms.entity.Doctor;
import com.hms.exception.ResourceNotFoundException;
import com.hms.mapper.DoctorMapper;
import com.hms.repository.DoctorRepository;
import com.hms.service.DoctorService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

	private final DoctorRepository doctorRepository;
	private final DoctorMapper doctorMapper;

	@Override
	public DoctorResponse createDoctor(DoctorRequest doctorRequest) {
		Doctor doctor = doctorMapper.toEntity(doctorRequest);
		Doctor savedDoctor = doctorRepository.save(doctor);
		return doctorMapper.toResponse(savedDoctor);
	}

	@Override
	public List<DoctorResponse> getAllDoctors() {
		List<Doctor> doctors = doctorRepository.findAll();
		return doctors.stream().map(doctorMapper::toResponse).toList();
	}

	@Override
	public DoctorResponse getDoctorById(Long id) {
		Doctor existingDoctor = doctorRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID " + id));
		return doctorMapper.toResponse(existingDoctor);
	}

	@Override
	public DoctorResponse updateDoctor(Long id, DoctorRequest doctorRequest) {
		Doctor existingDoctor = doctorRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Doctor not found with Id " + id));

		existingDoctor.setName(doctorRequest.getName());
		existingDoctor.setSpeciality(doctorRequest.getSpeciality());
		existingDoctor.setPhone(doctorRequest.getPhone());
		existingDoctor.setEmail(doctorRequest.getEmail());
		existingDoctor.setConsultationFee(doctorRequest.getConsultationFee());
		existingDoctor.setExperience(doctorRequest.getExperience());
		existingDoctor.setAvailable(doctorRequest.getAvailable());

		Doctor savedDoctor = doctorRepository.save(existingDoctor);
		return doctorMapper.toResponse(savedDoctor);
	}

	@Override
	public void deleteDoctor(Long id) {
		Doctor existingDoctor = doctorRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Doctor not found with Id " + id));
		doctorRepository.delete(existingDoctor);
	}

	@Override
	public PageResponse<DoctorResponse> getAllDoctorsByPagination(int page, int size) {
		Pageable pageable = PageRequest.of(page, size);

		Page<Doctor> doctorPages = doctorRepository.findAll(pageable);

		List<DoctorResponse> doctorList = doctorPages.getContent().stream().map(doctorMapper::toResponse).toList();

		PageResponse<DoctorResponse> pageResponse = new PageResponse<>();

		pageResponse.setContent(doctorList);
		pageResponse.setPageNumber(doctorPages.getNumber());
		pageResponse.setPageSize(doctorPages.getSize());
		pageResponse.setFirst(doctorPages.isFirst());
		pageResponse.setLast(doctorPages.isLast());
		pageResponse.setHasNext(doctorPages.hasNext());
		pageResponse.setHasPrevious(doctorPages.hasPrevious());

		return pageResponse;
	}

	@Override
	public List<DoctorResponse> getAllDoctorsBySorting(String sortBy, String direction) {
		List<String> allowedFields = List.of("id", "name", "speciality", "phone", "email", "consultationFee",
				"experience", "available");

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

		List<Doctor> doctors = doctorRepository.findAll(sort);

		return doctors.stream().map(doctorMapper::toResponse).toList();
	}

	@Override
	public List<DoctorResponse> getAllDoctorsByName(String name) {
		List<Doctor> doctors = doctorRepository.findByName(name);
		return doctors.stream().map(doctorMapper::toResponse).toList();
	}

	@Override
	public List<DoctorResponse> getAllDoctorsBySpeciality(String speciality) {
		List<Doctor> doctors = doctorRepository.findBySpeciality(speciality);
		return doctors.stream().map(doctorMapper::toResponse).toList();
	}

	@Override
	public DoctorResponse getDoctorByPhone(String phone) {
		Doctor existingDoctor = doctorRepository.findByPhone(phone)
				.orElseThrow(() -> new ResourceNotFoundException("Doctor not found with Phone " + phone));
		return doctorMapper.toResponse(existingDoctor);
	}

	@Override
	public DoctorResponse getDoctorByEmail(String email) {
		Doctor existingDoctor = doctorRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("Doctor not found with email" + email));
		return doctorMapper.toResponse(existingDoctor);
	}

	@Override
	public List<DoctorResponse> getAllDoctorsByConsultationFee(BigDecimal consultationFee) {
		List<Doctor> doctors = doctorRepository.findByConsultationFee(consultationFee);
		return doctors.stream().map(doctorMapper::toResponse).toList();
	}

	@Override
	public List<DoctorResponse> getAllDoctorsByExperience(Integer experience) {
		List<Doctor> doctors = doctorRepository.findByExperience(experience);
		return doctors.stream().map(doctorMapper::toResponse).toList();
	}

	@Override
	public List<DoctorResponse> getAllDoctorsByAvailable(Boolean available) {
		List<Doctor> doctors = doctorRepository.findByAvailable(available);
		return doctors.stream().map(doctorMapper::toResponse).toList();
	}

}
