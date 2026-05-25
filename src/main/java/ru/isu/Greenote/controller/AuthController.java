package ru.isu.Greenote.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import ru.isu.Greenote.dto.JwtResponseDto;
import ru.isu.Greenote.dto.UserAuthDto;
import ru.isu.Greenote.entity.User;
import ru.isu.Greenote.repository.UserRepository;
import ru.isu.Greenote.security.JwtService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody UserAuthDto dto) {
        String role = "ROLE_USER";

        if ("ROLE_ADMIN".equals(dto.getRole())) {
            role = "ROLE_ADMIN";
        }

        User user = User.builder()
                .login(dto.getLogin())
                .passwordHash(passwordEncoder.encode(dto.getPassword()))
                .email(dto.getEmail())
                .role(role)
                .build();

        userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body("Регистрация успешна");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserAuthDto dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getLogin(), dto.getPassword())
        );

        User user = userRepository.findByLogin(dto.getLogin())
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        String jwtToken = jwtService.generateToken(user, user.getId(), user.getRole());

        return ResponseEntity.ok(new JwtResponseDto(
                jwtToken,
                user.getId(),
                user.getLogin(),
                user.getEmail(),
                user.getRole()
        ));
    }
}