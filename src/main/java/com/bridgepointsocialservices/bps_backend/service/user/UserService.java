package com.bridgepointsocialservices.bps_backend.service.user;

import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.user.UserDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserDto getUserById(UUID userId, Authentication authentication) {
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Check if user is admin
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        
        if (!isAdmin) {
            // For non-admin users, get their user record and check if it matches the requested userId
            String authenticatedEmail = authentication.getName(); // This is the email
            User authenticatedUser = userRepository.findByEmail(authenticatedEmail)
                    .orElseThrow(() -> new AccessDeniedException("Authenticated user not found"));
            
            if (!authenticatedUser.getId().equals(userId)) {
                throw new AccessDeniedException("Access denied: You can only view your own profile");
            }
        }
        
        return mapToUserDto(targetUser);
    }

    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(this::mapToUserDto)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void setUserAdmin(String email, boolean adminStatus) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
                
        user.setAdmin(adminStatus);
        userRepository.save(user);
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Additional check to prevent deletion of the last admin
        if (user.isAdmin()) {
            long adminCount = userRepository.countByIsAdminTrue();
            if (adminCount <= 1) {
                throw new IllegalStateException("Cannot delete the last admin user");
            }
        }
        
        userRepository.delete(user);
    }
    
    public UserDto updateUserProfile(UUID userId, UserDto userDto, Authentication authentication) {
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Check if user is admin
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        
        if (!isAdmin) {
            // For non-admin users, get their user record and check if it matches the requested userId
            String authenticatedEmail = authentication.getName(); // This is the email
            User authenticatedUser = userRepository.findByEmail(authenticatedEmail)
                    .orElseThrow(() -> new AccessDeniedException("Authenticated user not found"));
            
            if (!authenticatedUser.getId().equals(userId)) {
                throw new AccessDeniedException("Access denied: You can only update your own profile");
            }
        }
        
        targetUser.setFirstName(userDto.getFirstName());
        targetUser.setLastName(userDto.getLastName());
        // Email and admin status cannot be updated through this method
        
        User updatedUser = userRepository.save(targetUser);
        return mapToUserDto(updatedUser);
    }
    
    public boolean isUserAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
    
    private UserDto mapToUserDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .isAdmin(user.isAdmin())
                .build();
    }
}
