package com.grainger.dc.housekeepingaudit.service;

import com.grainger.dc.housekeepingaudit.dto.request.CreateUserRequest;
import com.grainger.dc.housekeepingaudit.dto.request.UpdateUserRequest;
import com.grainger.dc.housekeepingaudit.dto.response.UserResponse;
import com.grainger.dc.housekeepingaudit.entity.User;
import com.grainger.dc.housekeepingaudit.entity.Zone;
import com.grainger.dc.housekeepingaudit.enums.Role;
import com.grainger.dc.housekeepingaudit.repository.UserRepository;
import com.grainger.dc.housekeepingaudit.repository.ZoneRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final ZoneRepository zoneRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, ZoneRepository zoneRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.zoneRepository = zoneRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ====== GET ALL USERS ======
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== GET USER BY ID ======
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return mapToResponse(user);
    }

    // ====== GET USER BY USERNAME ======
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));
        return mapToResponse(user);
    }

    // ====== CREATE USER ======
    public UserResponse createUser(CreateUserRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists: " + request.getUsername());
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists: " + request.getEmail());
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setRole(Role.valueOf(request.getRole().toUpperCase()));
        user.setActive(true);

        // Set default zone if provided
        if (request.getDefaultZoneId() != null) {
            Zone zone = zoneRepository.findById(request.getDefaultZoneId())
                    .orElseThrow(() -> new RuntimeException("Zone not found with id: " + request.getDefaultZoneId()));
            user.setDefaultZone(zone);
        }

        User savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    // ====== UPDATE USER ======
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }

        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }

        if (request.getEmail() != null) {
            // Check if email is taken by another user
            userRepository.findByEmail(request.getEmail())
                    .ifPresent(existingUser -> {
                        if (!existingUser.getId().equals(id)) {
                            throw new RuntimeException("Email already exists: " + request.getEmail());
                        }
                    });
            user.setEmail(request.getEmail());
        }

        if (request.getRole() != null) {
            user.setRole(Role.valueOf(request.getRole().toUpperCase()));
        }

        if (request.getDefaultZoneId() != null) {
            Zone zone = zoneRepository.findById(request.getDefaultZoneId())
                    .orElseThrow(() -> new RuntimeException("Zone not found with id: " + request.getDefaultZoneId()));
            user.setDefaultZone(zone);
        }

        if (request.getIsActive() != null) {
            user.setActive(request.getIsActive());
        }

        User savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    // ====== SET DEFAULT ZONE ======
    public UserResponse setDefaultZone(Long userId, Long zoneId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        Zone zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new RuntimeException("Zone not found with id: " + zoneId));

        user.setDefaultZone(zone);
        User savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    // ====== DEACTIVATE USER ======
    public void deactivateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        user.setActive(false);
        userRepository.save(user);
    }

    // ====== GET USER ENTITY (for internal use) ======
    public User getUserEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    public User getUserEntityByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));
    }

    // ====== MAP TO RESPONSE ======
    private UserResponse mapToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole().name());
        response.setActive(user.isActive());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());

        if (user.getDefaultZone() != null) {
            response.setDefaultZoneId(user.getDefaultZone().getId());
            response.setDefaultZoneName(user.getDefaultZone().getName());
        }

        return response;
    }
}