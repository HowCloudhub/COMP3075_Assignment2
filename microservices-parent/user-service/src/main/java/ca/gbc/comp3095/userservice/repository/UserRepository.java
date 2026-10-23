package ca.gbc.comp3095.userservice.repository;

import ca.gbc.comp3095.userservice.model.User;
import ca.gbc.comp3095.userservice.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findByRole(UserRole role);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
