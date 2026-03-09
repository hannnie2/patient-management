package org.dbms.dbmshealthcare.utils;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.dbms.dbmshealthcare.constants.Role;
import org.dbms.dbmshealthcare.model.pojo.AuthenticatedUserInfo;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public class AuthUtils {

  public static AuthenticatedUserInfo getAuthenticatedUserInfo() {
    Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    Map<String, Object> claims = jwt.getClaims();
    Map<String, Object> profileClaim = (Map<String, Object>) claims.get("profile");

    String roleClaim = ((List<String>) claims.get("roles")).get(0);
    Role role = Role.valueOf(roleClaim);

    UUID id = UUID.fromString((String) profileClaim.get("id"));

    String roleIdStr = (String) profileClaim.get("role_id");
    UUID roleId = (roleIdStr == null || roleIdStr.isBlank()) ? null : UUID.fromString(roleIdStr);

    return new AuthenticatedUserInfo(id, role, roleId);
  }
}
