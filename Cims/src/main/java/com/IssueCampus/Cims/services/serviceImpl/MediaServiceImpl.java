package com.IssueCampus.Cims.services.serviceImpl;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.IssueCampus.Cims.entities.Issue;
import com.IssueCampus.Cims.entities.Media;
import com.IssueCampus.Cims.enums.MediaTag;
import com.IssueCampus.Cims.repositories.MediaRepository;
import com.IssueCampus.Cims.services.CloudinaryService;
import com.IssueCampus.Cims.services.MediaService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MediaServiceImpl implements MediaService {

    private final MediaRepository mediaRepository;
    private final CloudinaryService cloudinaryService;

    @Override
    public Media uploadAndAttachMedia(Issue issue, MultipartFile file, MediaTag tag) {
       // --- REAL UPLOAD LOGIC ---
        // 1. Send file to Cloudinary and get the live URL back
        String liveUrl = cloudinaryService.uploadFile(file);
        String fileType = file.getContentType(); 
        
        // 2. Save the real URL to your database
        Media media = Media.builder()
                .url(liveUrl)
                .type(fileType)
                .tag(tag)
                .issue(issue)
                .build();
                
        return mediaRepository.save(media);
    }
    
}
