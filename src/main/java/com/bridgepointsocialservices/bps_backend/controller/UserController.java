package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.dto.user.UserDto;
import com.bridgepointsocialservices.bps_backend.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{userId}")
    public ResponseEntity<UserDto> getUserById(@PathVariable UUID userId, Authentication authentication) {
        return ResponseEntity.ok(userService.getUserById(userId, authentication));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> setUserAdmin(
            @RequestParam String email,
            @RequestParam boolean adminStatus
    ) {
        userService.setUserAdmin(email, adminStatus);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserDto> updateUserProfile(
            @PathVariable UUID userId,
            @RequestBody UserDto userDto,
            Authentication authentication
    ) {
        return ResponseEntity.ok(userService.updateUserProfile(userId, userDto, authentication));
    }

    @GetMapping("/me/admin-status")
    public ResponseEntity<Boolean> isAdmin(Authentication authentication) {
        return ResponseEntity.ok(userService.isUserAdmin(authentication));
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID userId) {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}
