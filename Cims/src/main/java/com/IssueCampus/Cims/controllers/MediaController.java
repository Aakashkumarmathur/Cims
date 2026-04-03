package com.IssueCampus.Cims.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.IssueCampus.Cims.entities.Issue;
import com.IssueCampus.Cims.entities.Media;
import com.IssueCampus.Cims.enums.MediaTag;
import com.IssueCampus.Cims.services.IssueService;
import com.IssueCampus.Cims.services.MediaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/media")
@RequiredArgsConstructor
public class MediaController {
    private final MediaService mediaService;
    private final IssueService issueService; // Needed to fetch the Issue first
    
    // Upload an image/video for a specific issue
    // Note: Use @RequestParam for multipart/form-data uploads instead of @RequestBody
    @PostMapping("/upload")
    public ResponseEntity<Media> uploadMedia(
            @RequestParam("issueId") Long issueId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("tag") MediaTag tag) {
        
        // 1. Fetch the issue from the database
        Issue issue = issueService.getIssueById(issueId);
        
        // 2. Pass the issue and file to your media service
        Media savedMedia = mediaService.uploadAndAttachMedia(issue, file, tag);
        
        return new ResponseEntity<>(savedMedia, HttpStatus.CREATED);
    }
}
