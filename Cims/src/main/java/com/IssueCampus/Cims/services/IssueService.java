package com.IssueCampus.Cims.services;

import java.util.List;

import org.springframework.data.domain.Page;

import com.IssueCampus.Cims.entities.Issue;
import com.IssueCampus.Cims.enums.IssueCategory;

public interface IssueService {
    
    public Issue reportIssue(Long studentId, String title, String description, IssueCategory category);

    public Issue assignIssue(Long issueId, Long contractorId);

    public Issue resolveIssue(Long issueId, String aiResponse, boolean isAiVerified);

    public Issue getIssueById(Long id);

    public List<Issue> getIssuesByStudent(Long studentId);

    public List<Issue> getIssuesByContractor(Long contractorId);

    public Page<Issue> getAllIssues(int page, int size, String sortBy, String direction);
}
