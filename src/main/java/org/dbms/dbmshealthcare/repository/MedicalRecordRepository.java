package org.dbms.dbmshealthcare.repository;

import java.util.List;
import java.util.UUID;
import org.dbms.dbmshealthcare.model.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, UUID> {

  List<MedicalRecord> findByPatientId(UUID patientId);

  List<MedicalRecord> findByProviderId(UUID providerId);
}
