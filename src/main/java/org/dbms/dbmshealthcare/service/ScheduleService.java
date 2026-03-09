package org.dbms.dbmshealthcare.service;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.dto.ProviderScheduleCreateDto;
import org.dbms.dbmshealthcare.dto.ScheduleExclusionCreateDto;
import org.dbms.dbmshealthcare.model.ProviderSchedule;
import org.dbms.dbmshealthcare.model.ProviderScheduleExclusion;
import org.dbms.dbmshealthcare.repository.ProviderScheduleRepository;
import org.dbms.dbmshealthcare.repository.ProviderScheduleExclusionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ScheduleService {

  private final ProviderScheduleRepository scheduleRepository;
  private final ProviderScheduleExclusionRepository scheduleExclusionRepository;

  public ProviderSchedule createSchedule(UUID providerId, ProviderScheduleCreateDto dto) {
    if (dto.endTime().isBefore(dto.startTime()) || dto.endTime().equals(dto.startTime())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "end_time must be after start_time");
    }
    int duration = dto.slotDurationMinutes() > 0 ? dto.slotDurationMinutes() : 30;

    ProviderSchedule schedule = new ProviderSchedule();
    schedule.setProviderId(providerId);
    schedule.setDayOfWeek(dto.dayOfWeek());
    schedule.setStartTime(dto.startTime());
    schedule.setEndTime(dto.endTime());
    schedule.setSlotDurationMinutes(duration);
    schedule.setEffectiveFrom(dto.effectiveFrom());
    schedule.setEffectiveUntil(dto.effectiveUntil());
    return scheduleRepository.save(schedule);
  }

  public List<ProviderSchedule> getSchedules(UUID providerId) {
    return scheduleRepository.findByProviderId(providerId);
  }

  public void deleteSchedule(UUID scheduleId) {
    scheduleRepository.findById(scheduleId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Schedule not found"));
    scheduleRepository.deleteById(scheduleId);
  }

  public ProviderScheduleExclusion addExclusion(UUID providerId, ScheduleExclusionCreateDto dto) {
    ProviderScheduleExclusion exclusion = new ProviderScheduleExclusion();
    exclusion.setProviderId(providerId);
    exclusion.setExcludedDate(dto.excludedDate());
    exclusion.setReason(dto.reason());
    return scheduleExclusionRepository.save(exclusion);
  }

  public List<ProviderScheduleExclusion> getExclusions(UUID providerId) {
    return scheduleExclusionRepository.findByProviderId(providerId);
  }

  public void deleteExclusion(UUID exclusionId) {
    scheduleExclusionRepository.findById(exclusionId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Exclusion not found"));
    scheduleExclusionRepository.deleteById(exclusionId);
  }
}
