package org.dbms.dbmshealthcare.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.dbms.dbmshealthcare.constants.Role;

public record UserResponseDto(
    UUID id,
    String name,
    String email,
    LocalDate dateOfBirth,
    String phoneNumber,
    List<Role> roles,
    Instant createdAt
) {
}
