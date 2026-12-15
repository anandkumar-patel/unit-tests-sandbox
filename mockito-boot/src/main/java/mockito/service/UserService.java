package mockito.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mockito.entity.User;
import mockito.exceptions.EmailAlreadyExistsException;
import mockito.exceptions.InvalidUserException;
import mockito.exceptions.UserNotFoundException;
import mockito.model.UserRequest;
import mockito.model.UserResponse;
import mockito.repository.UserRepository;

@Service
public class UserService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public List<UserResponse> getAllUsers() {
		return userRepository.findAll().stream()
				.map(this::toResponse)
				.toList();
	}

	public Page<UserResponse> getAllUsers(int pageNo, int pageSize) {
		Pageable pageable = PageRequest.of(pageNo, pageSize);
		return userRepository.findAll(pageable).map(this::toResponse);
	}

	public UserResponse getUserById(Long id) {
		return userRepository.findById(id)
				.map(this::toResponse)
				.orElseThrow(() -> new UserNotFoundException("User not found"));
	}

	public UserResponse getUserByEmail(String email) {
		return userRepository.findByEmail(email)
				.map(this::toResponse)
				.orElseThrow(() -> new UserNotFoundException("User not found"));
	}

	public UserResponse createUser(UserRequest request) {
		validateRequest(request);
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new EmailAlreadyExistsException("Email already exists");
		}
		User saved = userRepository.save(toEntity(request));
		return toResponse(saved);
	}

	@Transactional
	public UserResponse updateUser(Long id, UserRequest request) {
		validateRequest(request);
		User existingUser = findUserOrThrow(id);
		assertEmailAvailable(request.getEmail(), existingUser);
		existingUser.setName(request.getName());
		existingUser.setEmail(request.getEmail());
		return toResponse(userRepository.save(existingUser));
	}

	public UserResponse updateEmail(Long id, String email) {
		if (email == null || email.isBlank()) {
			throw new InvalidUserException("Name and email are required");
		}
		User existingUser = findUserOrThrow(id);
		assertEmailAvailable(email, existingUser);
		existingUser.setEmail(email);
		return toResponse(userRepository.save(existingUser));
	}

	public void deleteUser(Long id) {
		User user = findUserOrThrow(id);
		userRepository.delete(user);
	}

	private User findUserOrThrow(Long id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("User not found"));
	}

	private void assertEmailAvailable(String email, User existingUser) {
		if (!email.equals(existingUser.getEmail()) && userRepository.existsByEmail(email)) {
			throw new EmailAlreadyExistsException("Email already exists");
		}
	}

	private void validateRequest(UserRequest request) {
		if (request == null
				|| request.getName() == null || request.getName().isBlank()
				|| request.getEmail() == null || request.getEmail().isBlank()) {
			throw new InvalidUserException("Name and email are required");
		}
	}

	private User toEntity(UserRequest request) {
		return User.builder()
				.name(request.getName())
				.email(request.getEmail())
				.build();
	}

	private UserResponse toResponse(User user) {
		return UserResponse.builder()
				.id(user.getId())
				.name(user.getName())
				.email(user.getEmail())
				.build();
	}
}
