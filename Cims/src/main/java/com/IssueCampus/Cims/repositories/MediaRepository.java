package com.IssueCampus.Cims.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.IssueCampus.Cims.entities.Media;

public interface MediaRepository extends JpaRepository<Media, Long> {
    
}
