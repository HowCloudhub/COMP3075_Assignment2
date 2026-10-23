package ca.gbc.comp3095.userservice;

import ca.gbc.comp3095.userservice.controller.UserController;
import ca.gbc.comp3095.userservice.dto.UserRequest;
import ca.gbc.comp3095.userservice.dto.UserResponse;
import ca.gbc.comp3095.userservice.exception.DuplicateEmailException;
import ca.gbc.comp3095.userservice.exception.GlobalExceptionHandler;
import ca.gbc.comp3095.userservice.model.UserRole;
import ca.gbc.comp3095.userservice.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void createUser_ValidRequest_Returns201Created() throws Exception {
        UserResponse response = new UserResponse(
                1L,
                "alex@gbc.ca",
                "Alex",
                "Chen",
                UserRole.STUDENT,
                "Computer Technology",
                true
        );
        when(userService.createUser(any(UserRequest.class))).thenReturn(response);

        String requestJson = """
                {
                  "email": "Alex@GBC.ca",
                  "firstName": "Alex",
                  "lastName": "Chen",
                  "role": "STUDENT",
                  "department": "Computer Technology",
                  "active": true
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/users/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("alex@gbc.ca"))
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @Test
    void createUser_InvalidEmailOrMissingFields_Returns400BadRequest() throws Exception {
        String invalidJson = """
                {
                  "email": "not-an-email",
                  "firstName": "",
                  "lastName": "Chen",
                  "role": "STUDENT"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(any());
    }

    @Test
    void getUsers_UnknownRoleFilter_Returns400BadRequest() throws Exception {
        mockMvc.perform(get("/api/users").param("role", "UNKNOWN_ROLE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createUser_DuplicateEmail_Returns409Conflict() throws Exception {
        when(userService.createUser(any(UserRequest.class)))
                .thenThrow(new DuplicateEmailException("Duplicate email"));

        String requestJson = """
                {
                  "email": "alex@gbc.ca",
                  "firstName": "Alex",
                  "lastName": "Chen",
                  "role": "STUDENT"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isConflict());
    }
}