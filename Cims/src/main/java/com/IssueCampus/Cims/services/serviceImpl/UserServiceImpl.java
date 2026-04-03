package com.IssueCampus.Cims.services.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.IssueCampus.Cims.entities.User;
import com.IssueCampus.Cims.repositories.UserRepository;
import com.IssueCampus.Cims.services.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    
    private final UserRepository userRepository;

    @Override
    public User getUserById(Long id) {
       return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User createUser(User user) {
        // Optional but recommended: Check if email is already taken
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("A user with this email already exists!");
        }
        return userRepository.save(user);
    }
    
}
