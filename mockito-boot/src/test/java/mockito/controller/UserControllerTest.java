package mockito.controller;

import mockito.model.UserRequest;
import mockito.model.UserResponse;
import mockito.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    public void getUserById_UserExists_ReturnsUser() throws Exception {
        UserResponse user = UserResponse.builder()
                .id(1L).name("John").email("john.doe@example.com")
                .build();
        when(userService.getUserById(1L)).thenReturn(user);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"));
    }

    @Test
    public void createUser_ValidUser_ReturnsCreatedUser() {
        given(userService.createUser(ArgumentMatchers.any(UserRequest.class)))
                .willAnswer(invocation -> {
                    UserRequest request = invocation.getArgument(0);
                    return UserResponse.builder()
                            .id(1L)
                            .name(request.getName())
                            .email(request.getEmail())
                            .build();
                });
    }

    // Add more test methods for other endpoints like createUser, updateUser, deleteUser
}
