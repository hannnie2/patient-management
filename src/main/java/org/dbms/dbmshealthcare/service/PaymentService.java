package org.dbms.dbmshealthcare.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.dto.PaymentCreateDto;
import org.dbms.dbmshealthcare.dto.PaymentUpdateDto;
import org.dbms.dbmshealthcare.model.Payment;
import org.dbms.dbmshealthcare.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PaymentService {

  private final PaymentRepository paymentRepository;

  public Payment createPayment(PaymentCreateDto dto) {
    Payment payment = new Payment();
    payment.setMedicalRecordId(dto.medicalRecordId());
    payment.setAmount(dto.amount());
    payment.setStatus(dto.status());
    return paymentRepository.save(payment);
  }

  public Payment getPaymentById(UUID id) {
    return paymentRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
            "Payment not found with id: " + id));
  }

  public List<Payment> getPaymentsByMedicalRecordId(UUID medicalRecordId) {
    return paymentRepository.findByMedicalRecordId(medicalRecordId);
  }

  public Payment updatePayment(UUID id, PaymentUpdateDto dto) {
    Payment payment = paymentRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));

    if (dto.status() != null) payment.setStatus(dto.status());
    if (dto.amount() != null) payment.setAmount(dto.amount());

    return paymentRepository.save(payment);
  }

  public void deletePayment(UUID id) {
    Payment payment = paymentRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
    payment.setDeletedAt(Instant.now());
    paymentRepository.save(payment);
  }
}
