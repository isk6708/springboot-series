package my.com.heitech.health_app_raj.mcp;

import lombok.RequiredArgsConstructor;
import my.com.heitech.health_app_raj.entity.User;
import my.com.heitech.health_app_raj.service.UserService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserMcpTools {

    private final UserService userService;

    @Tool(description = "Get a list of all system users")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @Tool(description = "Find a specific system user by their database ID")
    public User getUserById(
            @ToolParam(description = "The numeric database ID of the user") Long id) {
        return userService.getUserById(id);
    }

    @Tool(description = "Find a specific system user by their email address")
    public User getUserByEmail(
            @ToolParam(description = "The email address of the user") String email) {
        return userService.getUserByEmail(email);
    }

    @Tool(description = "Search system users by full or partial name")
    public List<User> searchUsersByName(
            @ToolParam(description = "Full or partial name of the user") String fullname) {
        return userService.searchUsersByName(fullname);
    }

    @Tool(description = "Create a new system user with email and fullname")
    public User createUser(
            @ToolParam(description = "Unique email address of the user") String email,
            @ToolParam(description = "Full name of the user") String fullname) {
        User user = new User();
        user.setEmail(email);
        user.setFullname(fullname);
        return userService.createUser(user);
    }

    @Tool(description = "Update an existing user's email and fullname by ID")
    public User updateUser(
            @ToolParam(description = "The numeric database ID of the user to update") Long id,
            @ToolParam(description = "Updated email address") String email,
            @ToolParam(description = "Updated full name") String fullname) {
        User updated = new User();
        updated.setId(id);
        updated.setEmail(email);
        updated.setFullname(fullname);
        return userService.updateUser(id, updated);
    }

    @Tool(description = "Delete a system user by their database ID")
    public String deleteUser(
            @ToolParam(description = "The numeric database ID of the user to delete") Long id) {
        userService.deleteUser(id);
        return "User with ID " + id + " has been deleted.";
    }
}