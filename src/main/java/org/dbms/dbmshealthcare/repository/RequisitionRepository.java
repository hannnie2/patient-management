package org.dbms.dbmshealthcare.repository;

import java.util.List;
import java.util.UUID;
import org.dbms.dbmshealthcare.constants.RequisitionStatus;
import org.dbms.dbmshealthcare.model.Requisition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RequisitionRepository extends JpaRepository<Requisition, UUID> {

  List<Requisition> findByMedicalRecordId(UUID medicalRecordId);

  List<Requisition> findByStatus(RequisitionStatus status);

  List<Requisition> findByMedicalRecordIdAndStatus(UUID medicalRecordId, RequisitionStatus status);

  List<Requisition> findByMedicalRecordIdIn(List<UUID> medicalRecordIds);
}
