package org.dbms.dbmshealthcare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentCreateDto(
    @NotNull UUID providerId,
    @NotNull LocalDateTime startTime,
    @NotBlank String visitReason
) {
}
