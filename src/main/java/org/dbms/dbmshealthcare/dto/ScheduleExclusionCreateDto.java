package org.dbms.dbmshealthcare.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ScheduleExclusionCreateDto(
    @NotNull LocalDate excludedDate,
    String reason
) {
}
