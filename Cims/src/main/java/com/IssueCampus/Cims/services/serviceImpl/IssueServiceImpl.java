package com.IssueCampus.Cims.services.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.IssueCampus.Cims.entities.Issue;
import com.IssueCampus.Cims.entities.User;
import com.IssueCampus.Cims.enums.IssueCategory;
import com.IssueCampus.Cims.enums.IssueStatus;
import com.IssueCampus.Cims.exceptions.ResourceNotFoundException;
import com.IssueCampus.Cims.repositories.IssueRepository;
import com.IssueCampus.Cims.services.IssueService;
import com.IssueCampus.Cims.services.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class IssueServiceImpl implements IssueService {

    private final IssueRepository issueRepository;
    private final UserService userService;

    @Override
    @Transactional
    public Issue reportIssue(Long studentId, String title, String description, IssueCategory category) {
        User student = userService.getUserById(studentId);

        Issue newIssue = Issue.builder()
                .title(title)
                .description(description)
                .category(category)
                .status(IssueStatus.OPEN)
                .reportedBy(student)
                .slaDeadline(LocalDateTime.now().plusHours(48)) // Strict 48-hour SLA
                .build();

        return issueRepository.save(newIssue);
    }

    @Override
    public Issue assignIssue(Long issueId, Long contractorId) {
        Issue issue = getIssueById(issueId);
        User contractor = userService.getUserById(contractorId);

        issue.setAssignedTo(contractor);
        issue.setStatus(IssueStatus.IN_PROGRESS);
        
        return issueRepository.save(issue);
    }

    @Override
    public Issue resolveIssue(Long issueId, String aiResponse, boolean isAiVerified) {
        Issue issue = getIssueById(issueId);
        
        // In a full flow, you would verify that an "AFTER" media tag exists for this issue first
        
        issue.setResolvedAt(LocalDateTime.now());
        issue.setAiResponse(aiResponse);
        issue.setAiVerified(isAiVerified);
        issue.setVerifiedAt(LocalDateTime.now());

        if (isAiVerified) {
            issue.setStatus(IssueStatus.VERIFIED);
        } else {
            // If AI detects the anomaly isn't cleared, flag it for manual review
            issue.setStatus(IssueStatus.REJECTED); 
        }

        return issueRepository.save(issue);
    }

    @Override
    public List<Issue> getIssuesByStudent(Long studentId) {
        return issueRepository.findByReportedById(studentId);
    }

    @Override
    public List<Issue> getIssuesByContractor(Long contractorId) {
        return issueRepository.findByAssignedToId(contractorId);
    }

    @Override
    public Page<Issue> getAllIssues(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? 
                    Sort.by(sortBy).descending() : 
                    Sort.by(sortBy).ascending();

        // 2. Create the Pageable object
        Pageable pageable = PageRequest.of(page, size, sort);

        // 3. Pass the Pageable object to the repository!
        return issueRepository.findAll(pageable);
    }

    @Override
    public Issue getIssueById(Long id) {
        return issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found with id: " + id));
    }
    
}
