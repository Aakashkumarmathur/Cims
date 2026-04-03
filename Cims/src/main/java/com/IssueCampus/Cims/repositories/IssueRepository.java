package com.IssueCampus.Cims.repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.IssueCampus.Cims.entities.Issue;
import com.IssueCampus.Cims.enums.IssueStatus;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {
    
    List<Issue> findByReportedById(Long studentId);

    List<Issue> findByAssignedToId(Long staffId);

    List<Issue> findByStatus(IssueStatus status);

    @Query("SELECT i FROM Issue i WHERE i.status != 'VERIFIED' AND i.status != 'REJECTED' AND i.slaDeadline < :now AND i.isSlaBreached = false")
    List<Issue> findNewlyBreachedIssues(@Param("now") LocalDateTime now);
}
