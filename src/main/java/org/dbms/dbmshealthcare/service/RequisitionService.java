package org.dbms.dbmshealthcare.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.constants.RequisitionStatus;
import org.dbms.dbmshealthcare.dto.RequisitionCreateDto;
import org.dbms.dbmshealthcare.dto.RequisitionUpdateDto;
import org.dbms.dbmshealthcare.model.MedicalRecord;
import org.dbms.dbmshealthcare.model.Requisition;
import org.dbms.dbmshealthcare.repository.MedicalRecordRepository;
import org.dbms.dbmshealthcare.repository.PatientRepository;
import org.dbms.dbmshealthcare.repository.RequisitionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor

public class RequisitionService {

  private final RequisitionRepository requisitionRepository;
  private final PatientRepository patientRepository;
  private final MedicalRecordRepository medicalRecordRepository;


  public Requisition createRequisition(RequisitionCreateDto dto) {
    Requisition requisition = new Requisition();
    requisition.setMedicalRecordId(dto.medicalRecordId());
    requisition.setTestName(dto.testName());
    requisition.setStatus(RequisitionStatus.PENDING);
    return requisitionRepository.save(requisition);
  }

  public List<Requisition> getAllRequisitions() {
    return requisitionRepository.findAll();
  }

  public Requisition getRequisitionById(UUID id) {
    return requisitionRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Requisition not found"));
  }

  public List<Requisition> getRequisitionsByMedicalRecordId(UUID medicalRecordId) {
    return requisitionRepository.findByMedicalRecordId(medicalRecordId);
  }

  public List<Requisition> getRequisitionsByStatus(RequisitionStatus status) {
    return requisitionRepository.findByStatus(status);
  }

  public List<Requisition> getRequisitionsByMedicalRecordIdAndStatus(UUID medicalRecordId,
      RequisitionStatus status) {
    return requisitionRepository.findByMedicalRecordIdAndStatus(medicalRecordId, status);
  }

  public List<Requisition> getRequisitionsByUserId(UUID userId) {
    List<UUID> recordIds = patientRepository.findByUserId(userId)
        .map(patient -> medicalRecordRepository.findByPatientId(patient.getId())
            .stream().map(MedicalRecord::getId).toList())
        .orElse(List.of());

    if (recordIds.isEmpty()) return List.of();

    return requisitionRepository.findByMedicalRecordIdIn(recordIds);
  }

  public Requisition updateRequisition(UUID id, RequisitionUpdateDto dto) {
    Requisition requisition = requisitionRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Requisition not found"));

    if (dto.status() != null) {
      requisition.setStatus(dto.status());
      if (dto.status() == RequisitionStatus.COMPLETED) {
        requisition.setResultReportedAt(Instant.now());
      }
    }
    if (dto.resultDescription() != null) requisition.setResultDescription(dto.resultDescription());
    if (dto.resultConclusion() != null) requisition.setResultConclusion(dto.resultConclusion());

    return requisitionRepository.save(requisition);
  }

  public void deleteRequisition(UUID id) {
    Requisition requisition = requisitionRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Requisition not found"));
    requisition.setDeletedAt(Instant.now());
    requisitionRepository.save(requisition);
  }
}
