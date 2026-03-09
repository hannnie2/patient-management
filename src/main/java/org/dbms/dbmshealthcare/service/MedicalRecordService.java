package org.dbms.dbmshealthcare.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.dto.MedicalRecordCreateDto;
import org.dbms.dbmshealthcare.dto.MedicalRecordUpdateDto;
import org.dbms.dbmshealthcare.model.MedicalRecord;
import org.dbms.dbmshealthcare.repository.MedicalRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class MedicalRecordService {

  private final MedicalRecordRepository medicalRecordRepository;

  public MedicalRecord createMedicalRecord(MedicalRecordCreateDto dto) {
    MedicalRecord record = new MedicalRecord();
    record.setPatientId(dto.patientId());
    record.setProviderId(dto.providerId());
    record.setVisitReason(dto.visitReason());
    record.setPatientDescription(dto.patientDescription());
    record.setNotes(dto.doctorNotes());
    record.setFinalDiagnosis(dto.finalDiagnosis());
    record.setPrescriptions(dto.prescriptions());
    record.setBillingAmount(dto.billingAmount());
    return medicalRecordRepository.save(record);
  }

  public MedicalRecord getMedicalRecordById(UUID id) {
    return medicalRecordRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
            "Medical record not found with id: " + id));
  }

  public List<MedicalRecord> getMedicalRecordsByPatientId(UUID patientId) {
    return medicalRecordRepository.findByPatientId(patientId);
  }

  public List<MedicalRecord> getMedicalRecordsByProviderId(UUID providerId) {
    return medicalRecordRepository.findByProviderId(providerId);
  }

  public MedicalRecord updateMedicalRecord(UUID id, MedicalRecordUpdateDto dto) {
    MedicalRecord record = medicalRecordRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medical record not found"));

    if (dto.doctorNotes() != null) record.setNotes(dto.doctorNotes());
    if (dto.finalDiagnosis() != null) record.setFinalDiagnosis(dto.finalDiagnosis());
    if (dto.prescriptions() != null) record.setPrescriptions(dto.prescriptions());
    if (dto.billingAmount() != null) record.setBillingAmount(dto.billingAmount());

    return medicalRecordRepository.save(record);
  }

  public void deleteMedicalRecord(UUID id) {
    MedicalRecord record = medicalRecordRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medical record not found"));
    record.setDeletedAt(Instant.now());
    medicalRecordRepository.save(record);
  }
}
