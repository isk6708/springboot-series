package my.com.heitech.health_app_raj.dto;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
public class PatientAdminDTO {

    private Long id;
    @NotNull(message = "Full name is required")
    private String fullname;
    @NotNull(message = "ID No is required")
    private String idno;
    private String details;
    private String deceased;
}
