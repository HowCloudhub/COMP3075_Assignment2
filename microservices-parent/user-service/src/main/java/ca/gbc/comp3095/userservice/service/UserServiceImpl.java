package ca.gbc.comp3095.userservice.service;

import ca.gbc.comp3095.userservice.dto.UserRequest;
import ca.gbc.comp3095.userservice.dto.UserResponse;
import ca.gbc.comp3095.userservice.exception.DuplicateEmailException;
import ca.gbc.comp3095.userservice.exception.ResourceNotFoundException;
import ca.gbc.comp3095.userservice.model.User;
import ca.gbc.comp3095.userservice.model.UserRole;
import ca.gbc.comp3095.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserResponse createUser(UserRequest userRequest) {
        log.info("Creating a new user {}", userRequest.email());

        String normalizedEmail = userRequest.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException("A user with email '" + normalizedEmail + "' already exists");
        }

        User user = User.builder()
                .email(normalizedEmail)
                .firstName(userRequest.firstName().trim())
                .lastName(userRequest.lastName().trim())
                .role(userRequest.role())
                .department(userRequest.department())
                .active(userRequest.active() == null || userRequest.active())
                .build();

        User savedUser = userRepository.save(user);
        log.info("User {} is saved", savedUser.getId());

        return mapToUserResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getUsers(UserRole role) {
        log.info("Returning a list of users (role filter={})", role);

        List<User> users = (role == null)
                ? userRepository.findAll()
                : userRepository.findByRole(role);

        return users.stream()
                .map(this::mapToUserResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        log.info("Retrieving user with id {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id=" + userId));

        return mapToUserResponse(user);
    }

    @Override
    public Long updateUser(Long userId, UserRequest userRequest) {
        log.info("Updating a user with id {}", userId);

        User existing = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id=" + userId));

        String normalizedEmail = userRequest.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, userId)) {
            throw new DuplicateEmailException("A user with email '" + normalizedEmail + "' already exists");
        }

        existing.setEmail(normalizedEmail);
        existing.setFirstName(userRequest.firstName().trim());
        existing.setLastName(userRequest.lastName().trim());
        existing.setRole(userRequest.role());
        existing.setDepartment(userRequest.department());
        existing.setActive(userRequest.active() == null || userRequest.active());

        Long updatedId = userRepository.save(existing).getId();
        log.info("Updated user with id {}", updatedId);
        return updatedId;
    }

    @Override
    public void deleteUser(Long userId) {
        log.info("Deleting a user with id {}", userId);

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id=" + userId);
        }

        userRepository.deleteById(userId);
        log.info("Deleted user with id {}", userId);
    }

    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                user.getDepartment(),
                user.isActive()
        );
    }
}