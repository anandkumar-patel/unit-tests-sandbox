package junit.support;

import junit.entity.User;
import junit.repository.UserRepository;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public final class InMemoryUserRepository {

	private final Map<Long, User> users = new LinkedHashMap<>();
	private final AtomicLong nextId = new AtomicLong(1);
	private final UserRepository repository = (UserRepository) Proxy.newProxyInstance(
			UserRepository.class.getClassLoader(),
			new Class<?>[]{UserRepository.class},
			(proxy, method, args) -> switch (method.getName()) {
				case "findAll" -> findAll(args);
				case "findById" -> Optional.ofNullable(users.get((Long) args[0]));
				case "findByEmail" -> findByEmail((String) args[0]);
				case "existsByEmail" -> users.values().stream()
						.anyMatch(user -> user.getEmail().equals(args[0]));
				case "save" -> save((User) args[0]);
				case "delete" -> {
					delete((User) args[0]);
					yield null;
				}
				case "toString" -> "InMemoryUserRepository";
				case "hashCode" -> System.identityHashCode(proxy);
				case "equals" -> proxy == args[0];
				default -> throw new UnsupportedOperationException(
						"Repository method is not supported by this test double: " + method.getName());
			});

	public UserRepository repository() {
		return repository;
	}

	private Object findAll(Object[] args) {
		List<User> allUsers = new ArrayList<>(users.values());
		if (args == null) {
			return allUsers;
		}

		Pageable pageable = (Pageable) args[0];
		int start = (int) Math.min(pageable.getOffset(), allUsers.size());
		int end = Math.min(start + pageable.getPageSize(), allUsers.size());
		return new PageImpl<>(allUsers.subList(start, end), pageable, allUsers.size());
	}

	private Optional<User> findByEmail(String email) {
		return users.values().stream()
				.filter(user -> user.getEmail().equals(email))
				.findFirst();
	}

	private User save(User user) {
		if (user.getId() == null) {
			user.setId(nextId.getAndIncrement());
		}
		users.put(user.getId(), user);
		return user;
	}

	private void delete(User user) {
		users.remove(user.getId());
	}
}
