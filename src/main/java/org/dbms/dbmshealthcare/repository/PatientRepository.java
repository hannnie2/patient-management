package org.dbms.dbmshealthcare.repository;

import java.util.Optional;
import java.util.UUID;
import org.dbms.dbmshealthcare.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

  Optional<Patient> findByUserId(UUID userId);

  Optional<Patient> findByPersonalHealthNumber(String personalHealthNumber);
}
