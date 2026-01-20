package com.grainger.dc.housekeepingaudit.service;

import com.grainger.dc.housekeepingaudit.dto.request.CreateUserRequest;
import com.grainger.dc.housekeepingaudit.dto.request.UpdateUserRequest;
import com.grainger.dc.housekeepingaudit.dto.response.UserResponse;
import com.grainger.dc.housekeepingaudit.entity.User;
import com.grainger.dc.housekeepingaudit.entity.Zone;
import com.grainger.dc.housekeepingaudit.enums.Role;
import com.grainger.dc.housekeepingaudit.repository.UserRepository;
import com.grainger.dc.housekeepingaudit.repository.ZoneRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ZoneRepository zoneRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private Zone testZone;

    @BeforeEach
    void setUp() {
        testZone = new Zone();
        testZone.setId(1L);
        testZone.setName("Zone A");
        testZone.setActive(true);

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("encodedPassword");
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setEmail("test@grainger.com");
        testUser.setRole(Role.SUPERVISOR);
        testUser.setActive(true);
    }

    @Nested
    @DisplayName("Create User Tests")
    class CreateUserTests {

        @Test
        @DisplayName("Should create user successfully")
        void createUser_ValidRequest_ShouldSucceed() {
            // Arrange
            CreateUserRequest request = new CreateUserRequest(
                    "newuser1", "password123", "New", "User",
                    "new@grainger.com", "SUPERVISOR", null
            );

            when(userRepository.existsByUsername("newuser1")).thenReturn(false);
            when(userRepository.existsByEmail("new@grainger.com")).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                user.setId(2L);
                return user;
            });

            // Act
            UserResponse response = userService.createUser(request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getUsername()).isEqualTo("newuser1");
            assertThat(response.getRole()).isEqualTo("SUPERVISOR");
            verify(passwordEncoder).encode("password123");
        }

        @Test
        @DisplayName("Should create user with default zone")
        void createUser_WithDefaultZone_ShouldSucceed() {
            // Arrange
            CreateUserRequest request = new CreateUserRequest(
                    "newuser1", "password123", "New", "User",
                    "new@grainger.com", "SUPERVISOR", 1L
            );

            when(userRepository.existsByUsername("newuser1")).thenReturn(false);
            when(userRepository.existsByEmail("new@grainger.com")).thenReturn(false);
            when(zoneRepository.findById(1L)).thenReturn(Optional.of(testZone));
            when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                user.setId(2L);
                return user;
            });

            // Act
            UserResponse response = userService.createUser(request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getDefaultZoneId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Should reject duplicate username")
        void createUser_DuplicateUsername_ShouldThrowException() {
            // Arrange
            CreateUserRequest request = new CreateUserRequest(
                    "testuser", "password123", "Test", "User",
                    "new@grainger.com", "SUPERVISOR", null
            );

            when(userRepository.existsByUsername("testuser")).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> userService.createUser(request))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Username already exists");
        }

        @Test
        @DisplayName("Should reject duplicate email")
        void createUser_DuplicateEmail_ShouldThrowException() {
            // Arrange
            CreateUserRequest request = new CreateUserRequest(
                    "newuser1", "password123", "Test", "User",
                    "test@grainger.com", "SUPERVISOR", null
            );

            when(userRepository.existsByUsername("newuser1")).thenReturn(false);
            when(userRepository.existsByEmail("test@grainger.com")).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> userService.createUser(request))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Email already exists");
        }
    }

    @Nested
    @DisplayName("Get User Tests")
    class GetUserTests {

        @Test
        @DisplayName("Should return user by ID")
        void getUserById_ExistingId_ShouldReturnUser() {
            // Arrange
            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

            // Act
            UserResponse response = userService.getUserById(1L);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getId()).isEqualTo(1L);
            assertThat(response.getUsername()).isEqualTo("testuser");
        }

        @Test
        @DisplayName("Should throw exception for non-existent user ID")
        void getUserById_NonExistentId_ShouldThrowException() {
            // Arrange
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> userService.getUserById(999L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("User not found");
        }

        @Test
        @DisplayName("Should return user by username")
        void getUserByUsername_ExistingUsername_ShouldReturnUser() {
            // Arrange
            when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

            // Act
            UserResponse response = userService.getUserByUsername("testuser");

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getUsername()).isEqualTo("testuser");
        }

        @Test
        @DisplayName("Should return all users")
        void getAllUsers_ShouldReturnAllUsers() {
            // Arrange
            User user2 = new User();
            user2.setId(2L);
            user2.setUsername("user2");
            user2.setFirstName("User");
            user2.setLastName("Two");
            user2.setEmail("user2@grainger.com");
            user2.setRole(Role.MANAGER);
            user2.setActive(true);

            when(userRepository.findAll()).thenReturn(Arrays.asList(testUser, user2));

            // Act
            List<UserResponse> responses = userService.getAllUsers();

            // Assert
            assertThat(responses).hasSize(2);
        }
    }

    @Nested
    @DisplayName("Update User Tests")
    class UpdateUserTests {

        @Test
        @DisplayName("Should update user password")
        void updateUser_NewPassword_ShouldEncodeAndSave() {
            // Arrange
            UpdateUserRequest request = new UpdateUserRequest();
            request.setPassword("newpassword123");

            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
            when(passwordEncoder.encode("newpassword123")).thenReturn("newEncodedPassword");
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // Act
            UserResponse response = userService.updateUser(1L, request);

            // Assert
            verify(passwordEncoder).encode("newpassword123");
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Should update user role")
        void updateUser_NewRole_ShouldUpdate() {
            // Arrange
            UpdateUserRequest request = new UpdateUserRequest();
            request.setRole("MANAGER");

            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                return user;
            });

            // Act
            UserResponse response = userService.updateUser(1L, request);

            // Assert
            assertThat(response.getRole()).isEqualTo("MANAGER");
        }

        @Test
        @DisplayName("Should reject email taken by another user")
        void updateUser_EmailTakenByOther_ShouldThrowException() {
            // Arrange
            UpdateUserRequest request = new UpdateUserRequest();
            request.setEmail("taken@grainger.com");

            User otherUser = new User();
            otherUser.setId(2L);
            otherUser.setEmail("taken@grainger.com");

            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
            when(userRepository.findByEmail("taken@grainger.com")).thenReturn(Optional.of(otherUser));

            // Act & Assert
            assertThatThrownBy(() -> userService.updateUser(1L, request))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Email already exists");
        }
    }

    @Nested
    @DisplayName("Deactivate User Tests")
    class DeactivateUserTests {

        @Test
        @DisplayName("Should deactivate user")
        void deactivateUser_ExistingUser_ShouldDeactivate() {
            // Arrange
            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // Act
            userService.deactivateUser(1L);

            // Assert
            verify(userRepository).save(argThat(user -> !user.isActive()));
        }

        @Test
        @DisplayName("Should throw exception when deactivating non-existent user")
        void deactivateUser_NonExistentUser_ShouldThrowException() {
            // Arrange
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> userService.deactivateUser(999L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("User not found");
        }
    }

    @Nested
    @DisplayName("Set Default Zone Tests")
    class SetDefaultZoneTests {

        @Test
        @DisplayName("Should set default zone for user")
        void setDefaultZone_ValidIds_ShouldSucceed() {
            // Arrange
            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
            when(zoneRepository.findById(1L)).thenReturn(Optional.of(testZone));
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                return user;
            });

            // Act
            UserResponse response = userService.setDefaultZone(1L, 1L);

            // Assert
            assertThat(response.getDefaultZoneId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Should throw exception for non-existent zone")
        void setDefaultZone_NonExistentZone_ShouldThrowException() {
            // Arrange
            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
            when(zoneRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> userService.setDefaultZone(1L, 999L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Zone not found");
        }
    }
}
