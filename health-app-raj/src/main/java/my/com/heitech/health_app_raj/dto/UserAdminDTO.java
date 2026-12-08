package my.com.heitech.health_app_raj.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserAdminDTO extends UserDTO {

    @NotNull(message = "User ID is required")
    private Long id;
}
