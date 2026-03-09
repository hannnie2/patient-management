package org.dbms.dbmshealthcare.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.dbms.dbmshealthcare.model.ProviderSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProviderScheduleRepository extends JpaRepository<ProviderSchedule, UUID> {

  List<ProviderSchedule> findByProviderId(UUID providerId);

  void deleteByProviderId(@Param("providerId") UUID providerId);

  @Query("""
      SELECT s FROM ProviderSchedule s
      WHERE s.providerId = :providerId
        AND s.dayOfWeek = :dayOfWeek
        AND s.effectiveFrom <= :date
        AND (s.effectiveUntil IS NULL OR s.effectiveUntil >= :date)
      """)
  Optional<ProviderSchedule> findActiveByProviderIdAndDayOfWeek(
      @Param("providerId") UUID providerId,
      @Param("dayOfWeek") int dayOfWeek,
      @Param("date") LocalDate date);

  @Query("""
      SELECT s FROM ProviderSchedule s
      WHERE s.providerId = :providerId
        AND s.effectiveFrom <= :weekEnd
        AND (s.effectiveUntil IS NULL OR s.effectiveUntil >= :weekStart)
      """)
  List<ProviderSchedule> findActiveByProviderIdForWeek(
      @Param("providerId") UUID providerId,
      @Param("weekStart") LocalDate weekStart,
      @Param("weekEnd") LocalDate weekEnd);
}
