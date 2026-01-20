package com.grainger.dc.housekeepingaudit.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grainger.dc.housekeepingaudit.dto.request.CreateUserRequest;
import com.grainger.dc.housekeepingaudit.dto.request.CreateZoneRequest;
import com.grainger.dc.housekeepingaudit.dto.request.LoginRequest;
import com.grainger.dc.housekeepingaudit.entity.User;
import com.grainger.dc.housekeepingaudit.entity.Zone;
import com.grainger.dc.housekeepingaudit.enums.Role;
import com.grainger.dc.housekeepingaudit.repository.UserRepository;
import com.grainger.dc.housekeepingaudit.repository.ZoneRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.anyOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ZoneRepository zoneRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String managerToken;
    private String supervisorToken;
    private User adminUser;
    private User managerUser;
    private User supervisorUser;
    private Zone testZone;

    @BeforeEach
    void setUp() throws Exception {
        // Create test zone
        testZone = new Zone();
        testZone.setName("Zone A");
        testZone.setDescription("Test Zone");
        testZone.setActive(true);
        testZone = zoneRepository.save(testZone);

        // Create admin user
        adminUser = new User();
        adminUser.setUsername("admin01");
        adminUser.setPassword(passwordEncoder.encode("password123"));
        adminUser.setFirstName("Admin");
        adminUser.setLastName("User");
        adminUser.setEmail("admin@grainger.com");
        adminUser.setRole(Role.ADMIN);
        adminUser.setActive(true);
        adminUser = userRepository.save(adminUser);

        // Create manager user (username max 7 chars)
        managerUser = new User();
        managerUser.setUsername("mngr001");
        managerUser.setPassword(passwordEncoder.encode("password123"));
        managerUser.setFirstName("Manager");
        managerUser.setLastName("User");
        managerUser.setEmail("manager@grainger.com");
        managerUser.setRole(Role.MANAGER);
        managerUser.setActive(true);
        managerUser = userRepository.save(managerUser);

        // Create supervisor user (username max 7 chars)
        supervisorUser = new User();
        supervisorUser.setUsername("supv001");
        supervisorUser.setPassword(passwordEncoder.encode("password123"));
        supervisorUser.setFirstName("Supervisor");
        supervisorUser.setLastName("User");
        supervisorUser.setEmail("supervisor@grainger.com");
        supervisorUser.setRole(Role.SUPERVISOR);
        supervisorUser.setActive(true);
        supervisorUser = userRepository.save(supervisorUser);

        // Get tokens
        adminToken = getToken("admin01", "password123");
        managerToken = getToken("mngr001", "password123");
        supervisorToken = getToken("supv001", "password123");
    }

    private String getToken(String username, String password) throws Exception {
        LoginRequest loginRequest = new LoginRequest(username, password);

        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(response).get("token").asText();
    }

    @Nested
    @DisplayName("Unauthenticated Access Tests")
    class UnauthenticatedAccessTests {

        @Test
        @DisplayName("Should allow access to login endpoint without token")
        void login_NoToken_ShouldBeAllowed() throws Exception {
            LoginRequest loginRequest = new LoginRequest("admin01", "password123");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loginRequest)))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Should reject access to protected endpoints without token")
        void protectedEndpoint_NoToken_ShouldBeForbidden() throws Exception {
            mockMvc.perform(get("/api/zones"))
                    .andExpect(status().isForbidden());

            mockMvc.perform(get("/api/users"))
                    .andExpect(status().isForbidden());

            mockMvc.perform(get("/api/audits"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Swagger UI endpoint should be accessible (returns redirect or OK)")
        void swaggerUI_NoToken_ShouldNotRequireAuth() throws Exception {
            // Swagger is disabled in test profile, but we verify it's not returning 403 (auth required)
            mockMvc.perform(get("/swagger-ui.html"))
                    .andExpect(status().is(anyOf(
                            org.hamcrest.Matchers.equalTo(200),
                            org.hamcrest.Matchers.equalTo(302),
                            org.hamcrest.Matchers.equalTo(404)  // OK in test profile since swagger is disabled
                    )));
        }
    }

    @Nested
    @DisplayName("Role-Based Access Control Tests")
    class RoleBasedAccessTests {

        @Test
        @DisplayName("Only ADMIN should create users")
        void createUser_OnlyAdmin_ShouldSucceed() throws Exception {
            // Usernames must be 7 chars max
            CreateUserRequest request = new CreateUserRequest(
                    "nwusr01", "password123", "New", "User",
                    "new@grainger.com", "SUPERVISOR", null
            );

            // Admin - should succeed
            mockMvc.perform(post("/api/users")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());

            // Manager - should be forbidden
            request.setUsername("nwusr02");
            request.setEmail("new2@grainger.com");
            mockMvc.perform(post("/api/users")
                            .header("Authorization", "Bearer " + managerToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());

            // Supervisor - should be forbidden
            request.setUsername("nwusr03");
            request.setEmail("new3@grainger.com");
            mockMvc.perform(post("/api/users")
                            .header("Authorization", "Bearer " + supervisorToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Only ADMIN should create zones")
        void createZone_OnlyAdmin_ShouldSucceed() throws Exception {
            CreateZoneRequest request = new CreateZoneRequest("New Zone", "Description");

            // Admin - should succeed
            mockMvc.perform(post("/api/zones")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());

            // Manager - should be forbidden
            request.setName("Zone 2");
            mockMvc.perform(post("/api/zones")
                            .header("Authorization", "Bearer " + managerToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());

            // Supervisor - should be forbidden
            request.setName("Zone 3");
            mockMvc.perform(post("/api/zones")
                            .header("Authorization", "Bearer " + supervisorToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Only ADMIN should delete audits - Manager forbidden")
        void deleteAudit_Manager_ShouldBeForbidden() throws Exception {
            mockMvc.perform(delete("/api/audits/9999")
                            .header("Authorization", "Bearer " + managerToken))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Only ADMIN should delete audits - Supervisor forbidden")
        void deleteAudit_Supervisor_ShouldBeForbidden() throws Exception {
            mockMvc.perform(delete("/api/audits/9999")
                            .header("Authorization", "Bearer " + supervisorToken))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("All authenticated users can read zones")
        void getZones_AllRoles_ShouldSucceed() throws Exception {
            mockMvc.perform(get("/api/zones")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk());

            mockMvc.perform(get("/api/zones")
                            .header("Authorization", "Bearer " + managerToken))
                    .andExpect(status().isOk());

            mockMvc.perform(get("/api/zones")
                            .header("Authorization", "Bearer " + supervisorToken))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("All authenticated users can read audits")
        void getAudits_AllRoles_ShouldSucceed() throws Exception {
            mockMvc.perform(get("/api/audits")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk());

            mockMvc.perform(get("/api/audits")
                            .header("Authorization", "Bearer " + managerToken))
                    .andExpect(status().isOk());

            mockMvc.perform(get("/api/audits")
                            .header("Authorization", "Bearer " + supervisorToken))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Only ADMIN can get all users")
        void getAllUsers_OnlyAdmin_ShouldSucceed() throws Exception {
            mockMvc.perform(get("/api/users")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk());

            mockMvc.perform(get("/api/users")
                            .header("Authorization", "Bearer " + managerToken))
                    .andExpect(status().isForbidden());

            mockMvc.perform(get("/api/users")
                            .header("Authorization", "Bearer " + supervisorToken))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("Token Validation Tests")
    class TokenValidationTests {

        @Test
        @DisplayName("Should reject expired/malformed tokens")
        void malformedToken_ShouldBeForbidden() throws Exception {
            mockMvc.perform(get("/api/zones")
                            .header("Authorization", "Bearer malformed.token.here"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Should reject requests with invalid Bearer format")
        void invalidBearerFormat_ShouldBeForbidden() throws Exception {
            mockMvc.perform(get("/api/zones")
                            .header("Authorization", "InvalidFormat " + adminToken))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Should reject requests with empty token")
        void emptyToken_ShouldBeForbidden() throws Exception {
            mockMvc.perform(get("/api/zones")
                            .header("Authorization", "Bearer "))
                    .andExpect(status().isForbidden());
        }
    }
}
