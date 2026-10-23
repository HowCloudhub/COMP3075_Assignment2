package ca.gbc.comp3095.userservice;

import ca.gbc.comp3095.userservice.model.User;
import ca.gbc.comp3095.userservice.model.UserRole;
import ca.gbc.comp3095.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class UserServiceApplicationTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void createUser_StoresEmailInLowerCaseAndDefaultsActiveToTrue() throws Exception {
        String body = """
                {
                  "email": "Alex@GBC.ca",
                  "firstName": "Alex",
                  "lastName": "Chen",
                  "role": "STUDENT",
                  "department": "Computer Technology"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("alex@gbc.ca"))
                .andExpect(jsonPath("$.firstName").value("Alex"))
                .andExpect(jsonPath("$.lastName").value("Chen"))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.department").value("Computer Technology"))
                .andExpect(jsonPath("$.active").value(true));

        assertThat(userRepository.findAll())
                .singleElement()
                .satisfies(saved -> {
                    assertThat(saved.getEmail()).isEqualTo("alex@gbc.ca");
                    assertThat(saved.isActive()).isTrue();
                });
    }

    @Test
    void createUser_DuplicateEmailCaseInsensitive_Returns409AndDoesNotSaveSecondRow() throws Exception {
        userRepository.save(User.builder()
                .email("alex@gbc.ca")
                .firstName("Alex")
                .lastName("Chen")
                .role(UserRole.STUDENT)
                .department("CS")
                .active(true)
                .build());

        String duplicateBody = """
                {
                  "email": "ALEX@GBC.CA",
                  "firstName": "Alexander",
                  "lastName": "Chen",
                  "role": "FACULTY"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateBody))
                .andExpect(status().isConflict());

        assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    void createUser_InvalidEmailOrMissingRequiredField_Returns400AndSavesNothing() throws Exception {
        String invalidEmailBody = """
                {
                  "email": "invalid-email",
                  "firstName": "Alex",
                  "lastName": "Chen",
                  "role": "STUDENT"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidEmailBody))
                .andExpect(status().isBadRequest());

        String missingLastNameBody = """
                {
                  "email": "alex@gbc.ca",
                  "firstName": "Alex",
                  "role": "STUDENT"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(missingLastNameBody))
                .andExpect(status().isBadRequest());

        assertThat(userRepository.count()).isZero();
    }

    @Test
    void createUser_UnknownRoleInBody_Returns400AndSavesNothing() throws Exception {
        String unknownRoleBody = """
                {
                  "email": "alex@gbc.ca",
                  "firstName": "Alex",
                  "lastName": "Chen",
                  "role": "ADMIN"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(unknownRoleBody))
                .andExpect(status().isBadRequest());

        assertThat(userRepository.count()).isZero();
    }

    @Test
    void getUsers_ReturnsAllAndFiltersByRole_AndRejectsUnknownRoleWith400() throws Exception {
        userRepository.save(User.builder()
                .email("student1@gbc.ca")
                .firstName("Sam")
                .lastName("Student")
                .role(UserRole.STUDENT)
                .active(true)
                .build());
        userRepository.save(User.builder()
                .email("faculty1@gbc.ca")
                .firstName("Fran")
                .lastName("Faculty")
                .role(UserRole.FACULTY)
                .active(true)
                .build());

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/users").param("role", "FACULTY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("faculty1@gbc.ca"));

        mockMvc.perform(get("/api/users").param("role", "INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUserById_ExistingReturns200_UnknownReturns404() throws Exception {
        User saved = userRepository.save(User.builder()
                .email("staff1@gbc.ca")
                .firstName("Morgan")
                .lastName("Staff")
                .role(UserRole.STAFF)
                .department("Library")
                .active(true)
                .build());

        mockMvc.perform(get("/api/users/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.email").value("staff1@gbc.ca"));

        mockMvc.perform(get("/api/users/{id}", 999999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateUser_Returns204AndUpdatesState_Checks404And409() throws Exception {
        User user1 = userRepository.save(User.builder()
                .email("user1@gbc.ca")
                .firstName("User")
                .lastName("One")
                .role(UserRole.STUDENT)
                .department("CS")
                .active(true)
                .build());
        User user2 = userRepository.save(User.builder()
                .email("user2@gbc.ca")
                .firstName("User")
                .lastName("Two")
                .role(UserRole.STAFF)
                .department("IT")
                .active(true)
                .build());

        String updateBody = """
                {
                  "email": "USER1.UPDATED@GBC.CA",
                  "firstName": "Updated",
                  "lastName": "Name",
                  "role": "FACULTY",
                  "department": "Engineering",
                  "active": false
                }
                """;

        mockMvc.perform(put("/api/users/{id}", user1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/{id}", user1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user1.updated@gbc.ca"))
                .andExpect(jsonPath("$.firstName").value("Updated"))
                .andExpect(jsonPath("$.role").value("FACULTY"))
                .andExpect(jsonPath("$.active").value(false));

        String conflictBody = """
                {
                  "email": "USER2@GBC.CA",
                  "firstName": "Updated",
                  "lastName": "Name",
                  "role": "FACULTY"
                }
                """;

        mockMvc.perform(put("/api/users/{id}", user1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(conflictBody))
                .andExpect(status().isConflict());

        assertThat(userRepository.findById(user1.getId()).orElseThrow().getEmail())
                .isEqualTo("user1.updated@gbc.ca");

        mockMvc.perform(put("/api/users/{id}", 999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUser_Returns204AndRemovesUser_UnknownReturns404() throws Exception {
        User saved = userRepository.save(User.builder()
                .email("delete.me@gbc.ca")
                .firstName("Delete")
                .lastName("Me")
                .role(UserRole.STUDENT)
                .active(true)
                .build());

        mockMvc.perform(delete("/api/users/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/{id}", saved.getId()))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/users/{id}", saved.getId()))
                .andExpect(status().isNotFound());
    }
}