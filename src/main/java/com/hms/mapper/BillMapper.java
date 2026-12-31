package com.hms.mapper;

import org.springframework.stereotype.Component;

import com.hms.dto.request.BillRequest;
import com.hms.dto.response.BillResponse;
import com.hms.entity.Bill;

@Component
public class BillMapper {

	public Bill toEntity(BillRequest request) {

		Bill bill = new Bill();

		bill.setAmount(request.getAmount());
		bill.setPaymentMethod(request.getPaymentMethod());

		return bill;
	}

	public BillResponse toResponse(Bill bill) {

		BillResponse response = new BillResponse();

		response.setId(bill.getId());

		response.setPatientId(bill.getPatient().getId());
		response.setPatientName(bill.getPatient().getName());

		response.setAppointmentId(bill.getAppointment().getId());

		response.setAmount(bill.getAmount());
		response.setBillDate(bill.getBillDate());
		response.setStatus(bill.getStatus());
		response.setPaymentMethod(bill.getPaymentMethod());

		return response;
	}
}
