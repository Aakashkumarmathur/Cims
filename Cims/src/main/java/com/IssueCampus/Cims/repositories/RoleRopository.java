package com.IssueCampus.Cims.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.IssueCampus.Cims.entities.Role;
import com.IssueCampus.Cims.enums.RoleType;

public interface RoleRopository extends JpaRepository<Role, Long> {
    
    Optional<Role> findByName(RoleType name);
}
