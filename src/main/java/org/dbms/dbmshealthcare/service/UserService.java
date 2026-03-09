package org.dbms.dbmshealthcare.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.dbms.dbmshealthcare.dto.UserUpdateDto;
import org.dbms.dbmshealthcare.model.User;
import org.dbms.dbmshealthcare.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

  private final UserRepository userRepository;

  @Override
  public User loadUserByUsername(String email) throws UsernameNotFoundException {
    return userRepository.findByEmail(email)
        .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
  }

  public User getUserById(UUID id) {
    return userRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
  }

  public List<User> getUsers() {
    return userRepository.findAll();
  }

  public void updateUser(UUID id, UserUpdateDto dto) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

    if (dto.jwtId() != null) user.setJwtId(dto.jwtId());
    if (dto.roles() != null) user.setRoles(dto.roles());
    if (dto.name() != null) user.setName(dto.name());
    if (dto.phoneNumber() != null) user.setPhoneNumber(dto.phoneNumber());
    if (dto.dateOfBirth() != null) user.setDateOfBirth(dto.dateOfBirth());

    userRepository.save(user);
  }

  public void deleteUser(UUID id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    user.setDeletedAt(Instant.now());
    userRepository.save(user);
  }
}
