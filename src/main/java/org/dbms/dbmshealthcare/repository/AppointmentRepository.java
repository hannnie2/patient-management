package org.dbms.dbmshealthcare.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.dbms.dbmshealthcare.constants.AppointmentStatus;
import org.dbms.dbmshealthcare.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

  @Query("""
      SELECT a FROM Appointment a
      WHERE (:patientId IS NULL OR a.patientId = :patientId)
        AND (:providerId IS NULL OR a.providerId = :providerId)
        AND (:status IS NULL OR a.status = :status)
        AND (:from IS NULL OR a.startTime >= :from)
        AND (:to IS NULL OR a.startTime < :to)
      """)
  List<Appointment> findByFilter(
      @Param("patientId") UUID patientId,
      @Param("providerId") UUID providerId,
      @Param("status") AppointmentStatus status,
      @Param("from") LocalDateTime from,
      @Param("to") LocalDateTime to);

  @Query("""
      SELECT a.startTime FROM Appointment a
      WHERE a.providerId = :providerId
        AND a.startTime >= :dayStart
        AND a.startTime < :dayEnd
        AND a.status NOT IN ('CANCELLED', 'REJECTED', 'NO_SHOW')
      """)
  List<LocalDateTime> findBookedStartTimesByProviderIdAndDay(
      @Param("providerId") UUID providerId,
      @Param("dayStart") LocalDateTime dayStart,
      @Param("dayEnd") LocalDateTime dayEnd);

  @Modifying
  @Query("UPDATE Appointment a SET a.deletedAt = CURRENT_TIMESTAMP WHERE a.providerId = :providerId AND a.deletedAt IS NULL")
  void softDeleteByProviderId(@Param("providerId") UUID providerId);
}
