package com.IssueCampus.Cims.services;

import org.springframework.web.multipart.MultipartFile;

import com.IssueCampus.Cims.entities.Issue;
import com.IssueCampus.Cims.entities.Media;
import com.IssueCampus.Cims.enums.MediaTag;

public interface MediaService {
    
    public Media uploadAndAttachMedia(Issue issue, MultipartFile file, MediaTag tag);
}
