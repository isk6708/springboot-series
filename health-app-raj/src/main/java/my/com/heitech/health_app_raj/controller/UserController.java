package my.com.heitech.health_app_raj.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import my.com.heitech.health_app_raj.dto.UserAdminDTO;
import my.com.heitech.health_app_raj.dto.UserDTO;
import my.com.heitech.health_app_raj.entity.User;
import my.com.heitech.health_app_raj.service.UserService;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ModelMapper modelMapper;

    // 1. Admin endpoint: Get all users WITH database 'id'
    @GetMapping("/api/admin/users")
    public ResponseEntity<List<UserAdminDTO>> getAllUsersForAdmin() {
        List<UserAdminDTO> users = userService.getAllUsers()
                .stream()
                .map(user -> modelMapper.map(user, UserAdminDTO.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    // 2. Create a new user (UserDTO -> User -> UserDTO)
    @PostMapping("/api/users")
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody UserDTO userDTO) {
        User userRequest = modelMapper.map(userDTO, User.class);
        User savedUser = userService.createUser(userRequest);
        UserDTO responseDTO = modelMapper.map(savedUser, UserDTO.class);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    @PostMapping("/api/auth/register")
    public ResponseEntity<UserDTO> registerUser(@Valid @RequestBody UserDTO registerDTO) {
        User userRequest = modelMapper.map(registerDTO, User.class);
        User savedUser = userService.createUser(userRequest);
        UserDTO responseDTO = modelMapper.map(savedUser, UserDTO.class);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    // 3. Get all users (without 'id')
    @GetMapping("/api/users")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers()
                .stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    // 4. Get user by ID
    @GetMapping("/api/users/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(modelMapper.map(user, UserDTO.class));
    }

    // 5. Get user by email
    @GetMapping("/api/users/email/{email}")
    public ResponseEntity<UserDTO> getUserByEmail(@PathVariable String email) {
        User user = userService.getUserByEmail(email);
        return ResponseEntity.ok(modelMapper.map(user, UserDTO.class));
    }

    // 6. Search users by name
    @GetMapping("/api/users/search")
    public ResponseEntity<List<UserDTO>> searchUsers(@RequestParam String name) {
        List<UserDTO> results = userService.searchUsersByName(name)
                .stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    // 7. Update user
    @PutMapping("/api/users/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id,
                                              @Valid @RequestBody UserDTO userDTO) {
        User userRequest = modelMapper.map(userDTO, User.class);
        User updatedUser = userService.updateUser(id, userRequest);
        return ResponseEntity.ok(modelMapper.map(updatedUser, UserDTO.class));
    }

    // 8. Delete user
    @DeleteMapping("/api/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
