package org.dbms.dbmshealthcare.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.dbms.dbmshealthcare.dto.PaymentCreateDto;
import org.dbms.dbmshealthcare.dto.PaymentUpdateDto;
import org.dbms.dbmshealthcare.model.Payment;
import org.dbms.dbmshealthcare.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments Controller", description = "API endpoints for managing payments")
public class PaymentController {

  private final PaymentService paymentService;

  public PaymentController(PaymentService paymentService) {
    this.paymentService = paymentService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Payment createPayment(@Valid @RequestBody PaymentCreateDto dto) {
    return paymentService.createPayment(dto);
  }

  @Operation(summary = "Get a payment by ID")
  @GetMapping("/{id}")
  public Payment getPayment(@PathVariable UUID id) {
    return paymentService.getPaymentById(id);
  }

  @Operation(summary = "Get payments by medical record ID")
  @GetMapping("/medical-records/{medicalRecordId}")
  public List<Payment> getPaymentsByMedicalRecordId(@PathVariable UUID medicalRecordId) {
    return paymentService.getPaymentsByMedicalRecordId(medicalRecordId);
  }

  @PutMapping("/{id}")
  public Payment updatePayment(@PathVariable UUID id, @Valid @RequestBody PaymentUpdateDto dto) {
    return paymentService.updatePayment(id, dto);
  }

  @Operation(summary = "Delete a payment")
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deletePayment(@PathVariable UUID id) {
    paymentService.deletePayment(id);
  }
}
