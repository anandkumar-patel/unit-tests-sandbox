package mockito.repository;

import mockito.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void save_ValidUser_ReturnsSavedUser() {
        User user = User.builder()
                .name("Anand")
                .email("anand@gmail.com")
                .build();

        User savedUser = userRepository.save(user);

        assertNotNull(savedUser.getId());
        assertEquals("Anand", savedUser.getName());
        assertEquals("anand@gmail.com", savedUser.getEmail());
    }

    @Test
    void findById_UserExists_ReturnsUser() {
        User user = User.builder()
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        User savedUser = userRepository.save(user);

        Optional<User> retrievedUser = userRepository.findById(savedUser.getId());

        assertTrue(retrievedUser.isPresent());
        assertEquals(savedUser.getId(), retrievedUser.get().getId());
        assertEquals("Anand", retrievedUser.get().getName());
        assertEquals("anand@gmail.com", retrievedUser.get().getEmail());
    }

    @Test
    void findById_UserDoesNotExist_ReturnsEmpty() {
        Optional<User> retrievedUser = userRepository.findById(999L);

        assertTrue(retrievedUser.isEmpty());
    }

    @Test
    void findByEmail_UserExists_ReturnsUser() {
        User user = User.builder()
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        userRepository.save(user);

        Optional<User> retrievedUser = userRepository.findByEmail("anand@gmail.com");

        assertTrue(retrievedUser.isPresent());
        assertEquals("Anand", retrievedUser.get().getName());
        assertEquals("anand@gmail.com", retrievedUser.get().getEmail());
    }

    @Test
    void findByEmail_UserDoesNotExist_ReturnsEmpty() {
        Optional<User> retrievedUser = userRepository.findByEmail("missing@gmail.com");

        assertTrue(retrievedUser.isEmpty());
    }

    @Test
    void existsByEmail_EmailExists_ReturnsTrue() {
        User user = User.builder()
                .name("Anand")
                .email("anand@gmail.com")
                .build();
        userRepository.save(user);

        boolean exists = userRepository.existsByEmail("anand@gmail.com");

        assertTrue(exists);
    }

    @Test
    void existsByEmail_EmailDoesNotExist_ReturnsFalse() {
        boolean exists = userRepository.existsByEmail("missing@gmail.com");

        assertFalse(exists);
    }

    @Test
    void findAll_UsersExist_ReturnsAllUsers() {
        userRepository.save(User.builder().name("Anand").email("anand@gmail.com").build());
        userRepository.save(User.builder().name("Anand Patel").email("anandpatel@gmail.com").build());

        List<User> users = userRepository.findAll();

        assertEquals(2, users.size());
    }

    @Test
    void findAll_ValidPagination_ReturnsUserPage() {
        userRepository.save(User.builder().name("Anand").email("anand@gmail.com").build());
        userRepository.save(User.builder().name("Anand Patel").email("anandpatel@gmail.com").build());
        userRepository.save(User.builder().name("John").email("john@gmail.com").build());

        Pageable pageable = PageRequest.of(0, 2);
        Page<User> actualPage = userRepository.findAll(pageable);

        assertNotNull(actualPage);
        assertEquals(2, actualPage.getContent().size());
        assertEquals(3, actualPage.getTotalElements());
        assertEquals(2, actualPage.getTotalPages());
        assertEquals(0, actualPage.getNumber());
        assertEquals(2, actualPage.getSize());
    }

    @Test
    void save_ExistingUser_ReturnsUpdatedUser() {
        User savedUser = userRepository.save(User.builder()
                .name("Anand")
                .email("anand@gmail.com")
                .build());

        savedUser.setName("Anand Patel");
        savedUser.setEmail("anandpatel@gmail.com");
        User updatedUser = userRepository.save(savedUser);

        assertEquals(savedUser.getId(), updatedUser.getId());
        assertEquals("Anand Patel", updatedUser.getName());
        assertEquals("anandpatel@gmail.com", updatedUser.getEmail());
    }

    @Test
    void delete_UserExists_DeletesUser() {
        User savedUser = userRepository.save(User.builder()
                .name("Anand")
                .email("anand@gmail.com")
                .build());

        userRepository.delete(savedUser);

        Optional<User> retrievedUser = userRepository.findById(savedUser.getId());
        assertTrue(retrievedUser.isEmpty());
    }

    @Test
    void deleteById_UserExists_DeletesUser() {
        User savedUser = userRepository.save(User.builder()
                .name("Anand")
                .email("anand@gmail.com")
                .build());

        userRepository.deleteById(savedUser.getId());

        assertFalse(userRepository.existsById(savedUser.getId()));
    }
}
