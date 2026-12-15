package junit.controller;

import junit.entity.User;
import junit.model.UserRequest;
import junit.model.UserResponse;
import junit.repository.UserRepository;
import junit.service.UserService;
import junit.support.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserControllerTest {

	private UserRepository userRepository;
	private UserController userController;

	@BeforeEach
	void setUp() {
		userRepository = new InMemoryUserRepository().repository();
		userController = new UserController(new UserService(userRepository));
	}

	@Test
	void getAllUsers_UsersExist_ReturnsUserList() {
		userRepository.save(user("Anand", "anand@gmail.com"));

		List<UserResponse> response = userController.getAllUsers();

		assertEquals(1, response.size());
		assertEquals("Anand", response.get(0).getName());
		assertEquals("anand@gmail.com", response.get(0).getEmail());
	}

	@Test
	void getAllUsers_NoUsers_ReturnsEmptyList() {
		assertEquals(List.of(), userController.getAllUsers());
	}

	@Test
	void getUserById_UserExists_ReturnsOkResponse() {
		User saved = userRepository.save(user("Anand", "anand@gmail.com"));

		ResponseEntity<UserResponse> response = userController.getUserById(saved.getId());

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals(saved.getId(), response.getBody().getId());
		assertEquals("Anand", response.getBody().getName());
	}

	@Test
	void getUserByEmail_UserExists_ReturnsOkResponse() {
		userRepository.save(user("Anand", "anand@gmail.com"));

		ResponseEntity<UserResponse> response = userController.getUserByEmail("anand@gmail.com");

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals("anand@gmail.com", response.getBody().getEmail());
	}

	@Test
	void createUser_ValidUser_ReturnsCreatedUser() {
		ResponseEntity<UserResponse> response = userController.createUser(
				request("Anand", "anand@gmail.com"));

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertNotNull(response.getBody());
		assertNotNull(response.getBody().getId());
		assertEquals("Anand", response.getBody().getName());
		assertEquals("anand@gmail.com", response.getBody().getEmail());
	}

	@Test
	void updateUser_ValidUser_ReturnsUpdatedUser() {
		User saved = userRepository.save(user("Anand", "anand@gmail.com"));

		ResponseEntity<UserResponse> response = userController.updateUser(
				saved.getId(), request("Anand Patel", "anand.patel@gmail.com"));

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals("Anand Patel", response.getBody().getName());
		assertEquals("anand.patel@gmail.com", response.getBody().getEmail());
	}

	@Test
	void updateEmail_ValidEmail_ReturnsUpdatedUser() {
		User saved = userRepository.save(user("Anand", "anand@mail.com"));

		ResponseEntity<UserResponse> response = userController.updateEmail(
				saved.getId(), request(null, "anand.new@gmail.com"));

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals("anand.new@gmail.com", response.getBody().getEmail());
	}

	@Test
	void deleteUser_UserExists_ReturnsNoContent() {
		User saved = userRepository.save(user("Anand", "anand@gmail.com"));

		ResponseEntity<Void> response = userController.deleteUser(saved.getId());

		assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
		assertNull(userRepository.findById(saved.getId()).orElse(null));
	}

	private static User user(String name, String email) {
		return User.builder().name(name).email(email).build();
	}

	private static UserRequest request(String name, String email) {
		return UserRequest.builder().name(name).email(email).build();
	}
}
