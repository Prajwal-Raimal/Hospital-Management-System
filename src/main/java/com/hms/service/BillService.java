package com.hms.service;

import java.util.List;

import com.hms.dto.request.BillRequest;
import com.hms.dto.request.BillUpdateRequest;
import com.hms.dto.request.PaymentStatusRequest;
import com.hms.dto.response.BillResponse;

import jakarta.validation.Valid;

public interface BillService {

	BillResponse createBill( BillRequest billRequest);

	List<BillResponse> getAllBills();

	BillResponse getBillById(Long id);

	List<BillResponse> getAllBillsByPatientId(Long id);

	BillResponse getBillByAppointmentId(Long id);

	BillResponse updateBill(Long id, BillUpdateRequest billUpdateRequest);

	BillResponse updateBillStatus(Long id,  PaymentStatusRequest paymentStatusRequest);

}
