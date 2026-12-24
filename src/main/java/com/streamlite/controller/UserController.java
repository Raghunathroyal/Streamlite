
package com.streamlite.controller;

import java.util.Map;

import jakarta.servlet.http.HttpSession;

import com.streamlite.dto.LoginRequest;
import com.streamlite.entity.User;
import com.streamlite.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // USER REGISTRATION
    @PostMapping("/register")
    public Map<String, String> registerUser(@RequestBody User user) {

        userService.saveUser(user);

        return Map.of(
                "message",
                "User registered successfully"
        );
    }

    // USER LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpSession session) {

        User user = userService.login(
                request.getEmail(),
                request.getPassword()
        ).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password"));
        }

        // Store the authenticated user ID on the server
        session.setAttribute("userId", user.getId());

        return ResponseEntity.ok(
                Map.of(
                        "message", "Login successful",
                        "userId", user.getId(),
                        "fullName", user.getFullName(),
                        "email", user.getEmail()
                )
        );
    }

    // GET CURRENT LOGGED-IN USER
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpSession session) {

        Object userId = session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        return ResponseEntity.ok(
                Map.of("userId", userId)
        );
    }

    // USER LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                Map.of("message", "Logout successful")
        );
    }
}
