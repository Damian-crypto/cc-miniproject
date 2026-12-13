package com.miniproject.userservice.service;

import com.miniproject.userservice.dto.UserProfileResponse;
import com.miniproject.userservice.exception.ResourceNotFoundException;
import com.miniproject.userservice.model.Role;
import com.miniproject.userservice.model.User;
import com.miniproject.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(Long userId) {
        User user = findUserById(userId);
        return UserProfileResponse.from(user);
    }

    @Transactional
    public UserProfileResponse updateUserRole(Long userId, Role role) {
        User user = findUserById(userId);
        user.setRole(role);
        return UserProfileResponse.from(userRepository.save(user));
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }
}
