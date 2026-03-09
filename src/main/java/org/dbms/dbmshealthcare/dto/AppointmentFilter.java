package org.dbms.dbmshealthcare.dto;

import java.time.LocalDate;
import java.util.UUID;
import lombok.Data;
import org.dbms.dbmshealthcare.constants.AppointmentStatus;

@Data
public class AppointmentFilter {

  private UUID patientId;
  private UUID doctorId;
  private LocalDate from;
  private LocalDate to;
  private AppointmentStatus status;
}
