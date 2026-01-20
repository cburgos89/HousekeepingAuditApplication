package com.grainger.dc.housekeepingaudit.repository;

import com.grainger.dc.housekeepingaudit.entity.AuditResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AuditResultRepository extends JpaRepository<AuditResult, Long> {

    List<AuditResult> findByAuditId(Long auditId);

    List<AuditResult> findByAuditIdAndRating(Long auditId, String rating);

    // Get top failing expectations (for dashboard)
    @Query("SELECT ar.expectation.id, ar.expectation.description, COUNT(ar) as failCount " +
            "FROM AuditResult ar " +
            "WHERE ar.rating = 'R' " +
            "AND ar.audit.auditDate >= :startDate " +
            "GROUP BY ar.expectation.id, ar.expectation.description " +
            "ORDER BY failCount DESC")
    List<Object[]> findTopFailingExpectations(@Param("startDate") LocalDate startDate);
}