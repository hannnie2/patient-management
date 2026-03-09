package org.dbms.dbmshealthcare.repository;

import java.util.List;
import java.util.UUID;
import org.dbms.dbmshealthcare.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

  List<Payment> findByMedicalRecordId(UUID medicalRecordId);
}
