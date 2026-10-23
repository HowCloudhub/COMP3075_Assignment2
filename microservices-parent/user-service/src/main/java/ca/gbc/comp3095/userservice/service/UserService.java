package ca.gbc.comp3095.userservice.service;

import ca.gbc.comp3095.userservice.dto.UserRequest;
import ca.gbc.comp3095.userservice.dto.UserResponse;
import ca.gbc.comp3095.userservice.model.UserRole;

import java.util.List;

public interface UserService {

    UserResponse createUser(UserRequest userRequest);

    List<UserResponse> getUsers(UserRole role);

    UserResponse getUserById(Long userId);

    Long updateUser(Long userId, UserRequest userRequest);

    void deleteUser(Long userId);
}
