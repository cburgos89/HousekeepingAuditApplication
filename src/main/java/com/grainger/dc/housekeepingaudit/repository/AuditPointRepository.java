package com.grainger.dc.housekeepingaudit.repository;

import com.grainger.dc.housekeepingaudit.entity.AuditPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditPointRepository extends JpaRepository<AuditPoint, Long> {

    List<AuditPoint> findByZoneIdOrderBySortOrder(Long zoneId);

    List<AuditPoint> findByZoneIdAndIsActiveTrueOrderBySortOrder(Long zoneId);
}