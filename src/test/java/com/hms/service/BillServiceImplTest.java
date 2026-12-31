package com.hms.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hms.dto.request.BillRequest;
import com.hms.dto.request.BillUpdateRequest;
import com.hms.dto.request.PaymentStatusRequest;
import com.hms.dto.response.BillResponse;
import com.hms.entity.Appointment;
import com.hms.entity.Bill;
import com.hms.entity.Patient;
import com.hms.enums.PaymentMethod;
import com.hms.enums.PaymentStatus;
import com.hms.exception.DuplicateResourceException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.mapper.BillMapper;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.BillRepository;
import com.hms.repository.PatientRepository;
import com.hms.service.impl.BillServiceImpl;

@ExtendWith(MockitoExtension.class)
class BillServiceImplTest {

	@Mock
	private BillRepository billRepository;

	@Mock
	private PatientRepository patientRepository;

	@Mock
	private AppointmentRepository appointmentRepository;

	@Spy
	private BillMapper billMapper = new BillMapper();

	@InjectMocks
	private BillServiceImpl billService;

	private Patient patient;
	private Appointment appointment;
	private Bill bill;
	private BillRequest billRequest;
	private BillUpdateRequest billUpdateRequest;

	@BeforeEach
	void setUp() {

		patient = new Patient();
		patient.setId(1L);
		patient.setName("Rahul Sharma");

		appointment = new Appointment();
		appointment.setId(10L);
		appointment.setPatient(patient);

		bill = new Bill();
		bill.setId(100L);
		bill.setPatient(patient);
		bill.setAppointment(appointment);
		bill.setAmount(new BigDecimal("1500.00"));
		bill.setBillDate(LocalDate.now());
		bill.setStatus(PaymentStatus.PENDING);
		bill.setPaymentMethod(PaymentMethod.UPI);

		billRequest = new BillRequest();
		billRequest.setPatientId(1L);
		billRequest.setAppointmentId(10L);
		billRequest.setAmount(new BigDecimal("1500.00"));
		billRequest.setPaymentMethod(PaymentMethod.UPI);

		billUpdateRequest = new BillUpdateRequest();
		billUpdateRequest.setAmount(new BigDecimal("2000.00"));
		billUpdateRequest.setPaymentMethod(PaymentMethod.CARD);
	}

	// CREATE BILL TESTS

	@Test
	void createBill_ShouldReturnBillResponse() {

		when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

		when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));

		when(billRepository.existsByAppointmentId(10L)).thenReturn(false);

		when(billRepository.save(any(Bill.class))).thenAnswer(invocation -> invocation.getArgument(0));

		BillResponse response = billService.createBill(billRequest);

		assertNotNull(response);
		assertEquals(1L, response.getPatientId());
		assertEquals("Rahul Sharma", response.getPatientName());
		assertEquals(10L, response.getAppointmentId());
		assertEquals(new BigDecimal("1500.00"), response.getAmount());
		assertEquals(PaymentStatus.PENDING, response.getStatus());
		assertEquals(PaymentMethod.UPI, response.getPaymentMethod());

		verify(billRepository).save(any(Bill.class));
	}

	@Test
	void createBill_ShouldThrowException_WhenPatientNotFound() {

		when(patientRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> billService.createBill(billRequest));

		verify(billRepository, never()).save(any(Bill.class));
	}

	@Test
	void createBill_ShouldThrowException_WhenAppointmentNotFound() {

		when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

		when(appointmentRepository.findById(10L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> billService.createBill(billRequest));

		verify(billRepository, never()).save(any(Bill.class));
	}

	@Test
	void createBill_ShouldThrowException_WhenAppointmentBelongsToAnotherPatient() {

		Patient anotherPatient = new Patient();
		anotherPatient.setId(2L);
		anotherPatient.setName("Amit");

		appointment.setPatient(anotherPatient);

		when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

		when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));

		assertThrows(IllegalArgumentException.class, () -> billService.createBill(billRequest));

		verify(billRepository, never()).save(any(Bill.class));
	}

	@Test
	void createBill_ShouldThrowException_WhenBillAlreadyExists() {

		when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

		when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));

		when(billRepository.existsByAppointmentId(10L)).thenReturn(true);

		assertThrows(DuplicateResourceException.class, () -> billService.createBill(billRequest));

		verify(billRepository, never()).save(any(Bill.class));
	}

	// GET ALL BILLS TESTS

	@Test
	void getAllBills_ShouldReturnBillList() {

		when(billRepository.findAll()).thenReturn(List.of(bill));

		List<BillResponse> responses = billService.getAllBills();

		assertNotNull(responses);
		assertEquals(1, responses.size());
		assertEquals(100L, responses.get(0).getId());
		assertEquals(new BigDecimal("1500.00"), responses.get(0).getAmount());
	}

	@Test
	void getAllBills_ShouldReturnEmptyList() {

		when(billRepository.findAll()).thenReturn(List.of());

		List<BillResponse> responses = billService.getAllBills();

		assertNotNull(responses);
		assertTrue(responses.isEmpty());
	}

	// GET BILL BY ID TESTS

	@Test
	void getBillById_ShouldReturnBillResponse() {

		when(billRepository.findById(100L)).thenReturn(Optional.of(bill));

		BillResponse response = billService.getBillById(100L);

		assertNotNull(response);
		assertEquals(100L, response.getId());
		assertEquals(1L, response.getPatientId());
	}

	@Test
	void getBillById_ShouldThrowException_WhenBillNotFound() {

		when(billRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> billService.getBillById(100L));
	}

	// GET BILLS BY PATIENT ID TESTS

	@Test
	void getAllBillsByPatientId_ShouldReturnBillList() {

		when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

		when(billRepository.findByPatientId(1L)).thenReturn(List.of(bill));

		List<BillResponse> responses = billService.getAllBillsByPatientId(1L);

		assertNotNull(responses);
		assertEquals(1, responses.size());
		assertEquals(1L, responses.get(0).getPatientId());
	}

	@Test
	void getAllBillsByPatientId_ShouldReturnEmptyList() {

		when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

		when(billRepository.findByPatientId(1L)).thenReturn(List.of());

		List<BillResponse> responses = billService.getAllBillsByPatientId(1L);

		assertNotNull(responses);
		assertTrue(responses.isEmpty());
	}

	@Test
	void getAllBillsByPatientId_ShouldThrowException_WhenPatientNotFound() {

		when(patientRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> billService.getAllBillsByPatientId(1L));

		verify(billRepository, never()).findByPatientId(1L);
	}

	// GET BILL BY APPOINTMENT ID TESTS

	@Test
	void getBillByAppointmentId_ShouldReturnBillResponse() {

		when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));

		when(billRepository.findByAppointmentId(10L)).thenReturn(Optional.of(bill));

		BillResponse response = billService.getBillByAppointmentId(10L);

		assertNotNull(response);
		assertEquals(100L, response.getId());
		assertEquals(10L, response.getAppointmentId());
	}

	@Test
	void getBillByAppointmentId_ShouldThrowException_WhenAppointmentNotFound() {

		when(appointmentRepository.findById(10L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> billService.getBillByAppointmentId(10L));

		verify(billRepository, never()).findByAppointmentId(10L);
	}

	@Test
	void getBillByAppointmentId_ShouldThrowException_WhenBillNotFound() {

		when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));

		when(billRepository.findByAppointmentId(10L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> billService.getBillByAppointmentId(10L));
	}

	// UPDATE BILL TESTS

	@Test
	void updateBill_ShouldReturnUpdatedBillResponse() {

		when(billRepository.findById(100L)).thenReturn(Optional.of(bill));

		when(billRepository.save(any(Bill.class))).thenAnswer(invocation -> invocation.getArgument(0));

		BillResponse response = billService.updateBill(100L, billUpdateRequest);

		assertNotNull(response);
		assertEquals(new BigDecimal("2000.00"), response.getAmount());
		assertEquals(PaymentMethod.CARD, response.getPaymentMethod());
		assertEquals(PaymentStatus.PENDING, response.getStatus());

		verify(billRepository).save(bill);
	}

	@Test
	void updateBill_ShouldThrowException_WhenBillNotFound() {

		when(billRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> billService.updateBill(100L, billUpdateRequest));

		verify(billRepository, never()).save(any(Bill.class));
	}

	@Test
	void updateBill_ShouldThrowException_WhenBillIsPartiallyPaid() {

		bill.setStatus(PaymentStatus.PARTIALLY_PAID);

		when(billRepository.findById(100L)).thenReturn(Optional.of(bill));

		assertThrows(IllegalArgumentException.class, () -> billService.updateBill(100L, billUpdateRequest));

		verify(billRepository, never()).save(any(Bill.class));
	}

	@Test
	void updateBill_ShouldThrowException_WhenBillIsPaid() {

		bill.setStatus(PaymentStatus.PAID);

		when(billRepository.findById(100L)).thenReturn(Optional.of(bill));

		assertThrows(IllegalArgumentException.class, () -> billService.updateBill(100L, billUpdateRequest));

		verify(billRepository, never()).save(any(Bill.class));
	}

	@Test
	void updateBill_ShouldThrowException_WhenBillIsRefunded() {

		bill.setStatus(PaymentStatus.REFUNDED);

		when(billRepository.findById(100L)).thenReturn(Optional.of(bill));

		assertThrows(IllegalArgumentException.class, () -> billService.updateBill(100L, billUpdateRequest));

		verify(billRepository, never()).save(any(Bill.class));
	}

	// PAYMENT STATUS UPDATE TESTS

	@Test
	void updateBillStatus_ShouldUpdatePendingToPartiallyPaid() {

		PaymentStatusRequest request = new PaymentStatusRequest();
		request.setStatus(PaymentStatus.PARTIALLY_PAID);

		when(billRepository.findById(100L)).thenReturn(Optional.of(bill));

		when(billRepository.save(any(Bill.class))).thenAnswer(invocation -> invocation.getArgument(0));

		BillResponse response = billService.updateBillStatus(100L, request);

		assertEquals(PaymentStatus.PARTIALLY_PAID, response.getStatus());
	}

	@Test
	void updateBillStatus_ShouldUpdatePendingToPaid() {

		PaymentStatusRequest request = new PaymentStatusRequest();
		request.setStatus(PaymentStatus.PAID);

		when(billRepository.findById(100L)).thenReturn(Optional.of(bill));

		when(billRepository.save(any(Bill.class))).thenAnswer(invocation -> invocation.getArgument(0));

		BillResponse response = billService.updateBillStatus(100L, request);

		assertEquals(PaymentStatus.PAID, response.getStatus());
	}

	@Test
	void updateBillStatus_ShouldUpdatePartiallyPaidToPaid() {

		bill.setStatus(PaymentStatus.PARTIALLY_PAID);

		PaymentStatusRequest request = new PaymentStatusRequest();
		request.setStatus(PaymentStatus.PAID);

		when(billRepository.findById(100L)).thenReturn(Optional.of(bill));

		when(billRepository.save(any(Bill.class))).thenAnswer(invocation -> invocation.getArgument(0));

		BillResponse response = billService.updateBillStatus(100L, request);

		assertEquals(PaymentStatus.PAID, response.getStatus());
	}

	@Test
	void updateBillStatus_ShouldUpdatePaidToRefunded() {

		bill.setStatus(PaymentStatus.PAID);

		PaymentStatusRequest request = new PaymentStatusRequest();
		request.setStatus(PaymentStatus.REFUNDED);

		when(billRepository.findById(100L)).thenReturn(Optional.of(bill));

		when(billRepository.save(any(Bill.class))).thenAnswer(invocation -> invocation.getArgument(0));

		BillResponse response = billService.updateBillStatus(100L, request);

		assertEquals(PaymentStatus.REFUNDED, response.getStatus());
	}

	@Test
	void updateBillStatus_ShouldThrowException_WhenBillNotFound() {

		PaymentStatusRequest request = new PaymentStatusRequest();
		request.setStatus(PaymentStatus.PAID);

		when(billRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> billService.updateBillStatus(100L, request));

		verify(billRepository, never()).save(any(Bill.class));
	}

	@Test
	void updateBillStatus_ShouldThrowException_WhenPendingToRefunded() {

		PaymentStatusRequest request = new PaymentStatusRequest();
		request.setStatus(PaymentStatus.REFUNDED);

		when(billRepository.findById(100L)).thenReturn(Optional.of(bill));

		assertThrows(IllegalArgumentException.class, () -> billService.updateBillStatus(100L, request));

		verify(billRepository, never()).save(any(Bill.class));
	}

	@Test
	void updateBillStatus_ShouldThrowException_WhenPartiallyPaidToRefunded() {

		bill.setStatus(PaymentStatus.PARTIALLY_PAID);

		PaymentStatusRequest request = new PaymentStatusRequest();
		request.setStatus(PaymentStatus.REFUNDED);

		when(billRepository.findById(100L)).thenReturn(Optional.of(bill));

		assertThrows(IllegalArgumentException.class, () -> billService.updateBillStatus(100L, request));

		verify(billRepository, never()).save(any(Bill.class));
	}

	@Test
	void updateBillStatus_ShouldThrowException_WhenPaidToPartiallyPaid() {

		bill.setStatus(PaymentStatus.PAID);

		PaymentStatusRequest request = new PaymentStatusRequest();
		request.setStatus(PaymentStatus.PARTIALLY_PAID);

		when(billRepository.findById(100L)).thenReturn(Optional.of(bill));

		assertThrows(IllegalArgumentException.class, () -> billService.updateBillStatus(100L, request));

		verify(billRepository, never()).save(any(Bill.class));
	}

	@Test
	void updateBillStatus_ShouldThrowException_WhenRefundedToPaid() {

		bill.setStatus(PaymentStatus.REFUNDED);

		PaymentStatusRequest request = new PaymentStatusRequest();
		request.setStatus(PaymentStatus.PAID);

		when(billRepository.findById(100L)).thenReturn(Optional.of(bill));

		assertThrows(IllegalArgumentException.class, () -> billService.updateBillStatus(100L, request));

		verify(billRepository, never()).save(any(Bill.class));
	}

}
