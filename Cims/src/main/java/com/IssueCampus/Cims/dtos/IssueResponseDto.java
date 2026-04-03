package com.IssueCampus.Cims.dtos;

import java.time.LocalDateTime;

import com.IssueCampus.Cims.enums.IssueCategory;
import com.IssueCampus.Cims.enums.IssueStatus;

public record IssueResponseDto(
    Long id,
    String title,
    String description,
    IssueCategory category,
    IssueStatus status,
    LocalDateTime createdAt,
    String reporterName,  // Notice we only send the name, not the whole User object!
    String aiResponse,
    boolean isAiVerified
) {}
