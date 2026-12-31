package com.hms.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hms.dto.request.BillRequest;
import com.hms.dto.request.BillUpdateRequest;
import com.hms.dto.request.PaymentStatusRequest;
import com.hms.dto.response.BillResponse;
import com.hms.entity.Appointment;
import com.hms.entity.Bill;
import com.hms.entity.Patient;
import com.hms.enums.PaymentStatus;
import com.hms.exception.DuplicateResourceException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.mapper.BillMapper;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.BillRepository;
import com.hms.repository.PatientRepository;
import com.hms.service.BillService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BillServiceImpl implements BillService {

	private final BillRepository billRepository;
	private final PatientRepository patientRepository;
	private final AppointmentRepository appointmentRepository;
	private final BillMapper billMapper;

	@Override
	@Transactional
	public BillResponse createBill(BillRequest billRequest) {

		Patient patient = patientRepository.findById(billRequest.getPatientId()).orElseThrow(
				() -> new ResourceNotFoundException("Patient not found with ID: " + billRequest.getPatientId()));

		Appointment appointment = appointmentRepository.findById(billRequest.getAppointmentId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Appointment not found with ID: " + billRequest.getAppointmentId()));

		if (!appointment.getPatient().getId().equals(patient.getId())) {
			throw new IllegalArgumentException("This appointment does not belong to the given patient");
		}

		if (billRepository.existsByAppointmentId(appointment.getId())) {
			throw new DuplicateResourceException("Bill already exists for appointment ID: " + appointment.getId());
		}

		Bill bill = billMapper.toEntity(billRequest);

		bill.setPatient(patient);
		bill.setAppointment(appointment);

		bill.setBillDate(LocalDate.now());
		bill.setStatus(PaymentStatus.PENDING);

		Bill savedBill = billRepository.save(bill);
		return billMapper.toResponse(savedBill);
	}

	@Override
	@Transactional(readOnly = true)
	public List<BillResponse> getAllBills() {
		List<Bill> bills = billRepository.findAll();
		return bills.stream().map(billMapper::toResponse).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public BillResponse getBillById(Long id) {
		Bill existingBill = billRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Bill not found with ID " + id));
		return billMapper.toResponse(existingBill);
	}

	@Override
	@Transactional(readOnly = true)
	public List<BillResponse> getAllBillsByPatientId(Long id) {
		patientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Patient  not found with ID " + id));

		List<Bill> bills = billRepository.findByPatientId(id);
		return bills.stream().map(billMapper::toResponse).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public BillResponse getBillByAppointmentId(Long id) {
		appointmentRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID " + id));
		Bill bills = billRepository.findByAppointmentId(id)
				.orElseThrow(() -> new ResourceNotFoundException("Patient  not found with ID " + id));

		return billMapper.toResponse(bills);
	}

	@Override
	@Transactional
	public BillResponse updateBill(Long id, BillUpdateRequest billUpdateRequest) {
		Bill bill = billRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Bill not found with ID " + id));

		if (bill.getStatus() != PaymentStatus.PENDING) {
			throw new IllegalArgumentException("Only pending bills can be updated");
		}

		bill.setAmount(billUpdateRequest.getAmount());
		bill.setPaymentMethod(billUpdateRequest.getPaymentMethod());

		Bill savedBill = billRepository.save(bill);
		return billMapper.toResponse(savedBill);
	}

	@Override
	@Transactional
	public BillResponse updateBillStatus(Long id, PaymentStatusRequest paymentStatusRequest) {

		Bill bill = billRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Bill not found with ID " + id));

		PaymentStatus currentStatus = bill.getStatus();
		PaymentStatus newStatus = paymentStatusRequest.getStatus();

		boolean validTransition = (currentStatus == PaymentStatus.PENDING
				&& (newStatus == PaymentStatus.PARTIALLY_PAID || newStatus == PaymentStatus.PAID))
				|| (currentStatus == PaymentStatus.PARTIALLY_PAID && newStatus == PaymentStatus.PAID)
				|| (currentStatus == PaymentStatus.PAID && newStatus == PaymentStatus.REFUNDED);

		if (!validTransition) {
			throw new IllegalArgumentException(
					"Invalid payment status transition from " + currentStatus + " to " + newStatus);
		}

		bill.setStatus(newStatus);

		Bill savedBill = billRepository.save(bill);

		return billMapper.toResponse(savedBill);
	}

}
