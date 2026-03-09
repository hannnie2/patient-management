package org.dbms.dbmshealthcare.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.dto.AppointmentCreateDto;
import org.dbms.dbmshealthcare.dto.AppointmentFilter;
import org.dbms.dbmshealthcare.dto.AppointmentUpdateDto;
import org.dbms.dbmshealthcare.model.Appointment;
import org.dbms.dbmshealthcare.service.AppointmentService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointment Controller", description = "API endpoints for managing appointments")
public class AppointmentController {

  private final AppointmentService appointmentService;

  @Operation(summary = "Get available time slots for a doctor on a given date")
  @GetMapping("/available")
  public List<LocalDateTime> getAvailableSlots(
      @RequestParam UUID doctorId,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    return appointmentService.getAvailableSlots(doctorId, date);
  }

  @Operation(summary = "Book an appointment")
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Appointment createAppointment(@Valid @RequestBody AppointmentCreateDto dto) {
    return appointmentService.createAppointment(dto);
  }

  @GetMapping("/{id}")
  public Appointment getAppointment(@PathVariable UUID id) {
    return appointmentService.getAppointmentById(id);
  }

  @GetMapping
  public List<Appointment> getAppointments(AppointmentFilter filter) {
    return appointmentService.getAppointments(filter);
  }

  @Operation(summary = "Update appointment status or visit reason")
  @PutMapping("/{id}")
  public Appointment updateAppointment(@PathVariable UUID id,
      @RequestBody AppointmentUpdateDto dto) {
    return appointmentService.updateAppointment(id, dto);
  }

  @Operation(summary = "Cancel and remove an appointment")
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteAppointment(@PathVariable UUID id) {
    appointmentService.deleteAppointment(id);
  }
}
