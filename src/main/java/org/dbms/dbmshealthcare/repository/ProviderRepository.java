package org.dbms.dbmshealthcare.repository;

import java.util.Optional;
import java.util.UUID;
import org.dbms.dbmshealthcare.model.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProviderRepository extends JpaRepository<Provider, UUID> {

  Optional<Provider> findByUserId(UUID userId);

  Optional<Provider> findByLicenseNumber(String licenseNumber);
}
