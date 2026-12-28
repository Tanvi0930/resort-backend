package com.resorthub.controller;

import com.resorthub.model.User;
import com.resorthub.repository.UserRepository;
import com.resorthub.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        System.out.println("--> Received login request for: " + loginRequest.get("emailOrPhone"));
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
        response.put("role", user.getRole() != null ? user.getRole() : "1");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> registerRequest) {
        System.out.println("--> Received registration request for: " + registerRequest.get("emailOrPhone"));
        String emailOrPhone = registerRequest.get("emailOrPhone");
        String name = registerRequest.get("name");
        String email = registerRequest.get("email");
        String role = registerRequest.getOrDefault("role", "1");
        String status = registerRequest.getOrDefault("status", "Active");
        String joinDate = registerRequest.get("joinDate");
        if (joinDate == null || joinDate.isEmpty()) {
            java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy");
            joinDate = java.time.LocalDate.now().format(dtf);
        }

        if (emailOrPhone == null || name == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Missing fields"));
        }

        if (userRepository.findByEmailOrPhone(emailOrPhone).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "User already exists"));
        }

        // Password is not used — OTP is the authentication factor. Storing empty placeholder.
        User newUser = new User(emailOrPhone, "", name, email, role, status, joinDate);
        newUser.setGender(registerRequest.get("gender"));
        userRepository.save(newUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "User registered successfully"));
    }

    @PutMapping("/profile/edit")
    public ResponseEntity<?> editProfile(@RequestBody Map<String, String> editRequest) {
        String userIdStr = editRequest.get("userId");
        String name = editRequest.get("name");
        String email = editRequest.get("email");
        String role = editRequest.get("role");
        String status = editRequest.get("status");

        if (userIdStr == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Missing userId"));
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
        if (name != null) user.setName(name);
        if (email != null) user.setEmail(email);
        if (role != null) user.setRole(role);
        if (status != null) user.setStatus(status);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Profile updated successfully"));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
    }

    /**
     * Called after successful OTP verification to fetch user session data.
     * No password required — OTP acts as the authentication factor.
     */
    @PostMapping("/login-by-phone")
    public ResponseEntity<?> loginByPhone(@RequestBody Map<String, String> request) {
        String phone = request.get("phone");
        if (phone == null || phone.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Phone number is required"));
        }
        System.out.println("--> [login-by-phone] querying phone: '" + phone + "'");
        System.out.println("--> [login-by-phone] all users: " + userRepository.findAll().stream().map(u -> u.getEmailOrPhone()).toList());
        Optional<User> userOpt = userRepository.findByEmailOrPhone(phone);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }
        User user = userOpt.get();
        String role = user.getRole() != null ? user.getRole() : "1";
        String token = jwtUtil.generateToken(user.getId(), phone, role);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Login successful");
        response.put("userId", user.getId());
        response.put("name", user.getName());
        response.put("email", user.getEmail() != null ? user.getEmail() : "Not Provided");
        response.put("role", role);
        response.put("token", token);
        return ResponseEntity.ok(response);
    }
}
