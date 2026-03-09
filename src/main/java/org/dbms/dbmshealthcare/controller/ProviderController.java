package org.dbms.dbmshealthcare.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.dto.ProviderCreateDto;
import org.dbms.dbmshealthcare.dto.ProviderScheduleCreateDto;
import org.dbms.dbmshealthcare.dto.ProviderUpdateDto;
import org.dbms.dbmshealthcare.dto.ScheduleExclusionCreateDto;
import org.dbms.dbmshealthcare.model.Provider;
import org.dbms.dbmshealthcare.model.ProviderSchedule;
import org.dbms.dbmshealthcare.model.ProviderScheduleExclusion;
import org.dbms.dbmshealthcare.service.ProviderService;
import org.dbms.dbmshealthcare.service.ScheduleService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/providers")
@RequiredArgsConstructor
public class ProviderController {

  private final ProviderService providerService;
  private final ScheduleService scheduleService;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Provider createProvider(@RequestBody ProviderCreateDto ProviderCreateDto) {
    return providerService.createProvider(ProviderCreateDto);
  }

  @GetMapping
  public List<Provider> getAllProviders() {
    return providerService.getAllProviders();
  }

  @GetMapping("/{id}")
  public Provider getProviderById(@PathVariable UUID id) {
    return providerService.getProviderById(id);
  }

  @PutMapping("/{id}")
  public Provider updateProvider(@PathVariable UUID id, @RequestBody ProviderUpdateDto ProviderUpdateDto) {
    return providerService.updateProvider(id, ProviderUpdateDto);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteProvider(@PathVariable UUID id) {
    providerService.deleteProvider(id);
  }

  // --- Schedule management ---

  @Operation(summary = "Add a recurring weekly availability schedule")
  @PostMapping("/{id}/schedules")
  @ResponseStatus(HttpStatus.CREATED)
  public ProviderSchedule createSchedule(@PathVariable UUID id,
      @Valid @RequestBody ProviderScheduleCreateDto dto) {
    return scheduleService.createSchedule(id, dto);
  }

  @Operation(summary = "Get all schedules for a provider")
  @GetMapping("/{id}/schedules")
  public List<ProviderSchedule> getSchedules(@PathVariable UUID id) {
    return scheduleService.getSchedules(id);
  }

  @Operation(summary = "Delete a schedule")
  @DeleteMapping("/schedules/{scheduleId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteSchedule(@PathVariable UUID scheduleId) {
    scheduleService.deleteSchedule(scheduleId);
  }

  // --- Exclusion management ---

  @Operation(summary = "Block a specific date (vacation, conference, etc.)")
  @PostMapping("/{id}/exclusions")
  @ResponseStatus(HttpStatus.CREATED)
  public ProviderScheduleExclusion addExclusion(@PathVariable UUID id,
                                                @Valid @RequestBody ScheduleExclusionCreateDto dto) {
    return scheduleService.addExclusion(id, dto);
  }

  @Operation(summary = "Get all exclusion dates for a provider")
  @GetMapping("/{id}/exclusions")
  public List<ProviderScheduleExclusion> getExclusions(@PathVariable UUID id) {
    return scheduleService.getExclusions(id);
  }

  @Operation(summary = "Remove an exclusion date")
  @DeleteMapping("/exclusions/{exclusionId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteExclusion(@PathVariable UUID exclusionId) {
    scheduleService.deleteExclusion(exclusionId);
  }
}
