package my.com.heitech.health_app_raj.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PatientDTO {

    @NotNull(message = "Full name is required")
    private String fullname;

    @NotNull(message = "ID No is required")
    private String idno;

    // Optional field (no @NotNull needed since extra patient details can be empty initially)
    private String details;
}
