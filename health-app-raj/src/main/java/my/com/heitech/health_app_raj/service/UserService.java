package my.com.heitech.health_app_raj.service;

import lombok.RequiredArgsConstructor;
import my.com.heitech.health_app_raj.entity.User;
import my.com.heitech.health_app_raj.exception.DuplicateResourceException;
import my.com.heitech.health_app_raj.exception.NotFoundException;
import my.com.heitech.health_app_raj.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    // Create a new user (blocks duplicate email)
    public User createUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException("User with email " + user.getEmail() + " already exists.");
        }

        User userToSave = new User();
        userToSave.setEmail(user.getEmail());
        userToSave.setFullname(user.getFullname());
        // userToSave.setPassword(user.getPassword());
        userToSave.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(userToSave);
    }

    // Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get user by primary key ID
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + id));
    }

    // Get user by email
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found with email: " + email));
    }

    // Search users by name
    public List<User> searchUsersByName(String fullname) {
        return userRepository.findByFullnameContainingIgnoreCase(fullname);
    }

    // Update user (blocks changing email to one already used by another user)
    public User updateUser(Long id, User updatedDetails) {
        User existing = getUserById(id);

        if (!existing.getEmail().equalsIgnoreCase(updatedDetails.getEmail())
                && userRepository.existsByEmail(updatedDetails.getEmail())) {
            throw new DuplicateResourceException("Email " + updatedDetails.getEmail() + " is already taken by another user.");
        }

        existing.setEmail(updatedDetails.getEmail());
        existing.setFullname(updatedDetails.getFullname());
        existing.setPassword(passwordEncoder.encode(updatedDetails.getPassword()));
        return userRepository.save(existing);
    }

    // Delete user
    public void deleteUser(Long id) {
        User existing = getUserById(id);
        userRepository.delete(existing);
    }
}
