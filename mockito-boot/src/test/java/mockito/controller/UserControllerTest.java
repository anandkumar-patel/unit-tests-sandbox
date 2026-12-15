package mockito.controller;

import mockito.exceptions.EmailAlreadyExistsException;
import mockito.exceptions.GlobalExceptionHandler;
import mockito.exceptions.InvalidUserException;
import mockito.exceptions.UserNotFoundException;
import mockito.model.UserRequest;
import mockito.model.UserResponse;
import mockito.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void getAllUsers_UsersExist_ReturnsUserList() throws Exception {
        UserResponse user = UserResponse.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        when(userService.getAllUsers()).thenReturn(List.of(user));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Anand"))
                .andExpect(jsonPath("$[0].email").value("anand@gmail.com"));
    }

    @Test
    void getAllUsers_NoUsers_ReturnsEmptyList() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of());

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getUserById_UserExists_ReturnsUser() throws Exception {
        UserResponse user = UserResponse.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        when(userService.getUserById(1L)).thenReturn(user);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Anand"))
                .andExpect(jsonPath("$.email").value("anand@gmail.com"));
    }

    @Test
    void getUserById_UserDoesNotExist_ReturnsNotFound() throws Exception {
        when(userService.getUserById(1L)).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void getUserByEmail_UserExists_ReturnsUser() throws Exception {
        UserResponse user = UserResponse.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        when(userService.getUserByEmail("anand@gmail.com")).thenReturn(user);

        mockMvc.perform(get("/api/users/email/anand@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value("anand@gmail.com"));
    }

    @Test
    void getUserByEmail_UserDoesNotExist_ReturnsNotFound() throws Exception {
        when(userService.getUserByEmail("missing@gmail.com"))
                .thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get("/api/users/email/missing@gmail.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void createUser_ValidUser_ReturnsCreatedUser() throws Exception {
        UserResponse response = UserResponse.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        when(userService.createUser(any(UserRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Anand","email":"anand@gmail.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Anand"))
                .andExpect(jsonPath("$.email").value("anand@gmail.com"));
    }

    @Test
    void createUser_InvalidRequest_ReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","email":"not-an-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(userService, never()).createUser(any(UserRequest.class));
    }

    @Test
    void createUser_EmailAlreadyExists_ReturnsConflict() throws Exception {
        when(userService.createUser(any(UserRequest.class)))
                .thenThrow(new EmailAlreadyExistsException("Email already exists"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Anand","email":"anand@gmail.com"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Email already exists"));
    }

    @Test
    void updateUser_UserExists_ReturnsUpdatedUser() throws Exception {
        UserResponse response = UserResponse.builder()
                .id(1L)
                .name("Anand Patel")
                .email("anandpatel@gmail.com")
                .build();
        when(userService.updateUser(eq(1L), any(UserRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Anand Patel","email":"anandpatel@gmail.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Anand Patel"))
                .andExpect(jsonPath("$.email").value("anandpatel@gmail.com"));
    }

    @Test
    void updateUser_UserDoesNotExist_ReturnsNotFound() throws Exception {
        when(userService.updateUser(eq(1L), any(UserRequest.class)))
                .thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Anand Patel","email":"anandpatel@gmail.com"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void updateUser_InvalidRequest_ReturnsBadRequest() throws Exception {
        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","email":"anand@gmail.com"}
                                """))
                .andExpect(status().isBadRequest());

        verify(userService, never()).updateUser(any(), any());
    }

    @Test
    void updateEmail_ValidEmail_ReturnsUpdatedUser() throws Exception {
        UserResponse response = UserResponse.builder()
                .id(1L)
                .name("Anand")
                .email("anandpatel@gmail.com")
                .build();
        when(userService.updateEmail(1L, "anandpatel@gmail.com")).thenReturn(response);

        mockMvc.perform(patch("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"anandpatel@gmail.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("anandpatel@gmail.com"));
    }

    @Test
    void updateEmail_BlankEmail_ReturnsBadRequest() throws Exception {
        when(userService.updateEmail(1L, " "))
                .thenThrow(new InvalidUserException("Name and email are required"));

        mockMvc.perform(patch("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":" "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Name and email are required"));
    }

    @Test
    void deleteUser_UserExists_ReturnsNoContent() throws Exception {
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }

    @Test
    void deleteUser_UserDoesNotExist_ReturnsNotFound() throws Exception {
        doThrow(new UserNotFoundException("User not found")).when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }
}
