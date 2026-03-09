package org.dbms.dbmshealthcare.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.dto.PatientCreateDto;
import org.dbms.dbmshealthcare.dto.PatientUpdateDto;
import org.dbms.dbmshealthcare.model.Patient;
import org.dbms.dbmshealthcare.repository.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PatientService {

  private final PatientRepository patientRepository;

  public Patient createPatient(PatientCreateDto dto) {
    if (patientRepository.findByPersonalHealthNumber(dto.personalHealthNumber()).isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Patient with this PHN already exists");
    }
    Patient patient = new Patient();
    patient.setName(dto.name());
    patient.setPersonalHealthNumber(dto.personalHealthNumber());
    patient.setAddress(dto.address());
    return patientRepository.save(patient);
  }

  public List<Patient> getAllPatients() {
    return patientRepository.findAll();
  }

  public Patient getPatientById(UUID id) {
    return patientRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
  }

  public Patient updatePatient(UUID id, PatientUpdateDto dto) {
    Patient patient = patientRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));

    if (dto.address() != null) patient.setAddress(dto.address());

    return patientRepository.save(patient);
  }

  public void deletePatient(UUID id) {
    Patient patient = patientRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
    patient.setDeletedAt(Instant.now());
    patientRepository.save(patient);
  }
}
