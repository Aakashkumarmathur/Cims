package com.IssueCampus.Cims.security;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.IssueCampus.Cims.entities.Role;
import com.IssueCampus.Cims.entities.User;
import com.IssueCampus.Cims.enums.RoleType;
import com.IssueCampus.Cims.repositories.RoleRopository;
import com.IssueCampus.Cims.services.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final RoleRopository roleRepository;

    public record LoginRequest(String email, String password) {}
    public record AuthResponse(String token) {}

    public record RegisterRequest(String name, String email, String password, String phone, RoleType roleType) {}

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> authenticate(@RequestBody LoginRequest request) {
        // 1. Authenticate the user (Checks password against BCrypt hash)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        // 2. Fetch the user and generate a token
        User user = userService.getUserByEmail(request.email());
        String jwtToken = jwtService.generateToken(new CustomUserDetails(user));
        
        return ResponseEntity.ok(new AuthResponse(jwtToken));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        
        Role userRole = roleRepository.findByName(request.roleType())
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setName(request.roleType());
                    return roleRepository.save(newRole); // Saves the transient role!
                });
                
        // Build the new User entity
        User newUser = User.builder()
                .name(request.name())
                .email(request.email())
                // CRITICAL: Hash the password before saving!
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .role(userRole)
                .isActive(true)
                .build();

        // Save the user to the database
        User savedUser = userService.createUser(newUser);

        // Instantly generate a token so the user is logged in right after registering
        String jwtToken = jwtService.generateToken(new CustomUserDetails(savedUser));
        
        return new ResponseEntity<>(new AuthResponse(jwtToken), HttpStatus.CREATED);
    }
}
