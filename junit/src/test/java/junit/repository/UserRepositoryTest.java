package junit.repository;

import junit.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.Rollback;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    UserRepository userRepository;

    @Test
    @DisplayName("Test-1 : save employee test")
    @Order(1)
    @Rollback(value = false)
    void testSaveUser() {
        User user = new User(1L,"anand", "anand@gmail.com");
        User savedUser = userRepository.save(user);

        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getName()).isEqualTo("anand");
    }

    @Test
    void testFindByEmail() {
        User user = new User(1L,"anand", "anand@gmail.com");
        userRepository.save(user);

        Optional<User> foundUser = userRepository.findByEmail("anand@gmail.com");
        assertThat(foundUser).isNotNull();
        assertThat(foundUser.getName()).isEqualTo("anand");
    }
}
