package com.grainger.dc.housekeepingaudit.repository;

import com.grainger.dc.housekeepingaudit.entity.Audit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AuditRepository extends JpaRepository<Audit, Long> {

    Optional<Audit> findByZoneIdAndAuditDate(Long zoneId, LocalDate auditDate);

    List<Audit> findByZoneId(Long zoneId);

    List<Audit> findByAuditDate(LocalDate auditDate);

    List<Audit> findByAuditorId(Long auditorId);

    List<Audit> findByZoneIdOrderByAuditDateDesc(Long zoneId);

    List<Audit> findByAuditDateBetweenOrderByAuditDateDesc(LocalDate startDate, LocalDate endDate);

    List<Audit> findByZoneIdAndAuditDateBetweenOrderByAuditDateAsc(Long zoneId, LocalDate startDate, LocalDate endDate);

    boolean existsByZoneIdAndAuditDate(Long zoneId, LocalDate auditDate);
}