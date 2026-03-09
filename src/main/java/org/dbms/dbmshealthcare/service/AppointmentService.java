package org.dbms.dbmshealthcare.service;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.constants.AppointmentStatus;
import org.dbms.dbmshealthcare.constants.Role;
import org.dbms.dbmshealthcare.dto.AppointmentCreateDto;
import org.dbms.dbmshealthcare.dto.AppointmentFilter;
import org.dbms.dbmshealthcare.dto.AppointmentUpdateDto;
import org.dbms.dbmshealthcare.exception.UnauthorizedOperationException;
import org.dbms.dbmshealthcare.model.Appointment;
import org.dbms.dbmshealthcare.model.ProviderSchedule;
import org.dbms.dbmshealthcare.model.pojo.AuthenticatedUserInfo;
import org.dbms.dbmshealthcare.repository.AppointmentRepository;
import org.dbms.dbmshealthcare.repository.ProviderScheduleRepository;
import org.dbms.dbmshealthcare.repository.ProviderScheduleExclusionRepository;
import org.dbms.dbmshealthcare.utils.AuthUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AppointmentService {

  private final AppointmentRepository appointmentRepository;
  private final ProviderScheduleRepository scheduleRepository;
  private final ProviderScheduleExclusionRepository scheduleExclusionRepository;

  public List<LocalDateTime> getAvailableSlots(UUID providerId, LocalDate date) {
    LocalDate weekStart = date.with(DayOfWeek.MONDAY);
    LocalDate weekEnd = date.with(DayOfWeek.SUNDAY);

    List<ProviderSchedule> schedules = scheduleRepository
        .findActiveByProviderIdForWeek(providerId, weekStart, weekEnd);
    if (schedules.isEmpty()) return List.of();

    Set<LocalDate> excludedDates = scheduleExclusionRepository
        .findByProviderIdAndExcludedDateBetween(providerId, weekStart, weekEnd)
        .stream()
        .map(e -> e.getExcludedDate())
        .collect(Collectors.toSet());

    Set<LocalDateTime> booked = new HashSet<>(appointmentRepository
        .findBookedStartTimesByProviderIdAndDay(
            providerId,
            weekStart.atStartOfDay(),
            weekEnd.plusDays(1).atStartOfDay()));

    Map<Integer, ProviderSchedule> scheduleByDay = schedules.stream()
        .collect(Collectors.toMap(ProviderSchedule::getDayOfWeek, s -> s));

    List<LocalDateTime> available = new ArrayList<>();
    for (LocalDate d = weekStart; !d.isAfter(weekEnd); d = d.plusDays(1)) {
      if (excludedDates.contains(d)) continue;

      ProviderSchedule schedule = scheduleByDay.get(d.getDayOfWeek().getValue());
      if (schedule == null) continue;

      LocalTime cursor = schedule.getStartTime();
      while (!cursor.plusMinutes(schedule.getSlotDurationMinutes()).isAfter(schedule.getEndTime())) {
        LocalDateTime slot = d.atTime(cursor);
        if (!booked.contains(slot)) available.add(slot);
        cursor = cursor.plusMinutes(schedule.getSlotDurationMinutes());
      }
    }
    return available;
  }

  public List<Appointment> getAppointments(AppointmentFilter filter) {
    AuthenticatedUserInfo auth = AuthUtils.getAuthenticatedUserInfo();
    Role role = auth.role();
    UUID roleId = auth.roleId();

    if (role.equals(Role.DOCTOR)) {
      if (filter.getDoctorId() != null && !roleId.equals(filter.getDoctorId())) {
        throw new UnauthorizedOperationException("doctor ID mismatch");
      }
      filter.setDoctorId(roleId);
    }
    if (role.equals(Role.PATIENT)) {
      if (filter.getPatientId() != null && !roleId.equals(filter.getPatientId())) {
        throw new UnauthorizedOperationException("patient ID mismatch");
      }
      filter.setPatientId(roleId);
    }

    LocalDateTime from = filter.getFrom() != null ? filter.getFrom().atStartOfDay() : null;
    LocalDateTime to = filter.getTo() != null ? filter.getTo().plusDays(1).atStartOfDay() : null;

    return appointmentRepository.findByFilter(
        filter.getPatientId(), filter.getDoctorId(), filter.getStatus(), from, to);
  }

  public Appointment getAppointmentById(UUID id) {
    AuthenticatedUserInfo auth = AuthUtils.getAuthenticatedUserInfo();
    Appointment appointment = appointmentRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));

    checkOwnership(auth, appointment);
    return appointment;
  }

  public Appointment updateAppointment(UUID id, AppointmentUpdateDto dto) {
    AuthenticatedUserInfo auth = AuthUtils.getAuthenticatedUserInfo();
    Appointment appointment = appointmentRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));

    checkOwnership(auth, appointment);

    if (dto.status() != null) appointment.setStatus(dto.status());
    if (dto.visitReason() != null) appointment.setVisitReason(dto.visitReason());

    return appointmentRepository.save(appointment);
  }

  public void deleteAppointment(UUID id) {
    Appointment appointment = appointmentRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
    appointment.setDeletedAt(Instant.now());
    appointmentRepository.save(appointment);
  }

  @Transactional
  public Appointment createAppointment(AppointmentCreateDto dto) {
    AuthenticatedUserInfo auth = AuthUtils.getAuthenticatedUserInfo();
    UUID patientId = auth.roleId();
    LocalDate date = dto.startTime().toLocalDate();
    int dow = date.getDayOfWeek().getValue();

    if (scheduleExclusionRepository.existsByProviderIdAndExcludedDate(dto.providerId(), date)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Doctor not available on this date");
    }

    ProviderSchedule schedule = scheduleRepository
        .findActiveByProviderIdAndDayOfWeek(dto.providerId(), dow, date)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
            "No schedule found for this doctor on this day"));

    validateSlotTime(dto.startTime().toLocalTime(), schedule);

    Appointment appointment = new Appointment();
    appointment.setPatientId(patientId);
    appointment.setProviderId(dto.providerId());
    appointment.setStartTime(dto.startTime());
    appointment.setEndTime(dto.startTime().plusMinutes(schedule.getSlotDurationMinutes()));
    appointment.setVisitReason(dto.visitReason());
    appointment.setStatus(AppointmentStatus.PENDING_APPROVAL);

    return appointmentRepository.save(appointment);
  }

  private void validateSlotTime(LocalTime startTime, ProviderSchedule schedule) {
    LocalTime cursor = schedule.getStartTime();
    while (!cursor.plusMinutes(schedule.getSlotDurationMinutes()).isAfter(schedule.getEndTime())) {
      if (cursor.equals(startTime)) return;
      cursor = cursor.plusMinutes(schedule.getSlotDurationMinutes());
    }
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid slot time");
  }

  private void checkOwnership(AuthenticatedUserInfo auth, Appointment appointment) {
    if (auth.role().equals(Role.DOCTOR) && !appointment.getProviderId().equals(auth.roleId())) {
      throw new UnauthorizedOperationException("doctor ID mismatch");
    }
    if (auth.role().equals(Role.PATIENT) && !appointment.getPatientId().equals(auth.roleId())) {
      throw new UnauthorizedOperationException("patient ID mismatch");
    }
  }
}
