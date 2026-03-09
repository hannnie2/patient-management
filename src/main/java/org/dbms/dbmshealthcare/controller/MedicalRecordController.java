package org.dbms.dbmshealthcare.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.dto.MedicalRecordCreateDto;
import org.dbms.dbmshealthcare.dto.MedicalRecordUpdateDto;
import org.dbms.dbmshealthcare.model.MedicalRecord;
import org.dbms.dbmshealthcare.service.MedicalRecordService;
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
@RequestMapping("/api/medical_records")
@RequiredArgsConstructor
@Tag(name = "Medical Record Controller", description = "API endpoints for managing medical records")
public class MedicalRecordController {

  private final MedicalRecordService medicalRecordService;

  @Operation(summary = "Create a new medical record")
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public MedicalRecord createMedicalRecord(@Valid @RequestBody MedicalRecordCreateDto dto) {
    return medicalRecordService.createMedicalRecord(dto);
  }

  @Operation(summary = "Get a medical record by ID")
  @GetMapping("/{id}")
  public MedicalRecord getMedicalRecord(@PathVariable UUID id) {
    return medicalRecordService.getMedicalRecordById(id);
  }

  @Operation(summary = "Get medical records by patient ID")
  @GetMapping("/patient/{patientId}")
  public List<MedicalRecord> getMedicalRecordsByPatientId(@PathVariable UUID patientId) {
    return medicalRecordService.getMedicalRecordsByPatientId(patientId);
  }

  @Operation(summary = "Get medical records by doctor ID")
  @GetMapping("/doctor/{providerId}")
  public List<MedicalRecord> getMedicalRecordsByProviderId(@PathVariable UUID providerId) {
    return medicalRecordService.getMedicalRecordsByProviderId(providerId);
  }

  @Operation(summary = "Update a medical record")
  @PutMapping("/{id}")
  public MedicalRecord updateMedicalRecord(@PathVariable UUID id,
      @Valid @RequestBody MedicalRecordUpdateDto dto) {
    return medicalRecordService.updateMedicalRecord(id, dto);
  }

  @Operation(summary = "Delete a medical record")
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteMedicalRecord(@PathVariable UUID id) {
    medicalRecordService.deleteMedicalRecord(id);
  }
}
