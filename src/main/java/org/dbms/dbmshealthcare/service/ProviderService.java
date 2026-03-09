package org.dbms.dbmshealthcare.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.dto.ProviderCreateDto;
import org.dbms.dbmshealthcare.dto.ProviderUpdateDto;
import org.dbms.dbmshealthcare.model.Provider;
import org.dbms.dbmshealthcare.repository.AppointmentRepository;
import org.dbms.dbmshealthcare.repository.ProviderRepository;
import org.dbms.dbmshealthcare.repository.ProviderScheduleRepository;
import org.dbms.dbmshealthcare.repository.ProviderScheduleExclusionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ProviderService {

  private final ProviderRepository providerRepository;
  private final AppointmentRepository appointmentRepository;
  private final ProviderScheduleRepository scheduleRepository;
  private final ProviderScheduleExclusionRepository scheduleExclusionRepository;

  public Provider createProvider(ProviderCreateDto dto) {
    Provider provider = new Provider();
    provider.setName(dto.name());
    provider.setLicenseNumber(dto.licenseNumber());
    provider.setSpecialization(dto.specialization());
    return providerRepository.save(provider);
  }

  public List<Provider> getAllProviders() {
    return providerRepository.findAll();
  }

  public Provider getProviderById(UUID id) {
    return providerRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider not found"));
  }

  public Provider updateProvider(UUID id, ProviderUpdateDto dto) {
    Provider Provider = providerRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider not found"));

    if (dto.name() != null) Provider.setName(dto.name());
    if (dto.specialization() != null) Provider.setSpecialization(dto.specialization());

    return providerRepository.save(Provider);
  }

  @Transactional
  public void deleteProvider(UUID ProviderId) {
    Provider Provider = providerRepository.findById(ProviderId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider not found"));

    appointmentRepository.softDeleteByProviderId(ProviderId);
    scheduleExclusionRepository.deleteByProviderId(ProviderId);
    scheduleRepository.deleteByProviderId(ProviderId);

    Provider.setDeletedAt(Instant.now());
    providerRepository.save(Provider);
  }
}
