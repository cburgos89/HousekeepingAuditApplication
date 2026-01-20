package com.grainger.dc.housekeepingaudit.repository;

import com.grainger.dc.housekeepingaudit.entity.ZoneAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ZoneAssignmentRepository extends JpaRepository<ZoneAssignment, Long> {

    List<ZoneAssignment> findByUserId(Long userId);

    List<ZoneAssignment> findByZoneId(Long zoneId);

    Optional<ZoneAssignment> findByUserIdAndZoneId(Long userId, Long zoneId);

    Optional<ZoneAssignment> findByUserIdAndIsPrimaryTrue(Long userId);

    boolean existsByUserIdAndZoneId(Long userId, Long zoneId);
}