package org.dbms.dbmshealthcare.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
import org.dbms.dbmshealthcare.constants.PaymentStatus;

public record PaymentCreateDto(
    @NotNull UUID medicalRecordId,
    BigDecimal amount,
    PaymentStatus status
) {
}
