package mockito.repository;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import mockito.entity.User;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Test
    public void testFindById() {
        User user = new User("John", "john.doe@example.com");
        entityManager.persistAndFlush(user);

        Optional<User> retrievedUser = userRepository.findById(user.getId());

        assertTrue(retrievedUser.isPresent());
        assertNotNull(retrievedUser.get().getId());
        assertEquals(user.getId(), retrievedUser.get().getId());
        assertEquals(user.getName(), retrievedUser.get().getName());
        assertEquals(user.getEmail(), retrievedUser.get().getEmail());
    }

    // Add more test methods for other repository methods
}
