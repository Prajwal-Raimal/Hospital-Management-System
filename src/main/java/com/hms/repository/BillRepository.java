package com.hms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hms.entity.Bill;

public interface BillRepository extends JpaRepository<Bill, Long> {

	List<Bill> findByPatientId(Long patientId);

	Optional<Bill> findByAppointmentId(Long appointmentId);

	boolean existsByAppointmentId(Long appointmentId);

}
