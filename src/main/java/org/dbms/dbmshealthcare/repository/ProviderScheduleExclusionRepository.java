package org.dbms.dbmshealthcare.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.dbms.dbmshealthcare.model.ProviderScheduleExclusion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProviderScheduleExclusionRepository extends JpaRepository<ProviderScheduleExclusion, UUID> {

  List<ProviderScheduleExclusion> findByProviderId(UUID ProviderId);

  List<ProviderScheduleExclusion> findByProviderIdAndExcludedDateBetween(
      UUID providerId, LocalDate start, LocalDate end);

  boolean existsByProviderIdAndExcludedDate(UUID ProviderId, LocalDate excludedDate);

  void deleteByProviderId(UUID ProviderId);
}
