package my.com.heitech.health_app_raj.entity;

import my.com.heitech.health_app_raj.dto.UserDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;


@Getter
@Setter
@AllArgsConstructor 
public class LoginResponse implements Serializable {

    private String token;

    private String type = "Bearer";
    
    private UserDTO user;
}
