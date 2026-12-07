package my.com.heitech.health_app_raj.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserAdminDTO {

    @NotNull(message = "User ID is required")
    private Long id;

    @NotNull(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotNull(message = "Full name is required")
    private String fullname;
}
