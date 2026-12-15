package junit.repository;

import junit.entity.User;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class UserRepositoryTest {

	@Autowired
	private UserRepository userRepository;

	@Test
	void save_ValidUser_AssignsGeneratedId() {
		User saved = userRepository.save(user("Anand", "anand@gmail.com"));

		assertNotNull(saved.getId());
		assertEquals("Anand", saved.getName());
		assertEquals("anand@gmail.com", saved.getEmail());
	}

	@Test
	void findAll_UsersExist_ReturnsAllUsers() {
		userRepository.save(user("Anand", "anand@gmail.com"));
		userRepository.save(user("Surya", "surya@hotmail.com"));

		assertEquals(2, userRepository.findAll().size());
	}

	@Test
	void findById_UserExists_ReturnsUser() {
		User saved = userRepository.save(user("Anand", "anand@gmail.com"));

		Optional<User> result = userRepository.findById(saved.getId());

		assertTrue(result.isPresent());
		assertEquals("Anand", result.get().getName());
	}

	@Test
	void findByEmail_UserExists_ReturnsUser() {
		userRepository.save(user("Anand", "anand@gmail.com"));

		Optional<User> result = userRepository.findByEmail("anand@gmail.com");

		assertTrue(result.isPresent());
		assertEquals("Anand", result.get().getName());
	}

	@Test
	void findByEmail_UserDoesNotExist_ReturnsEmptyOptional() {
		assertFalse(userRepository.findByEmail("missing@example.com").isPresent());
	}

	@Test
	void existsByEmail_UserExists_ReturnsTrue() {
		userRepository.save(user("Anand", "anand@gmail.com"));

		assertTrue(userRepository.existsByEmail("anand@gmail.com"));
	}

	@Test
	void delete_UserExists_RemovesUser() {
		User saved = userRepository.save(user("Anand", "anand@gmail.com"));

		userRepository.delete(saved);

		assertFalse(userRepository.findById(saved.getId()).isPresent());
	}

	private static User user(String name, String email) {
		return User.builder().name(name).email(email).build();
	}
}
