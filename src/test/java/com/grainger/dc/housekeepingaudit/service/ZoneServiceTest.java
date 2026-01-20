package com.grainger.dc.housekeepingaudit.service;

import com.grainger.dc.housekeepingaudit.dto.request.CreateZoneRequest;
import com.grainger.dc.housekeepingaudit.dto.response.ZoneDetailResponse;
import com.grainger.dc.housekeepingaudit.dto.response.ZoneResponse;
import com.grainger.dc.housekeepingaudit.entity.AuditPoint;
import com.grainger.dc.housekeepingaudit.entity.Expectation;
import com.grainger.dc.housekeepingaudit.entity.Zone;
import com.grainger.dc.housekeepingaudit.repository.ZoneRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ZoneServiceTest {

    @Mock
    private ZoneRepository zoneRepository;

    @InjectMocks
    private ZoneService zoneService;

    private Zone testZone;
    private Zone testZone2;

    @BeforeEach
    void setUp() {
        testZone = new Zone();
        testZone.setId(1L);
        testZone.setName("Zone A");
        testZone.setDescription("Test Zone A");
        testZone.setActive(true);

        testZone2 = new Zone();
        testZone2.setId(2L);
        testZone2.setName("Zone B");
        testZone2.setDescription("Test Zone B");
        testZone2.setActive(true);
    }

    @Nested
    @DisplayName("Create Zone Tests")
    class CreateZoneTests {

        @Test
        @DisplayName("Should create zone successfully")
        void createZone_ValidRequest_ShouldSucceed() {
            // Arrange
            CreateZoneRequest request = new CreateZoneRequest();
            request.setName("New Zone");
            request.setDescription("New Zone Description");

            when(zoneRepository.existsByName("New Zone")).thenReturn(false);
            when(zoneRepository.save(any(Zone.class))).thenAnswer(invocation -> {
                Zone zone = invocation.getArgument(0);
                zone.setId(3L);
                return zone;
            });

            // Act
            ZoneResponse response = zoneService.createZone(request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getName()).isEqualTo("New Zone");
            assertThat(response.isActive()).isTrue();
        }

        @Test
        @DisplayName("Should reject duplicate zone name")
        void createZone_DuplicateName_ShouldThrowException() {
            // Arrange
            CreateZoneRequest request = new CreateZoneRequest();
            request.setName("Zone A");
            request.setDescription("Duplicate Zone");

            when(zoneRepository.existsByName("Zone A")).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> zoneService.createZone(request))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Zone already exists");
        }
    }

    @Nested
    @DisplayName("Get Zone Tests")
    class GetZoneTests {

        @Test
        @DisplayName("Should return all zones")
        void getAllZones_ShouldReturnAllZones() {
            // Arrange
            when(zoneRepository.findAll()).thenReturn(Arrays.asList(testZone, testZone2));

            // Act
            List<ZoneResponse> responses = zoneService.getAllZones();

            // Assert
            assertThat(responses).hasSize(2);
        }

        @Test
        @DisplayName("Should return only active zones")
        void getActiveZones_ShouldReturnOnlyActive() {
            // Arrange
            testZone2.setActive(false);
            when(zoneRepository.findByActiveTrue()).thenReturn(Arrays.asList(testZone));

            // Act
            List<ZoneResponse> responses = zoneService.getActiveZones();

            // Assert
            assertThat(responses).hasSize(1);
            assertThat(responses.get(0).getName()).isEqualTo("Zone A");
        }

        @Test
        @DisplayName("Should return zone by ID")
        void getZoneById_ExistingId_ShouldReturnZone() {
            // Arrange
            when(zoneRepository.findById(1L)).thenReturn(Optional.of(testZone));

            // Act
            ZoneResponse response = zoneService.getZoneById(1L);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getId()).isEqualTo(1L);
            assertThat(response.getName()).isEqualTo("Zone A");
        }

        @Test
        @DisplayName("Should throw exception for non-existent zone ID")
        void getZoneById_NonExistentId_ShouldThrowException() {
            // Arrange
            when(zoneRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> zoneService.getZoneById(999L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Zone not found");
        }

        @Test
        @DisplayName("Should return zone by name")
        void getZoneByName_ExistingName_ShouldReturnZone() {
            // Arrange
            when(zoneRepository.findByName("Zone A")).thenReturn(Optional.of(testZone));

            // Act
            ZoneResponse response = zoneService.getZoneByName("Zone A");

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getName()).isEqualTo("Zone A");
        }

        @Test
        @DisplayName("Should return zone detail with audit points and expectations")
        void getZoneDetail_ShouldReturnFullDetails() {
            // Arrange
            AuditPoint auditPoint = new AuditPoint();
            auditPoint.setId(1L);
            auditPoint.setZone(testZone);
            auditPoint.setName("Floor");
            auditPoint.setSortOrder(1);
            auditPoint.setActive(true);

            Expectation expectation = new Expectation();
            expectation.setId(1L);
            expectation.setAuditPoint(auditPoint);
            expectation.setDescription("Floor is clean");
            expectation.setSortOrder(1);
            expectation.setActive(true);

            auditPoint.setExpectations(Arrays.asList(expectation));
            testZone.setAuditPoints(Arrays.asList(auditPoint));

            when(zoneRepository.findById(1L)).thenReturn(Optional.of(testZone));

            // Act
            ZoneDetailResponse response = zoneService.getZoneDetail(1L);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getAuditPoints()).hasSize(1);
            assertThat(response.getAuditPoints().get(0).getExpectations()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Update Zone Tests")
    class UpdateZoneTests {

        @Test
        @DisplayName("Should update zone successfully")
        void updateZone_ValidRequest_ShouldSucceed() {
            // Arrange
            CreateZoneRequest request = new CreateZoneRequest();
            request.setName("Updated Zone");
            request.setDescription("Updated Description");

            when(zoneRepository.findById(1L)).thenReturn(Optional.of(testZone));
            when(zoneRepository.existsByName("Updated Zone")).thenReturn(false);
            when(zoneRepository.save(any(Zone.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            ZoneResponse response = zoneService.updateZone(1L, request);

            // Assert
            assertThat(response.getName()).isEqualTo("Updated Zone");
            assertThat(response.getDescription()).isEqualTo("Updated Description");
        }

        @Test
        @DisplayName("Should allow keeping same name on update")
        void updateZone_SameName_ShouldSucceed() {
            // Arrange
            CreateZoneRequest request = new CreateZoneRequest();
            request.setName("Zone A"); // Same name
            request.setDescription("Updated Description");

            when(zoneRepository.findById(1L)).thenReturn(Optional.of(testZone));
            when(zoneRepository.save(any(Zone.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            ZoneResponse response = zoneService.updateZone(1L, request);

            // Assert
            assertThat(response.getName()).isEqualTo("Zone A");
        }

        @Test
        @DisplayName("Should reject name taken by another zone")
        void updateZone_NameTakenByOther_ShouldThrowException() {
            // Arrange
            CreateZoneRequest request = new CreateZoneRequest();
            request.setName("Zone B"); // Name of another zone
            request.setDescription("Updated");

            when(zoneRepository.findById(1L)).thenReturn(Optional.of(testZone));
            when(zoneRepository.existsByName("Zone B")).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> zoneService.updateZone(1L, request))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Zone already exists");
        }
    }

    @Nested
    @DisplayName("Activate/Deactivate Zone Tests")
    class ActivateDeactivateTests {

        @Test
        @DisplayName("Should deactivate zone")
        void deactivateZone_ShouldSetInactive() {
            // Arrange
            when(zoneRepository.findById(1L)).thenReturn(Optional.of(testZone));
            when(zoneRepository.save(any(Zone.class))).thenReturn(testZone);

            // Act
            zoneService.deactivateZone(1L);

            // Assert
            verify(zoneRepository).save(argThat(zone -> !zone.isActive()));
        }

        @Test
        @DisplayName("Should activate zone")
        void activateZone_ShouldSetActive() {
            // Arrange
            testZone.setActive(false);
            when(zoneRepository.findById(1L)).thenReturn(Optional.of(testZone));
            when(zoneRepository.save(any(Zone.class))).thenReturn(testZone);

            // Act
            zoneService.activateZone(1L);

            // Assert
            verify(zoneRepository).save(argThat(Zone::isActive));
        }

        @Test
        @DisplayName("Should throw exception when deactivating non-existent zone")
        void deactivateZone_NonExistent_ShouldThrowException() {
            // Arrange
            when(zoneRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> zoneService.deactivateZone(999L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Zone not found");
        }
    }

    @Nested
    @DisplayName("Zone Count Tests")
    class ZoneCountTests {

        @Test
        @DisplayName("Should return correct audit point and expectation counts")
        void getZone_ShouldReturnCorrectCounts() {
            // Arrange
            AuditPoint ap1 = new AuditPoint();
            ap1.setId(1L);
            ap1.setZone(testZone);
            ap1.setName("Point 1");
            ap1.setSortOrder(1);
            ap1.setActive(true);

            AuditPoint ap2 = new AuditPoint();
            ap2.setId(2L);
            ap2.setZone(testZone);
            ap2.setName("Point 2");
            ap2.setSortOrder(2);
            ap2.setActive(true);

            Expectation e1 = new Expectation();
            e1.setId(1L);
            e1.setAuditPoint(ap1);
            e1.setDescription("Exp 1");
            e1.setSortOrder(1);

            Expectation e2 = new Expectation();
            e2.setId(2L);
            e2.setAuditPoint(ap1);
            e2.setDescription("Exp 2");
            e2.setSortOrder(2);

            Expectation e3 = new Expectation();
            e3.setId(3L);
            e3.setAuditPoint(ap2);
            e3.setDescription("Exp 3");
            e3.setSortOrder(1);

            ap1.setExpectations(Arrays.asList(e1, e2));
            ap2.setExpectations(Arrays.asList(e3));
            testZone.setAuditPoints(Arrays.asList(ap1, ap2));

            when(zoneRepository.findById(1L)).thenReturn(Optional.of(testZone));

            // Act
            ZoneResponse response = zoneService.getZoneById(1L);

            // Assert
            assertThat(response.getAuditPointCount()).isEqualTo(2);
            assertThat(response.getExpectationCount()).isEqualTo(3);
        }
    }
}
