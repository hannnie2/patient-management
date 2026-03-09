package org.dbms.dbmshealthcare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.dbms.dbmshealthcare.model.pojo.Prescription;

public record MedicalRecordCreateDto(
    @NotNull UUID patientId,
    @NotNull UUID providerId,

    @NotBlank(message = "Visit reason is required")
    String visitReason,

    @NotBlank(message = "Patient description is required")
    String patientDescription,

    String doctorNotes,
    String finalDiagnosis,
    List<Prescription> prescriptions,
    BigDecimal billingAmount
) {
}
