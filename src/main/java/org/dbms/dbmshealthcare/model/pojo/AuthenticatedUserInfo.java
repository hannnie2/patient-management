package org.dbms.dbmshealthcare.model.pojo;

import java.util.UUID;
import org.dbms.dbmshealthcare.constants.Role;

public record AuthenticatedUserInfo(UUID id, Role role, UUID roleId) {

}
