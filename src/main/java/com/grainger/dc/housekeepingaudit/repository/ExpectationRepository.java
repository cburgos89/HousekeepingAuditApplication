package com.grainger.dc.housekeepingaudit.repository;

import com.grainger.dc.housekeepingaudit.entity.Expectation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpectationRepository extends JpaRepository<Expectation, Long> {

    List<Expectation> findByAuditPointIdOrderBySortOrder(Long auditPointId);

    List<Expectation> findByAuditPointIdAndIsActiveTrueOrderBySortOrder(Long auditPointId);

    List<Expectation> findByAuditPointZoneIdAndIsActiveTrueOrderByAuditPointSortOrderAscSortOrderAsc(Long zoneId);
}