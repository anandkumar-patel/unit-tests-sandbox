package junit.service;

import junit.entity.User;
import junit.exceptions.EmailAlreadyExistsException;
import junit.exceptions.InvalidUserException;
import junit.exceptions.UserNotFoundException;
import junit.model.UserRequest;
import junit.model.UserResponse;
import junit.repository.UserRepository;
import junit.support.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserServiceTest {

	private UserRepository userRepository;
	private UserService userService;

	@BeforeEach
	void setUp() {
		userRepository = new InMemoryUserRepository().repository();
		userService = new UserService(userRepository);
	}

	@Test
	void getAllUsers_UsersExist_ReturnsUserList() {
		userRepository.save(user("Anand", "anand@gmail.com"));

		List<UserResponse> users = userService.getAllUsers();

		assertEquals(1, users.size());
		assertUser(users.get(0), "Anand", "anand@gmail.com");
	}

	@Test
	void getAllUsers_NoUsers_ReturnsEmptyList() {
		assertTrue(userService.getAllUsers().isEmpty());
	}

	@Test
	void getAllUsers_PageRequest_ReturnsMappedPage() {
		userRepository.save(user("Anand", "anand@gmail.com"));
		userRepository.save(user("Surya", "surya@hotmail.com"));

		var users = userService.getAllUsers(0, 1);

		assertEquals(2, users.getTotalElements());
		assertEquals(1, users.getContent().size());
		assertEquals("Anand", users.getContent().get(0).getName());
	}

	@Test
	void getUserById_UserExists_ReturnsUser() {
		User saved = userRepository.save(user("Anand", "anand@gmail.com"));

		UserResponse response = userService.getUserById(saved.getId());

		assertEquals(saved.getId(), response.getId());
		assertUser(response, "Anand", "anand@gmail.com");
	}

	@Test
	void getUserById_UserDoesNotExist_ThrowsUserNotFoundException() {
		assertThrows(UserNotFoundException.class, () -> userService.getUserById(99L));
	}

	@Test
	void getUserByEmail_UserExists_ReturnsUser() {
		userRepository.save(user("Anand", "anand@gmail.com"));

		UserResponse response = userService.getUserByEmail("anand@gmail.com");

		assertUser(response, "Anand", "anand@gmail.com");
	}

	@Test
	void getUserByEmail_UserDoesNotExist_ThrowsUserNotFoundException() {
		assertThrows(UserNotFoundException.class,
				() -> userService.getUserByEmail("missing@example.com"));
	}

	@Test
	void createUser_ValidUser_ReturnsCreatedUser() {
		UserResponse response = userService.createUser(request("Anand", "anand@gmail.com"));

		assertNotNull(response.getId());
		assertUser(response, "Anand", "anand@gmail.com");
		assertTrue(userRepository.existsByEmail("anand@gmail.com"));
	}

	@Test
	void createUser_EmailAlreadyExists_ThrowsEmailAlreadyExistsException() {
		userRepository.save(user("Anand", "anand@gmail.com"));

		assertThrows(EmailAlreadyExistsException.class,
				() -> userService.createUser(request("Another Anand", "anand@gmail.com")));
	}

	@Test
	void createUser_NullRequest_ThrowsInvalidUserException() {
		assertThrows(InvalidUserException.class, () -> userService.createUser(null));
	}

	@Test
	void createUser_BlankName_ThrowsInvalidUserException() {
		assertThrows(InvalidUserException.class,
				() -> userService.createUser(request(" ", "anand@gmail.com")));
	}

	@Test
	void updateUser_ValidUser_ReturnsUpdatedUser() {
		User saved = userRepository.save(user("Anand", "anand@gmail.com"));

		UserResponse response = userService.updateUser(
				saved.getId(), request("Anand Patel", "anand.patel@gmail.com"));

		assertEquals(saved.getId(), response.getId());
		assertUser(response, "Anand Patel", "anand.patel@gmail.com");
	}

	@Test
	void updateUser_SameEmail_ReturnsUpdatedUser() {
		User saved = userRepository.save(user("Anand", "anand@gmail.com"));

		UserResponse response = userService.updateUser(
				saved.getId(), request("Anand Patel", "anand@gmail.com"));

		assertUser(response, "Anand Patel", "anand@gmail.com");
	}

	@Test
	void updateUser_EmailBelongsToAnotherUser_ThrowsEmailAlreadyExistsException() {
		User anand = userRepository.save(user("Anand", "anand@gmail.com"));
		userRepository.save(user("Surya", "surya@hotmail.com"));

		assertThrows(EmailAlreadyExistsException.class,
				() -> userService.updateUser(anand.getId(), request("Anand", "surya@hotmail.com")));
	}

	@Test
	void updateUser_UserDoesNotExist_ThrowsUserNotFoundException() {
		assertThrows(UserNotFoundException.class,
				() -> userService.updateUser(99L, request("Anand", "anand@gmail.com")));
	}

	@Test
	void updateEmail_ValidEmail_ReturnsUpdatedUser() {
		User saved = userRepository.save(user("Anand", "anand@gmail.com"));

		UserResponse response = userService.updateEmail(saved.getId(), "anand.new@gmail.com");

		assertEquals(saved.getId(), response.getId());
		assertEquals("anand.new@gmail.com", response.getEmail());
	}

	@Test
	void updateEmail_BlankEmail_ThrowsInvalidUserException() {
		User saved = userRepository.save(user("Anand", "anand@gmail.com"));

		assertThrows(InvalidUserException.class, () -> userService.updateEmail(saved.getId(), " "));
	}

	@Test
	void updateEmail_EmailBelongsToAnotherUser_ThrowsEmailAlreadyExistsException() {
		User anand = userRepository.save(user("Anand", "anand@gmail.com"));
		userRepository.save(user("Surya", "surya@hotmail.com"));

		assertThrows(EmailAlreadyExistsException.class,
				() -> userService.updateEmail(anand.getId(), "surya@hotmail.com"));
	}

	@Test
	void deleteUser_UserExists_DeletesUser() {
		User saved = userRepository.save(user("Anand", "anand@gmail.com"));

		userService.deleteUser(saved.getId());

		assertFalse(userRepository.findById(saved.getId()).isPresent());
	}

	@Test
	void deleteUser_UserDoesNotExist_ThrowsUserNotFoundException() {
		assertThrows(UserNotFoundException.class, () -> userService.deleteUser(99L));
	}

	private static User user(String name, String email) {
		return User.builder().name(name).email(email).build();
	}

	private static UserRequest request(String name, String email) {
		return UserRequest.builder().name(name).email(email).build();
	}

	private static void assertUser(UserResponse user, String expectedName, String expectedEmail) {
		assertEquals(expectedName, user.getName());
		assertEquals(expectedEmail, user.getEmail());
	}
}
