package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.dto.education.QuizAttemptDto;
import com.bridgepointsocialservices.bps_backend.dto.education.QuizSubmissionDto;
import com.bridgepointsocialservices.bps_backend.service.education.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @GetMapping("/attempts")
    public ResponseEntity<List<QuizAttemptDto>> getQuizAttemptsByContent(
            @RequestParam UUID contentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        UUID userId = UUID.fromString(userDetails.getUsername());
        List<QuizAttemptDto> attempts = quizService.getAttemptsByUserAndContent(userId, contentId);
        
        return ResponseEntity.ok(attempts);
    }

    @PostMapping("/submit")
    public ResponseEntity<QuizAttemptDto> submitQuiz(
            @RequestBody QuizSubmissionDto submission,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        UUID userId = UUID.fromString(userDetails.getUsername());
        QuizAttemptDto result = quizService.submitQuiz(userId, submission);
        
        return ResponseEntity.ok(result);
    }
}
