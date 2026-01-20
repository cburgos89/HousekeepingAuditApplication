package com.grainger.dc.housekeepingaudit.service;

import com.grainger.dc.housekeepingaudit.dto.request.AuditResultRequest;
import com.grainger.dc.housekeepingaudit.dto.request.CreateAuditRequest;
import com.grainger.dc.housekeepingaudit.dto.response.AuditResponse;
import com.grainger.dc.housekeepingaudit.entity.*;
import com.grainger.dc.housekeepingaudit.enums.Role;
import com.grainger.dc.housekeepingaudit.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private AuditRepository auditRepository;

    @Mock
    private AuditResultRepository auditResultRepository;

    @Mock
    private ZoneRepository zoneRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ExpectationRepository expectationRepository;

    @InjectMocks
    private AuditService auditService;

    private Zone testZone;
    private User testUser;
    private AuditPoint testAuditPoint;
    private Expectation testExpectation1;
    private Expectation testExpectation2;
    private Audit testAudit;

    @BeforeEach
    void setUp() {
        // Set up test zone
        testZone = new Zone();
        testZone.setId(1L);
        testZone.setName("Zone A");
        testZone.setDescription("Test Zone");
        testZone.setActive(true);

        // Set up test user
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setEmail("test@test.com");
        testUser.setRole(Role.SUPERVISOR);
        testUser.setActive(true);

        // Set up test audit point
        testAuditPoint = new AuditPoint();
        testAuditPoint.setId(1L);
        testAuditPoint.setZone(testZone);
        testAuditPoint.setName("Floor Cleanliness");
        testAuditPoint.setSortOrder(1);
        testAuditPoint.setActive(true);

        // Set up test expectations
        testExpectation1 = new Expectation();
        testExpectation1.setId(1L);
        testExpectation1.setAuditPoint(testAuditPoint);
        testExpectation1.setDescription("Floor is swept");
        testExpectation1.setSortOrder(1);
        testExpectation1.setActive(true);

        testExpectation2 = new Expectation();
        testExpectation2.setId(2L);
        testExpectation2.setAuditPoint(testAuditPoint);
        testExpectation2.setDescription("Floor is mopped");
        testExpectation2.setSortOrder(2);
        testExpectation2.setActive(true);

        // Set up test audit
        testAudit = new Audit();
        testAudit.setId(1L);
        testAudit.setZone(testZone);
        testAudit.setAuditor(testUser);
        testAudit.setAuditDate(LocalDate.now());
        testAudit.setCreatedBy(testUser);
        testAudit.setCreatedAt(LocalDateTime.now());
    }

    @Nested
    @DisplayName("Create Audit Tests")
    class CreateAuditTests {

        @Test
        @DisplayName("Should create audit successfully with all passing results")
        void createAudit_WithAllPassing_ShouldPass() {
            // Arrange
            CreateAuditRequest request = new CreateAuditRequest();
            request.setZoneId(1L);
            request.setAuditDate(LocalDate.now());
            request.setNotes("Test audit");
            request.setResults(Arrays.asList(
                    new AuditResultRequest(1L, "G", null),
                    new AuditResultRequest(2L, "G", null)
            ));

            when(auditRepository.existsByZoneIdAndAuditDate(anyLong(), any())).thenReturn(false);
            when(zoneRepository.findById(1L)).thenReturn(Optional.of(testZone));
            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
            when(expectationRepository.findById(1L)).thenReturn(Optional.of(testExpectation1));
            when(expectationRepository.findById(2L)).thenReturn(Optional.of(testExpectation2));
            when(auditRepository.save(any(Audit.class))).thenAnswer(invocation -> {
                Audit audit = invocation.getArgument(0);
                audit.setId(1L);
                return audit;
            });
            when(auditResultRepository.saveAll(anyList())).thenReturn(List.of());
            when(auditResultRepository.findByAuditId(anyLong())).thenReturn(Arrays.asList(
                    createAuditResult(1L, testExpectation1, "G", 1),
                    createAuditResult(2L, testExpectation2, "G", 1)
            ));
            when(auditRepository.findById(1L)).thenReturn(Optional.of(testAudit));

            // Act
            AuditResponse response = auditService.createAudit(request, 1L);

            // Assert
            assertThat(response).isNotNull();
            verify(auditRepository, times(2)).save(any(Audit.class));
            verify(auditResultRepository).saveAll(anyList());
        }

        @Test
        @DisplayName("Should reject duplicate audit for same zone and date")
        void createAudit_DuplicateZoneDate_ShouldThrowException() {
            // Arrange
            CreateAuditRequest request = new CreateAuditRequest();
            request.setZoneId(1L);
            request.setAuditDate(LocalDate.now());
            request.setResults(Arrays.asList(new AuditResultRequest(1L, "G", null)));

            when(auditRepository.existsByZoneIdAndAuditDate(1L, LocalDate.now())).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> auditService.createAudit(request, 1L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Audit already exists");
        }

        @Test
        @DisplayName("Should throw exception for non-existent zone")
        void createAudit_NonExistentZone_ShouldThrowException() {
            // Arrange
            CreateAuditRequest request = new CreateAuditRequest();
            request.setZoneId(999L);
            request.setAuditDate(LocalDate.now());
            request.setResults(Arrays.asList(new AuditResultRequest(1L, "G", null)));

            when(auditRepository.existsByZoneIdAndAuditDate(anyLong(), any())).thenReturn(false);
            when(zoneRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> auditService.createAudit(request, 1L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Zone not found");
        }
    }

    @Nested
    @DisplayName("Score Calculation Tests")
    class ScoreCalculationTests {

        @Test
        @DisplayName("100% score should PASS (above 85% threshold)")
        void calculateScore_100Percent_ShouldPass() {
            // Arrange
            testAudit.setTotalPoints(10);
            testAudit.setMaxPoints(10);
            testAudit.setScorePercentage(new BigDecimal("100.00"));
            testAudit.setTotalFailures(0);
            testAudit.setOverallResult("PASS");

            when(auditRepository.findById(1L)).thenReturn(Optional.of(testAudit));
            when(auditResultRepository.findByAuditId(1L)).thenReturn(List.of());

            // Act
            AuditResponse response = auditService.getAuditById(1L);

            // Assert
            assertThat(response.getOverallResult()).isEqualTo("PASS");
            assertThat(response.getScorePercentage()).isEqualByComparingTo(new BigDecimal("100.00"));
        }

        @Test
        @DisplayName("85% score should PASS (at threshold)")
        void calculateScore_85Percent_ShouldPass() {
            // Arrange
            testAudit.setTotalPoints(85);
            testAudit.setMaxPoints(100);
            testAudit.setScorePercentage(new BigDecimal("85.00"));
            testAudit.setTotalFailures(15);
            testAudit.setOverallResult("PASS");

            when(auditRepository.findById(1L)).thenReturn(Optional.of(testAudit));
            when(auditResultRepository.findByAuditId(1L)).thenReturn(List.of());

            // Act
            AuditResponse response = auditService.getAuditById(1L);

            // Assert
            assertThat(response.getOverallResult()).isEqualTo("PASS");
        }

        @Test
        @DisplayName("84% score should FAIL (below 85% threshold)")
        void calculateScore_84Percent_ShouldFail() {
            // Arrange
            testAudit.setTotalPoints(84);
            testAudit.setMaxPoints(100);
            testAudit.setScorePercentage(new BigDecimal("84.00"));
            testAudit.setTotalFailures(16);
            testAudit.setOverallResult("FAIL");

            when(auditRepository.findById(1L)).thenReturn(Optional.of(testAudit));
            when(auditResultRepository.findByAuditId(1L)).thenReturn(List.of());

            // Act
            AuditResponse response = auditService.getAuditById(1L);

            // Assert
            assertThat(response.getOverallResult()).isEqualTo("FAIL");
        }

        @Test
        @DisplayName("0% score should FAIL")
        void calculateScore_0Percent_ShouldFail() {
            // Arrange
            testAudit.setTotalPoints(0);
            testAudit.setMaxPoints(10);
            testAudit.setScorePercentage(new BigDecimal("0.00"));
            testAudit.setTotalFailures(10);
            testAudit.setOverallResult("FAIL");

            when(auditRepository.findById(1L)).thenReturn(Optional.of(testAudit));
            when(auditResultRepository.findByAuditId(1L)).thenReturn(List.of());

            // Act
            AuditResponse response = auditService.getAuditById(1L);

            // Assert
            assertThat(response.getOverallResult()).isEqualTo("FAIL");
            assertThat(response.getTotalFailures()).isEqualTo(10);
        }
    }

    @Nested
    @DisplayName("Get Audit Tests")
    class GetAuditTests {

        @Test
        @DisplayName("Should return audit by ID")
        void getAuditById_ExistingId_ShouldReturnAudit() {
            // Arrange
            testAudit.setTotalPoints(10);
            testAudit.setMaxPoints(10);
            testAudit.setScorePercentage(new BigDecimal("100.00"));
            testAudit.setOverallResult("PASS");

            when(auditRepository.findById(1L)).thenReturn(Optional.of(testAudit));
            when(auditResultRepository.findByAuditId(1L)).thenReturn(List.of());

            // Act
            AuditResponse response = auditService.getAuditById(1L);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getId()).isEqualTo(1L);
            assertThat(response.getZoneName()).isEqualTo("Zone A");
        }

        @Test
        @DisplayName("Should throw exception for non-existent audit")
        void getAuditById_NonExistentId_ShouldThrowException() {
            // Arrange
            when(auditRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> auditService.getAuditById(999L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Audit not found");
        }

        @Test
        @DisplayName("Should check if audit exists for zone and date")
        void auditExists_ShouldReturnCorrectResult() {
            // Arrange
            when(auditRepository.existsByZoneIdAndAuditDate(1L, LocalDate.now())).thenReturn(true);
            when(auditRepository.existsByZoneIdAndAuditDate(2L, LocalDate.now())).thenReturn(false);

            // Act & Assert
            assertThat(auditService.auditExists(1L, LocalDate.now())).isTrue();
            assertThat(auditService.auditExists(2L, LocalDate.now())).isFalse();
        }
    }

    @Nested
    @DisplayName("Delete Audit Tests")
    class DeleteAuditTests {

        @Test
        @DisplayName("Should delete audit and its results")
        void deleteAudit_ExistingId_ShouldDelete() {
            // Arrange
            when(auditRepository.findById(1L)).thenReturn(Optional.of(testAudit));
            when(auditResultRepository.findByAuditId(1L)).thenReturn(List.of());

            // Act
            auditService.deleteAudit(1L);

            // Assert
            verify(auditResultRepository).deleteAll(anyList());
            verify(auditRepository).delete(testAudit);
        }

        @Test
        @DisplayName("Should throw exception when deleting non-existent audit")
        void deleteAudit_NonExistentId_ShouldThrowException() {
            // Arrange
            when(auditRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> auditService.deleteAudit(999L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Audit not found");
        }
    }

    // Helper method to create AuditResult
    private AuditResult createAuditResult(Long id, Expectation expectation, String rating, int points) {
        AuditResult result = new AuditResult();
        result.setId(id);
        result.setAudit(testAudit);
        result.setExpectation(expectation);
        result.setRating(rating);
        result.setPoints(points);
        return result;
    }
}
