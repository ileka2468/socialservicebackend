package com.bridgepointsocialservices.bps_backend.service.education;

import com.bridgepointsocialservices.bps_backend.domain.education.LessonContent;
import com.bridgepointsocialservices.bps_backend.domain.education.QuizAttempt;
import com.bridgepointsocialservices.bps_backend.domain.enums.LessonContentType;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.education.QuizAttemptDto;
import com.bridgepointsocialservices.bps_backend.dto.education.QuizSubmissionDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.LessonContentRepository;
import com.bridgepointsocialservices.bps_backend.repository.QuizAttemptRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizAttemptRepository quizAttemptRepository;
    private final LessonContentRepository lessonContentRepository;
    private final UserRepository userRepository;
    private final UserProgressService userProgressService;
    private final ObjectMapper objectMapper;

    public List<QuizAttemptDto> getAttemptsByUserAndContent(UUID userId, UUID contentId) {
        return quizAttemptRepository.findByUserIdAndContentIdOrderByCompletedAtDesc(userId, contentId).stream()
                .map(this::mapToQuizAttemptDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public QuizAttemptDto submitQuiz(UUID userId, QuizSubmissionDto submission) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        LessonContent content = lessonContentRepository.findById(submission.getContentId())
                .orElseThrow(() -> new ResourceNotFoundException("Content not found"));
        
        // Validate that content is a quiz
        if (content.getContentType() != LessonContentType.QUIZ) {
            throw new IllegalArgumentException("Content is not a quiz");
        }
        
        // Grade the quiz
        Map<String, Object> quizData = parseQuizData(content.getQuizData());
        int score = calculateScore(submission.getAnswers(), quizData);
        int passThreshold = getPassThreshold(content);
        boolean passed = score >= passThreshold;
        
        // Save the quiz attempt
        QuizAttempt attempt = QuizAttempt.builder()
                .user(user)
                .content(content)
                .score(score)
                .answers(submission.getAnswers())
                .passed(passed)
                .completedAt(LocalDateTime.now())
                .build();
        
        QuizAttempt savedAttempt = quizAttemptRepository.save(attempt);
        
        // If passed, mark content as completed
        if (passed) {
            userProgressService.markContentAsCompleted(userId, content.getId());
        }
        
        return mapToQuizAttemptDto(savedAttempt);
    }
    
    private int calculateScore(Map<String, Object> submittedAnswers, Map<String, Object> quizData) {
        if (quizData == null || !quizData.containsKey("questions")) {
            return 0;
        }
        
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> questions = (List<Map<String, Object>>) quizData.get("questions");
            
            int totalQuestions = questions.size();
            int correctAnswers = 0;
            
            for (Map<String, Object> question : questions) {
                String questionId = (String) question.get("id");
                
                if (submittedAnswers.containsKey(questionId)) {
                    Object submittedAnswer = submittedAnswers.get(questionId);
                    Object correctAnswer = question.get("correctAnswer");
                    
                    if (submittedAnswer.equals(correctAnswer)) {
                        correctAnswers++;
                    }
                }
            }
            
            return totalQuestions > 0 ? (correctAnswers * 100) / totalQuestions : 0;
            
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int getPassThreshold(LessonContent content) {
        if (content.getContentType() != LessonContentType.QUIZ) {
            return 0;
        }
        
        // In the original schema, quiz_pass_threshold was defaulting to 70%
        return 70;
    }
    
    @SuppressWarnings("unchecked")
    private Map<String, Object> parseQuizData(String quizDataJson) {
        if (quizDataJson == null || quizDataJson.isEmpty()) {
            return new HashMap<>();
        }
        
        try {
            return objectMapper.readValue(quizDataJson, new TypeReference<HashMap<String, Object>>() {});
        } catch (JsonProcessingException e) {
            return new HashMap<>();
        }
    }
    
    private QuizAttemptDto mapToQuizAttemptDto(QuizAttempt attempt) {
        return QuizAttemptDto.builder()
                .id(attempt.getId())
                .userId(attempt.getUser().getId())
                .contentId(attempt.getContent().getId())
                .score(attempt.getScore())
                .answers(attempt.getAnswers())
                .passed(attempt.getPassed())
                .completedAt(attempt.getCompletedAt())
                .build();
    }
}
