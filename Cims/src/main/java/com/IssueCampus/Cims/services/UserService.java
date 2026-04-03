package com.IssueCampus.Cims.services;

import java.util.List;

import com.IssueCampus.Cims.entities.User;

public interface UserService {
    
    public User getUserById(Long id);

    public User getUserByEmail(String email);

    public List<User> getAllUsers();

    public User createUser(User user);
    
}
