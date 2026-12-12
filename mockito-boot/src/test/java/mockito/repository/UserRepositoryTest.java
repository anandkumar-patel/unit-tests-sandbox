package mockito.repository;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;


import mockito.entity.User;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    public void testFindById() {
        User user = User.builder()
                .name("John").email("john.doe@example.com")
                .build();

        userRepository.save(user);

        Optional<User> retrievedUser = userRepository.findById(user.getId());

        assertTrue(retrievedUser.isPresent());
        assertNotNull(retrievedUser.get().getId());
        assertEquals(user.getId(), retrievedUser.get().getId());
        assertEquals(user.getName(), retrievedUser.get().getName());
        assertEquals(user.getEmail(), retrievedUser.get().getEmail());
    }

    // Add more test methods for other repository methods
}
