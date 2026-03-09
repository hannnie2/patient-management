package org.dbms.dbmshealthcare.controller;

import com.nimbusds.jwt.JWT;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.dto.IdentityCheckDto;
import org.dbms.dbmshealthcare.dto.UserCreateDto;
import org.dbms.dbmshealthcare.dto.UserLoginDto;
import org.dbms.dbmshealthcare.dto.UserResponseDto;
import org.dbms.dbmshealthcare.model.pojo.TokenPair;
import org.dbms.dbmshealthcare.service.AuthService;
import org.dbms.dbmshealthcare.utils.AuthUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication Controller", description = "API endpoints for user authentication and authorization")
public class AuthController {

  private final AuthService authService;

  @Operation(summary = "Register new user")
  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  public UserResponseDto createUser(@Valid @RequestBody UserCreateDto userCreateDto) {
    return authService.register(userCreateDto);
  }

  @PostMapping("/identity")
  public ResponseEntity<String> verifyIdentity(
      @Valid @RequestBody IdentityCheckDto identityCheckDto, HttpServletResponse httpResponse) {
    authService.verifyIdentity(AuthUtils.getAuthenticatedUserInfo().id(), identityCheckDto);

    httpResponse.addHeader("Set-Cookie", buildCookie("refresh_token", "", 0).toString());
    httpResponse.addHeader("Set-Cookie", buildCookie("access_token", "", 0).toString());

    return ResponseEntity.ok("Verification successful");
  }

  @Operation(summary = "User login")
  @PostMapping("/login")
  public ResponseEntity<String> login(@RequestBody UserLoginDto loginDto,
      HttpServletResponse httpResponse) throws Exception {
    TokenPair tokens = authService.login(loginDto.email(), loginDto.password(),
        loginDto.rememberMe());

    httpResponse.addHeader("Set-Cookie",
        buildCookie("refresh_token", tokens.refreshToken(),
            loginDto.rememberMe() ? 15 * 24 * 60 * 60 : 24 * 60 * 60).toString());
    httpResponse.addHeader("Set-Cookie",
        buildCookie("access_token", tokens.accessToken(), 5 * 60).toString());

    return ResponseEntity.ok("Login successful");
  }

  @PostMapping("/logout")
  public ResponseEntity<String> logout(HttpServletResponse httpResponse) {
    httpResponse.addHeader("Set-Cookie", buildCookie("refresh_token", "", 0).toString());
    httpResponse.addHeader("Set-Cookie", buildCookie("access_token", "", 0).toString());
    return ResponseEntity.ok("Logout successful");
  }

  @PreAuthorize("hasRole('Refresh_token')")
  @PostMapping("/refresh")
  public ResponseEntity<String> refreshToken(HttpServletResponse httpResponse) {
    Jwt refreshToken = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    JWT accessToken = authService.refreshToken(refreshToken.getTokenValue());
    httpResponse.addHeader("Set-Cookie",
        buildCookie("access_token", accessToken.serialize(), 5 * 60).toString());
    return ResponseEntity.ok("Token refreshed");
  }

  @GetMapping("/me")
  public ResponseEntity<Map<String, Object>> me() {
    Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    return ResponseEntity.ok(jwt.getClaims());
  }

  private ResponseCookie buildCookie(String name, String value, int maxAge) {
    return ResponseCookie.from(name, value)
        .httpOnly(true)
        .secure(true)
        .sameSite("None")
        .path("/")
        .maxAge(maxAge)
        .build();
  }
}
