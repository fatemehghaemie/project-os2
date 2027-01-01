package todo.service;

import java.util.Optional;
import todo.model.BusinessRuleException;
import todo.model.PasswordHash;
import todo.model.User;
import todo.model.Username;
import todo.repository.UserRepository;

public class AuthService implements CurrentUser {
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private User loggedInUser;

    public AuthService(UserRepository users, PasswordHasher passwordHasher) {
        this.users = users;
        this.passwordHasher = passwordHasher;
    }

    public void requireGuest() {
        if (loggedInUser != null) {
            throw new BusinessRuleException("Please log out first.");
        }
    }

    @Override
    public User requireUser() {
        if (loggedInUser == null) {
            throw new BusinessRuleException("Please log in first.");
        }
        return loggedInUser;
    }

    public Optional<User> loggedInUser() {
        return Optional.ofNullable(loggedInUser);
    }

    public User register(String rawUsername, String password) {
        requireGuest();
        Username username = new Username(rawUsername);
        requireValidPassword(password);
        if (users.findByUsername(username).isPresent()) {
            throw new BusinessRuleException("This username is already taken.");
        }
        PasswordHash hash = passwordHasher.hash(password);
        User user = new User(users.nextId(), username, hash);
        users.save(user);
        return user;
    }

    public User login(String rawUsername, String password) {
        requireGuest();
        User user = users.findByUsername(new Username(rawUsername))
                .filter(found -> passwordHasher.matches(password, found.passwordHash()))
                .orElseThrow(() -> new BusinessRuleException("Incorrect username or password."));
        loggedInUser = user;
        return user;
    }

    public void logout() {
        requireUser();
        loggedInUser = null;
    }

    private void requireValidPassword(String password) {
        if (password.isEmpty()) {
            throw new BusinessRuleException("Password is required.");
        }
        if (password.codePointCount(0, password.length()) < MIN_PASSWORD_LENGTH) {
            throw new BusinessRuleException("Password must have at least 8 characters.");
        }
    }
}
