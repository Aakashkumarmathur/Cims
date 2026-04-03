package com.IssueCampus.Cims.entities;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import com.IssueCampus.Cims.enums.IssueCategory;
import com.IssueCampus.Cims.enums.IssueStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "issues")
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Issue {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title cannot be empty")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Description is required")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @NotNull(message = "Category must be specified")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IssueCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private IssueStatus status = IssueStatus.OPEN;

    @CreationTimestamp // Let Hibernate handle the exact creation time automatically
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime resolvedAt;
    private LocalDateTime slaDeadline;

    // Use FetchType.LAZY so we don't load the entire User object unless we specifically ask for it
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id", nullable = false)
    private User reportedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignedTo;


    // One Issue can have multiple images (Before & After)
    @OneToMany(mappedBy = "issue", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Media> mediaAttachments;

    @Builder.Default
    private boolean isSlaBreached = false;
    
    @Builder.Default
    private int escalationLevel = 0;

    // --- MERGED AI VERIFICATION FIELDS ---
    @Builder.Default
    private boolean isAiVerified = false;
    
    @Column(columnDefinition = "TEXT")
    private String aiResponse;
    
    private LocalDateTime verifiedAt;
}
