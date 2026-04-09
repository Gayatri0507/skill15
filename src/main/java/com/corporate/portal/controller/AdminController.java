package com.corporate.portal.controller;

import com.corporate.portal.entity.User;
import com.corporate.portal.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // POST /admin/add
    @PostMapping("/add")
    public ResponseEntity<Map<String, String>> addEmployee(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        String role = request.get("role");

        if (role == null || role.isEmpty()) {
            role = "EMPLOYEE";
        }

        if (username == null || password == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Username and password are required");
            return ResponseEntity.badRequest().body(error);
        }

        if (userRepository.findByUsername(username).isPresent()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Username already exists: " + username);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setRole(role.toUpperCase());
        userRepository.save(newUser);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Employee added successfully");
        response.put("username", username);
        response.put("role", role.toUpperCase());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // DELETE /admin/delete?username=john
    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, String>> deleteEmployee(@RequestParam String username) {
        Optional<User> user = userRepository.findByUsername(username);

        if (user.isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "User not found: " + username);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        userRepository.delete(user.get());

        Map<String, String> response = new HashMap<>();
        response.put("message", "Employee deleted successfully");
        response.put("username", username);

        return ResponseEntity.ok(response);
    }

    // GET /admin/employees
    @GetMapping("/employees")
    public ResponseEntity<Map<String, Object>> listEmployees() {
        List<User> users = userRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (User u : users) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", u.getId());
            map.put("username", u.getUsername());
            map.put("role", u.getRole());
            result.add(map);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("employees", result);
        response.put("total", result.size());

        return ResponseEntity.ok(response);
    }
}
