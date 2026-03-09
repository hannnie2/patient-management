package org.dbms.dbmshealthcare.service;

import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTClaimsSet;
import java.sql.Date;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.constants.JwtType;
import org.dbms.dbmshealthcare.constants.Role;
import org.dbms.dbmshealthcare.dto.IdentityCheckDto;
import org.dbms.dbmshealthcare.dto.UserCreateDto;
import org.dbms.dbmshealthcare.dto.UserResponseDto;
import org.dbms.dbmshealthcare.model.Provider;
import org.dbms.dbmshealthcare.model.Patient;
import org.dbms.dbmshealthcare.model.User;
import org.dbms.dbmshealthcare.model.pojo.TokenPair;
import org.dbms.dbmshealthcare.repository.ProviderRepository;
import org.dbms.dbmshealthcare.repository.PatientRepository;
import org.dbms.dbmshealthcare.repository.UserRepository;
import org.dbms.dbmshealthcare.utils.JwtUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserService userService;
  private final UserRepository userRepository;
  private final ProviderRepository providerRepository;
  private final PatientRepository patientRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtUtils jwtUtils;

  public UserResponseDto register(UserCreateDto dto) {
    User user = new User();
    user.setName(dto.name());
    user.setEmail(dto.email());
    user.setPassword(passwordEncoder.encode(dto.password()));
    user.setDateOfBirth(dto.dateOfBirth());
    user.setPhoneNumber(dto.phoneNumber());
    User saved = userRepository.save(user);
    return toResponseDto(saved);
  }

  @Transactional
  public void verifyIdentity(UUID userId, IdentityCheckDto dto) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

    if (dto.licenseNumber() != null) {
      Provider provider = providerRepository.findByLicenseNumber(dto.licenseNumber())
          .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
      provider.setUserId(userId);
      providerRepository.save(provider);
      if (!user.getRoles().contains(Role.DOCTOR)) {
        user.getRoles().add(Role.DOCTOR);
        user.getRoles().remove(Role.GUEST);
      }
    } else if (dto.personalHealthNumber() != null) {
      Patient patient = patientRepository.findByPersonalHealthNumber(dto.personalHealthNumber())
          .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
      patient.setUserId(userId);
      patientRepository.save(patient);
      if (!user.getRoles().contains(Role.PATIENT)) {
        user.getRoles().add(Role.PATIENT);
        user.getRoles().remove(Role.GUEST);
      }
    } else {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
          "Either licenseNumber or personalHealthNumber must be provided");
    }

    userRepository.save(user);
  }

  public TokenPair login(String email, String password, boolean rememberMe) throws Exception {
    User user = userService.loadUserByUsername(email);

    if (!passwordEncoder.matches(password, user.getPassword())) {
      throw new RuntimeException("Invalid credentials");
    }

    UUID userId = user.getId();
    String roleId = resolveRoleId(user, userId);

    Map<String, Object> claims = Map.of(
        "roles", user.getRoles(),
        "profile", Map.of(
            "id", userId.toString(),
            "role_id", roleId,
            "name", user.getName() == null ? "" : user.getName(),
            "date_of_birth", user.getDateOfBirth() == null ? "" : user.getDateOfBirth().toString()
        )
    );

    TokenPair tokens = jwtUtils.generateToken(email, claims, rememberMe);

    user.setJwtId(tokens.jti());
    userRepository.save(user);

    return tokens;
  }

  public JWT refreshToken(String refreshToken) {
    try {
      JWT jwt = jwtUtils.decodeToken(refreshToken);
      JWTClaimsSet claimsSet = jwt.getJWTClaimsSet();

      String jwtIdClaim = claimsSet.getJWTID();
      String email = claimsSet.getSubject();

      verifyJwtId(jwtIdClaim, email);

      Map<String, Object> claims = Map.of(
          "roles", claimsSet.getListClaim("roles"),
          "profile", claimsSet.getJSONObjectClaim("profile"));

      return jwtUtils.generateToken(email, claims,
          Date.from(Instant.now().plusSeconds(5 * 60)), JwtType.ACCESS);
    } catch (Exception e) {
      throw new RuntimeException("Error refreshing token");
    }
  }

  private String resolveRoleId(User user, UUID userId) {
    if (user.getRoles().contains(Role.DOCTOR)) {
      return providerRepository.findByUserId(userId).map(d -> d.getId().toString()).orElse("");
    }
    if (user.getRoles().contains(Role.PATIENT)) {
      return patientRepository.findByUserId(userId).map(p -> p.getId().toString()).orElse("");
    }
    return "";
  }

  private void verifyJwtId(String jwtId, String email) {
    User user = userService.loadUserByUsername(email);
    if (!jwtId.equals(user.getJwtId())) {
      throw new RuntimeException("Invalidated refresh token present");
    }
  }

  private UserResponseDto toResponseDto(User user) {
    return new UserResponseDto(user.getId(), user.getName(), user.getEmail(),
        user.getDateOfBirth(), user.getPhoneNumber(), user.getRoles(), user.getCreatedAt());
  }
}
