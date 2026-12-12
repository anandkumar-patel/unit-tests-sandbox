package mockito.service;

import java.util.List;
import java.util.Optional;

import ch.qos.logback.core.joran.spi.NoAutoStart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mockito.entity.User;
import mockito.repository.UserRepository;

@Service
public class UserService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	public Optional<User> getUserById(Long id) {
		return userRepository.findById(id);
	}

	public Optional<User> getUserByEmail(String email) {
		return userRepository.findByEmail(email);
	}

	public User createUser(User user) {
		return userRepository.save(user);
	}

	public User updateUser(Long id, User userDetails) {
		Optional<User> user = userRepository.findById(id);
		if (user.isPresent()) {
			User existingUser = user.get();
			existingUser.setName(userDetails.getName());
			existingUser.setEmail(userDetails.getEmail());
			return userRepository.save(existingUser);
		}
		return null;
	}

	public User updateEmail(Long id, String email) {
		Optional<User> user = userRepository.findById(id);
		if (user.isPresent()) {
			User existingUser = user.get();
			existingUser.setEmail(email);
			return userRepository.save(existingUser);
		}
		return null;
	}

	public void deleteUser(Long id) {
		userRepository.deleteById(id);
	}
}
