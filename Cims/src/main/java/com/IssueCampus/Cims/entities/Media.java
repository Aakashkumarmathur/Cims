package com.IssueCampus.Cims.entities;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.IssueCampus.Cims.enums.MediaTag;
import com.fasterxml.jackson.annotation.JsonIgnore;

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
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "media")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Media {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Media URL is required")
    @Column(nullable = false)
    private String url;

    @NotBlank(message = "Media type must be specified (e.g., IMAGE, VIDEO)")
    @Column(nullable = false)
    private String type; 

    @NotNull(message = "Media tag is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MediaTag tag;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime uploadedAt;

    // Links back to the Issue table
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issue_id", nullable = false)
    private Issue issue;
}
