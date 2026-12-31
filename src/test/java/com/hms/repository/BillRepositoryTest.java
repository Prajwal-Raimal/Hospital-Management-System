package com.hms.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.hms.entity.Appointment;
import com.hms.entity.Bill;
import com.hms.entity.Doctor;
import com.hms.entity.Patient;
import com.hms.enums.AppointmentStatus;
import com.hms.enums.PaymentMethod;
import com.hms.enums.PaymentStatus;

@DataJpaTest
@ActiveProfiles("test")
class BillRepositoryTest {

	@Autowired
	private BillRepository billRepository;

	@Autowired
	private PatientRepository patientRepository;

	@Autowired
	private DoctorRepository doctorRepository;

	@Autowired
	private AppointmentRepository appointmentRepository;

	private Patient createPatient() {
		return patientRepository
				.save(Patient.builder().name("Rahul Sharma").gender("Male").dateOfBirth(LocalDate.of(2000, 5, 15))
						.phone("9876543210").email("rahul@gmail.com").address("Nagpur").build());
	}

	private Doctor createDoctor() {
		return doctorRepository.save(Doctor.builder().name("Dr. Amit Patil").speciality("Cardiologist")
				.phone("9876543211").email("amit@gmail.com").consultationFee(new BigDecimal("500.00")).experience(10)
				.available(true).build());
	}

	private Appointment createAppointment(Patient patient, Doctor doctor, LocalTime appointmentTime) {

		return appointmentRepository.save(Appointment.builder().patient(patient).doctor(doctor)
				.appointmentDate(LocalDate.of(2026, 12, 30)).appointmentTime(appointmentTime)
				.status(AppointmentStatus.COMPLETED).reason("Regular checkup").build());
	}

	private Bill createBill() {
		Patient patient = createPatient();
		Doctor doctor = createDoctor();

		Appointment appointment = createAppointment(patient, doctor, LocalTime.of(10, 30));

		return Bill.builder().patient(patient).appointment(appointment).amount(new BigDecimal("500.00"))
				.billDate(LocalDate.of(2026, 12, 30)).status(PaymentStatus.PENDING).paymentMethod(PaymentMethod.UPI)
				.build();
	}

	@Test
	void shouldSaveBill() {
		Bill bill = billRepository.save(createBill());

		assertNotNull(bill.getId());
		assertEquals("500.00", bill.getAmount().toPlainString());
		assertEquals(PaymentStatus.PENDING, bill.getStatus());
		assertEquals(PaymentMethod.UPI, bill.getPaymentMethod());
	}

	@Test
	void shouldFindBillById() {
		Bill bill = billRepository.save(createBill());

		Optional<Bill> result = billRepository.findById(bill.getId());

		assertTrue(result.isPresent());
		assertEquals(bill.getId(), result.get().getId());
	}

	@Test
	void shouldReturnEmptyWhenBillIdDoesNotExist() {
		Optional<Bill> result = billRepository.findById(999L);

		assertTrue(result.isEmpty());
	}

	@Test
	void shouldFindAllBills() {
		Patient patient = createPatient();
		Doctor doctor = createDoctor();

		Appointment appointment1 = createAppointment(patient, doctor, LocalTime.of(10, 30));

		Appointment appointment2 = createAppointment(patient, doctor, LocalTime.of(11, 30));

		Bill bill1 = Bill.builder().patient(patient).appointment(appointment1).amount(new BigDecimal("500.00"))
				.billDate(LocalDate.of(2026, 12, 30)).status(PaymentStatus.PENDING).paymentMethod(PaymentMethod.UPI)
				.build();

		Bill bill2 = Bill.builder().patient(patient).appointment(appointment2).amount(new BigDecimal("700.00"))
				.billDate(LocalDate.of(2026, 12, 30)).status(PaymentStatus.PAID).paymentMethod(PaymentMethod.CASH)
				.build();

		billRepository.save(bill1);
		billRepository.save(bill2);

		List<Bill> bills = billRepository.findAll();

		assertEquals(2, bills.size());
	}

	@Test
	void shouldDeleteBill() {
		Bill bill = billRepository.save(createBill());
		Long billId = bill.getId();

		billRepository.deleteById(billId);

		Optional<Bill> result = billRepository.findById(billId);

		assertTrue(result.isEmpty());
	}

	@Test
	void shouldFindBillsByPatientId() {
		Bill bill = billRepository.save(createBill());

		List<Bill> bills = billRepository.findByPatientId(bill.getPatient().getId());

		assertEquals(1, bills.size());
		assertEquals(bill.getPatient().getId(), bills.get(0).getPatient().getId());
	}

	@Test
	void shouldFindBillByAppointmentId() {
		Bill bill = billRepository.save(createBill());

		Optional<Bill> result = billRepository.findByAppointmentId(bill.getAppointment().getId());

		assertTrue(result.isPresent());
		assertEquals(bill.getId(), result.get().getId());
	}

	@Test
	void shouldReturnEmptyWhenBillDoesNotExistForAppointment() {
		Optional<Bill> result = billRepository.findByAppointmentId(999L);

		assertTrue(result.isEmpty());
	}

	@Test
	void shouldReturnTrueWhenBillExistsForAppointment() {
		Bill bill = billRepository.save(createBill());

		boolean result = billRepository.existsByAppointmentId(bill.getAppointment().getId());

		assertTrue(result);
	}

	@Test
	void shouldReturnFalseWhenBillDoesNotExistForAppointment() {
		boolean result = billRepository.existsByAppointmentId(999L);

		assertFalse(result);
	}
}
