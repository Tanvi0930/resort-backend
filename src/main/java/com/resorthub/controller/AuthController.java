package com.resorthub.controller;

import com.resorthub.model.User;
import com.resorthub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        String emailOrPhone = loginRequest.get("emailOrPhone");
        String password = loginRequest.get("password");

        if (emailOrPhone == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Missing credentials"));
        }

        Optional<User> userOpt = userRepository.findByEmailOrPhone(emailOrPhone);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        User user = userOpt.get();
        if (!user.getPassword().equals(password)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid password"));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Login successful");
        response.put("userId", user.getId());
        response.put("name", user.getName());
        response.put("email", user.getEmail() != null ? user.getEmail() : "Not Provided");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> registerRequest) {
        String emailOrPhone = registerRequest.get("emailOrPhone");
        String password = registerRequest.get("password");
        String name = registerRequest.get("name");
        String email = registerRequest.get("email");

        if (emailOrPhone == null || password == null || name == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Missing fields"));
        }

        if (userRepository.findByEmailOrPhone(emailOrPhone).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "User already exists"));
        }

        User newUser = new User(emailOrPhone, password, name, email);
        userRepository.save(newUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "User registered successfully"));
    }

    @PutMapping("/profile/edit")
    public ResponseEntity<?> editProfile(@RequestBody Map<String, String> editRequest) {
        String userIdStr = editRequest.get("userId");
        String name = editRequest.get("name");
        String email = editRequest.get("email");

        if (userIdStr == null || name == null || email == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Missing fields"));
        }

        Long userId;
        try {
            userId = Long.parseLong(userIdStr);
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid user ID"));
        }

        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        User user = userOpt.get();
        user.setName(name);
        user.setEmail(email);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Profile updated successfully"));
    }
}
