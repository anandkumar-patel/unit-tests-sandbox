package mockito.service;

import mockito.entity.User;
import mockito.exceptions.EmailAlreadyExistsException;
import mockito.exceptions.InvalidUserException;
import mockito.exceptions.UserNotFoundException;
import mockito.model.UserRequest;
import mockito.model.UserResponse;
import mockito.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getAllUsers_UsersExist_ReturnsUserList() {
        User user = User.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<UserResponse> users = userService.getAllUsers();

        assertEquals(1, users.size());
        assertEquals(1L, users.get(0).getId());
        assertEquals("Anand", users.get(0).getName());
        assertEquals("anand@gmail.com", users.get(0).getEmail());
        verify(userRepository).findAll();
    }

    @Test
    void getAllUsers_NoUsers_ReturnsEmptyList() {
        when(userRepository.findAll()).thenReturn(List.of());

        List<UserResponse> users = userService.getAllUsers();

        assertTrue(users.isEmpty());
        verify(userRepository).findAll();
    }

    @Test
    void getAllUsers_ValidPagination_ReturnsUserPage() {
        User user = User.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        Page<User> expectedPage = new PageImpl<>(List.of(user), PageRequest.of(2, 20), 1);

        when(userRepository.findAll(any(Pageable.class)))
                .thenReturn(expectedPage);

        Page<UserResponse> actualPage = userService.getAllUsers(2, 20);

        assertNotNull(actualPage);
        assertEquals(1, actualPage.getContent().size());
        assertEquals(1L, actualPage.getContent().get(0).getId());
        assertEquals("Anand", actualPage.getContent().get(0).getName());

        verify(userRepository).findAll(
                argThat((Pageable pageable) ->
                        pageable.getPageNumber() == 2 &&
                                pageable.getPageSize() == 20
                )
        );
    }

    @Test
    public void getUserById_UserExists_ReturnsUser() {
        User user = User.builder()
                .id(1L).name("Anand").email("anand@gmail.com")
                .build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponse foundUser = userService.getUserById(1L);

        assertEquals(1L, foundUser.getId());
        assertEquals("Anand", foundUser.getName());
        assertEquals("anand@gmail.com", foundUser.getEmail());

        verify(userRepository).findById(1L);
    }

    @Test
    public void getUserById_UserDoesNotExist_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserById(1L)
        );

        assertEquals("User not found", exception.getMessage());
        verify(userRepository).findById(1L);
    }

    @Test
    void getUserByEmail_UserExists_ReturnsUser() {
        User user = User.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        when(userRepository.findByEmail("anand@gmail.com")).thenReturn(Optional.of(user));

        UserResponse foundUser = userService.getUserByEmail("anand@gmail.com");

        assertEquals(1L, foundUser.getId());
        assertEquals("Anand", foundUser.getName());
        assertEquals("anand@gmail.com", foundUser.getEmail());
        verify(userRepository).findByEmail("anand@gmail.com");
    }

    @Test
    void getUserByEmail_UserDoesNotExist_ThrowsException() {
        when(userRepository.findByEmail("missing@gmail.com")).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserByEmail("missing@gmail.com")
        );

        assertEquals("User not found", exception.getMessage());
        verify(userRepository).findByEmail("missing@gmail.com");
    }

    @Test
    void createUser_ValidUser_ReturnsCreatedUser() {
        UserRequest request = UserRequest.builder()
                .name("Anand")
                .email("anand@gmail.com")
                .build();

        User savedUser = User.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();

        when(userRepository.existsByEmail("anand@gmail.com")).thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        UserResponse actualUser = userService.createUser(request);

        assertNotNull(actualUser);
        assertEquals(1L, actualUser.getId());
        assertEquals("Anand", actualUser.getName());
        assertEquals("anand@gmail.com", actualUser.getEmail());

        verify(userRepository).save(argThat(user ->
                "Anand".equals(user.getName()) && "anand@gmail.com".equals(user.getEmail())
        ));
    }

    @Test
    void createUser_EmailAlreadyExists_ThrowsException() {
        UserRequest request = UserRequest.builder()
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        when(userRepository.existsByEmail("anand@gmail.com")).thenReturn(true);

        EmailAlreadyExistsException exception = assertThrows(
                EmailAlreadyExistsException.class,
                () -> userService.createUser(request)
        );

        assertEquals("Email already exists", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_NullRequest_ThrowsException() {
        InvalidUserException exception = assertThrows(
                InvalidUserException.class,
                () -> userService.createUser(null)
        );

        assertEquals("Name and email are required", exception.getMessage());
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_BlankName_ThrowsException() {
        UserRequest request = UserRequest.builder()
                .name("  ")
                .email("anand@gmail.com")
                .build();

        InvalidUserException exception = assertThrows(
                InvalidUserException.class,
                () -> userService.createUser(request)
        );

        assertEquals("Name and email are required", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_BlankEmail_ThrowsException() {
        UserRequest request = UserRequest.builder()
                .name("Anand")
                .email(" ")
                .build();

        InvalidUserException exception = assertThrows(
                InvalidUserException.class,
                () -> userService.createUser(request)
        );

        assertEquals("Name and email are required", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUser_UserExists_ReturnsUpdatedUser() {
        User existingUser = User.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();

        UserRequest updatedUser = UserRequest.builder()
                .name("Anand Patel")
                .email("anandpatel@gmail.com")
                .build();

        User expectedUser = User.builder()
                .id(1L)
                .name("Anand Patel")
                .email("anandpatel@gmail.com")
                .build();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail("anandpatel@gmail.com"))
                .thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenReturn(expectedUser);

        UserResponse actualUser = userService.updateUser(1L, updatedUser);

        assertNotNull(actualUser);
        assertEquals(1L, actualUser.getId());
        assertEquals("Anand Patel", actualUser.getName());
        assertEquals("anandpatel@gmail.com", actualUser.getEmail());

        verify(userRepository).findById(1L);
        verify(userRepository).save(existingUser);
    }

    @Test
    void updateUser_SameEmail_ReturnsUpdatedUser() {
        User existingUser = User.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        UserRequest request = UserRequest.builder()
                .name("Anand Patel")
                .email("anand@gmail.com")
                .build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenReturn(existingUser);

        UserResponse actualUser = userService.updateUser(1L, request);

        assertEquals("Anand Patel", actualUser.getName());
        assertEquals("anand@gmail.com", actualUser.getEmail());
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository).save(existingUser);
    }

    @Test
    void updateUser_UserDoesNotExist_ThrowsException() {
        UserRequest updatedUser = UserRequest.builder()
                .name("Anand Patel")
                .email("anandpatel@gmail.com")
                .build();

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.updateUser(1L, updatedUser)
        );

        assertEquals("User not found", exception.getMessage());

        verify(userRepository).findById(1L);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUser_EmailAlreadyExists_ThrowsException() {
        User existingUser = User.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        UserRequest request = UserRequest.builder()
                .name("Anand Patel")
                .email("taken@gmail.com")
                .build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail("taken@gmail.com")).thenReturn(true);

        EmailAlreadyExistsException exception = assertThrows(
                EmailAlreadyExistsException.class,
                () -> userService.updateUser(1L, request)
        );

        assertEquals("Email already exists", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUser_InvalidRequest_ThrowsException() {
        UserRequest request = UserRequest.builder()
                .name(null)
                .email("anand@gmail.com")
                .build();

        InvalidUserException exception = assertThrows(
                InvalidUserException.class,
                () -> userService.updateUser(1L, request)
        );

        assertEquals("Name and email are required", exception.getMessage());
        verify(userRepository, never()).findById(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateEmail_ValidEmail_ReturnsUpdatedUser() {
        User existingUser = User.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail("anandpatel@gmail.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(existingUser);

        UserResponse actualUser = userService.updateEmail(1L, "anandpatel@gmail.com");

        assertEquals(1L, actualUser.getId());
        assertEquals("Anand", actualUser.getName());
        assertEquals("anandpatel@gmail.com", actualUser.getEmail());
        verify(userRepository).save(existingUser);
    }

    @Test
    void updateEmail_SameEmail_ReturnsUser() {
        User existingUser = User.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenReturn(existingUser);

        UserResponse actualUser = userService.updateEmail(1L, "anand@gmail.com");

        assertEquals("anand@gmail.com", actualUser.getEmail());
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository).save(existingUser);
    }

    @Test
    void updateEmail_BlankEmail_ThrowsException() {
        InvalidUserException exception = assertThrows(
                InvalidUserException.class,
                () -> userService.updateEmail(1L, " ")
        );

        assertEquals("Name and email are required", exception.getMessage());
        verify(userRepository, never()).findById(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateEmail_NullEmail_ThrowsException() {
        InvalidUserException exception = assertThrows(
                InvalidUserException.class,
                () -> userService.updateEmail(1L, null)
        );

        assertEquals("Name and email are required", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateEmail_UserDoesNotExist_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.updateEmail(1L, "anandpatel@gmail.com")
        );

        assertEquals("User not found", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateEmail_EmailAlreadyExists_ThrowsException() {
        User existingUser = User.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail("taken@gmail.com")).thenReturn(true);

        EmailAlreadyExistsException exception = assertThrows(
                EmailAlreadyExistsException.class,
                () -> userService.updateEmail(1L, "taken@gmail.com")
        );

        assertEquals("Email already exists", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void deleteUser_UserExists_DeletesUser() {
        User user = User.builder()
                .id(1L)
                .name("Anand")
                .email("anand@gmail.com")
                .build();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository).findById(1L);
        verify(userRepository).delete(user);
    }

    @Test
    void deleteUser_UserDoesNotExist_ThrowsException() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.deleteUser(1L)
        );

        assertEquals("User not found", exception.getMessage());

        verify(userRepository).findById(1L);
        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void deleteUser_RepositoryFails_ThrowsException() {
        when(userRepository.findById(1L))
                .thenThrow(new RuntimeException("Database connection failed"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.deleteUser(1L)
        );

        assertEquals("Database connection failed", exception.getMessage());

        verify(userRepository).findById(1L);
        verify(userRepository, never()).delete(any(User.class));
    }
}
