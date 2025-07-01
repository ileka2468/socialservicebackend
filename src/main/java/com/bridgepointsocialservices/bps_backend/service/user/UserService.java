package com.bridgepointsocialservices.bps_backend.service.user;

import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.user.UserDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserDto getUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToUserDto(user);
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
    
    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.id")
    public UserDto updateUserProfile(UUID userId, UserDto userDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        // Email and admin status cannot be updated through this method
        
        User updatedUser = userRepository.save(user);
        return mapToUserDto(updatedUser);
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
