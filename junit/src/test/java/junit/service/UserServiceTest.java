package junit.service;

import jakarta.transaction.Transactional;
import junit.entity.User;
import junit.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void testCreateUser() {
        User user = new User("Alice Smith", "alice.smith@example.com");
        User savedUser = userService.saveUser(user);

        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getName()).isEqualTo("Alice Smith");
    }

    @Test
    void testGetUserByEmail() {
        User user = new User("Bob Brown", "bob.brown@example.com");
        userRepository.save(user);

        User foundUser = userService.getUserByEmail("bob.brown@example.com");
        assertThat(foundUser).isNotNull();
        assertThat(foundUser.getName()).isEqualTo("Bob Brown");
    }
}
