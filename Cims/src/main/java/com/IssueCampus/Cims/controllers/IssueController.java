package com.IssueCampus.Cims.controllers;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.IssueCampus.Cims.dtos.IssueResponseDto;
import com.IssueCampus.Cims.entities.Issue;
import com.IssueCampus.Cims.entities.User;
import com.IssueCampus.Cims.enums.IssueCategory;
import com.IssueCampus.Cims.services.IssueService;
import com.IssueCampus.Cims.services.UserService;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/v1/issues")
@RequiredArgsConstructor
public class IssueController {
    private final IssueService issueService;
    private final UserService userService;

    // --- Request DTOs ---
    public record ReportIssueRequest(String title, String description, IssueCategory category) {}
    public record AssignIssueRequest(Long contractorId) {}
    public record ResolveIssueRequest(String aiResponse, boolean isAiVerified) {}

    // --- Helper Method for Mapping ---
    // This safely converts the database entity into our clean frontend DTO
    private IssueResponseDto mapToDto(Issue issue) {
        // Safely get the reporter's name, handling potential nulls
        String reporterName = (issue.getReportedBy() != null) ? issue.getReportedBy().getName() : "Unknown Reporter";

        return new IssueResponseDto(
                issue.getId(),
                issue.getTitle(),
                issue.getDescription(),
                issue.getCategory(),
                issue.getStatus(),
                issue.getCreatedAt(),
                reporterName,
                issue.getAiResponse(),
                issue.isAiVerified()
        );
    }

    // 1. Report a new issue
    @PreAuthorize("hasRole('STUDENT')") // Only students can report issues
    @PostMapping("/report")
    public ResponseEntity<IssueResponseDto> reportIssue(
            @RequestBody ReportIssueRequest request, 
            Principal principal) { // Spring passes the token's identity here!

        // 1. Extract the email securely from the JWT token
        String loggedInEmail = principal.getName();

        // 2. Find the actual user in the database
        User student = userService.getUserByEmail(loggedInEmail);

        // 3. Create the issue using the verified student's ID (NOT request.studentId())
        Issue newIssue = issueService.reportIssue(
                student.getId(), 
                request.title(),
                request.description(),
                request.category()
        );
        
        return new ResponseEntity<>(mapToDto(newIssue), HttpStatus.CREATED);
    }

    // 2. Assign an issue to a contractor
    @PreAuthorize("hasRole('ADMIN')") // Only admins can assign issues
    @PutMapping("/{issueId}/assign")
    public ResponseEntity<IssueResponseDto> assignIssue(
            @PathVariable Long issueId, 
            @RequestBody AssignIssueRequest request) {
        Issue updatedIssue = issueService.assignIssue(issueId, request.contractorId());
        return ResponseEntity.ok(mapToDto(updatedIssue));
    }

    // 3. Resolve an issue using AI verification
    @PreAuthorize("hasRole('CONTRACTOR')")
    @PutMapping("/{issueId}/resolve")
    public ResponseEntity<IssueResponseDto> resolveIssue(
            @PathVariable Long issueId, 
            @RequestBody ResolveIssueRequest request) {
        Issue resolvedIssue = issueService.resolveIssue(issueId, request.aiResponse(), request.isAiVerified());
        return ResponseEntity.ok(mapToDto(resolvedIssue));
    }

    // 4. Get all issues reported by a specific student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<IssueResponseDto>> getIssuesByStudent(@PathVariable Long studentId) {
        List<IssueResponseDto> dtos = issueService.getIssuesByStudent(studentId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // 5. Get all issues assigned to a specific contractor
    @GetMapping("/contractor/{contractorId}")
    public ResponseEntity<List<IssueResponseDto>> getIssuesByContractor(@PathVariable Long contractorId) {
        List<IssueResponseDto> dtos = issueService.getIssuesByContractor(contractorId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // 6. Get all issues
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<Page<IssueResponseDto>> getAllIssues
        (
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
        ) {
        // Fetch the paginated issues from the database
        Page<Issue> issuePage = issueService.getAllIssues(page, size, sortBy, direction);
        
        // Convert the Page of Entities into a Page of DTOs using the built-in .map() method
        Page<IssueResponseDto> dtoPage = issuePage.map(this::mapToDto);
        
        return ResponseEntity.ok(dtoPage);
    }

    // 7. Get a specific issue by ID
    @GetMapping("/{id}")
    public ResponseEntity<IssueResponseDto> getIssueById(@PathVariable Long id) {
        Issue issue = issueService.getIssueById(id);
        return ResponseEntity.ok(mapToDto(issue));
    }
}
