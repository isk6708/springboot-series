package my.com.heitech.health_app_raj.controller;


import lombok.AllArgsConstructor;
import my.com.heitech.health_app_raj.dto.UserDTO;
import org.modelmapper.ModelMapper; 
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import my.com.heitech.health_app_raj.util.JwtUtil;
import my.com.heitech.health_app_raj.service.LoginService;

import my.com.heitech.health_app_raj.entity.*;

@RestController
@AllArgsConstructor
@RequestMapping("api/v1")
public class LoginController {

    private final JwtUtil jwtTokenUtil;
    private final LoginService loginService;
    private final ModelMapper mapper; // 1. Added missing ModelMapper field injection

    /**
     * Public authentication endpoint to log in user profiles.
     * Accessible via: POST http://localhost:8005/api/v1/login
     */
    @PostMapping("/login")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> authenticate(@Valid @RequestBody LoginRequest req) throws Exception {
        User user;

        try {
            // 1. Verify credentials via your LoginService
            user = loginService.authenticate(req.getEmail(), req.getPassword());
        } catch (BadCredentialsException e) {
            // Return 401 Unauthorized cleanly for bad credentials
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Error: Incorrect username or password");
        }

        var userDetails = loginService.loadUserByUsername(user.getEmail());

        // 2. Generate the signed token string
        String jwt = jwtTokenUtil.generateToken(userDetails);

        // 3. Map the authenticated entity profile safely to your clean DTO format
        UserDTO userDto = mapper.map(user, UserDTO.class);

        // 4. Pass all three values into the constructor signature flawlessly
        return ResponseEntity.ok(new LoginResponse(jwt, "Bearer", userDto));
    }
}
