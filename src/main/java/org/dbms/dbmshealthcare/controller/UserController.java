package org.dbms.dbmshealthcare.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.dto.UserUpdateDto;
import org.dbms.dbmshealthcare.model.User;
import org.dbms.dbmshealthcare.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Controller", description = "API endpoints for user management")
public class UserController {

  private final UserService userService;

  @Operation(summary = "Get user by ID")
  @GetMapping("/{id}")
  public User getUser(@PathVariable UUID id) {
    return userService.getUserById(id);
  }

  @GetMapping
  public List<User> getUsers() {
    return userService.getUsers();
  }

  @PutMapping("/{id}")
  public User updateUser(@PathVariable UUID id, @RequestBody UserUpdateDto userUpdateDto) {
    userService.updateUser(id, userUpdateDto);
    return userService.getUserById(id);
  }
}
