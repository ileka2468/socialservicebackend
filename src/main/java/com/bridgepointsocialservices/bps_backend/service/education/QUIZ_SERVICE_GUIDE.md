# Quiz Service Implementation Guide

This document provides details on how the Quiz Service is implemented in our Spring Boot application, mapping to the original Supabase functionality.

## Original Supabase Function

The main Supabase RPC function for quiz submission was:

```sql
CREATE FUNCTION public.submit_quiz_attempt(p_content_id uuid, p_answers jsonb) RETURNS jsonb
LANGUAGE plpgsql
SECURITY DEFINER
AS $$
DECLARE
    v_user_id uuid;
    v_content_record record;
    v_quiz_data jsonb;
    v_score integer;
    v_passed boolean;
    v_attempt_id uuid;
BEGIN
    -- Get current user ID
    v_user_id := auth.uid();

    -- Check if content exists and is a quiz
    SELECT * INTO v_content_record
    FROM lesson_content
    WHERE id = p_content_id AND content_type = 'quiz';

    IF v_content_record IS NULL THEN
        RAISE EXCEPTION 'Quiz content not found';
    END IF;

    -- Parse quiz data
    v_quiz_data := v_content_record.content::jsonb;

    -- Calculate score based on answers
    v_score := calculate_quiz_score(p_answers, v_quiz_data);

    -- Check if passed
    v_passed := v_score >= COALESCE(v_content_record.quiz_pass_threshold, 70);

    -- Record the attempt
    INSERT INTO quiz_attempts (user_id, content_id, score, answers, passed)
    VALUES (v_user_id, p_content_id, v_score, p_answers, v_passed)
    RETURNING id INTO v_attempt_id;

    -- Mark as completed if passed
    IF v_passed THEN
        PERFORM update_user_progress(p_content_id, v_user_id, true);
    END IF;

    RETURN jsonb_build_object(
        'id', v_attempt_id,
        'score', v_score,
        'passed', v_passed
    );
END;
$$;
```

## Spring Boot Implementation

Our Spring Boot implementation separates this functionality into:

1. A `QuizService` that handles submission logic
2. A `UserProgressService` that tracks completion status
3. A `QuizController` that exposes REST endpoints

### Key Methods

#### submitQuiz in QuizService

```java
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
```

#### calculateScore Method

```java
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
```

### Key Differences

1. **Data Handling**:

   - Supabase used PostgreSQL JSONB for quiz data
   - Spring Boot uses Java Maps with Jackson for serialization/deserialization

2. **Transaction Management**:

   - Supabase used implicit transaction in function
   - Spring Boot uses `@Transactional` annotation

3. **User Authentication**:

   - Supabase used `auth.uid()` to get current user
   - Spring Boot passes user ID from authenticated context

4. **Error Handling**:

   - Supabase used `RAISE EXCEPTION`
   - Spring Boot uses exceptions with global exception handler

5. **Data Access**:
   - Supabase used direct SQL queries
   - Spring Boot uses repository pattern

## REST Endpoints

The Quiz functionality is exposed through these endpoints:

| Endpoint                               | Method | Description                              |
| -------------------------------------- | ------ | ---------------------------------------- |
| `/api/quizzes/submit`                  | POST   | Submit answers for a quiz                |
| `/api/quizzes/attempts?contentId={id}` | GET    | Get previous quiz attempts for a content |
| `/api/lesson-contents/{id}/complete`   | POST   | Mark content as completed                |

## Integration with Progress Tracking

When a quiz is passed:

1. The attempt is recorded with score, answers, and pass status
2. The content is marked as completed in user progress
3. This may trigger completion of the lesson/chapter if all required items are completed

## Quiz Data Structure

The expected quiz data format:

```json
{
  "questions": [
    {
      "id": "q1",
      "text": "What is the capital of France?",
      "options": ["London", "Berlin", "Paris", "Madrid"],
      "correctAnswer": "Paris"
    },
    {
      "id": "q2",
      "text": "What year did World War II end?",
      "options": ["1943", "1945", "1947", "1950"],
      "correctAnswer": "1945"
    }
  ],
  "passThreshold": 70
}
```

The quiz submission format:

```json
{
  "contentId": "uuid-of-quiz-content",
  "answers": {
    "q1": "Paris",
    "q2": "1945"
  }
}
```

## Security Considerations

- Quiz answers are validated on the server side
- Only authenticated users can submit quizzes
- Quiz data integrity is maintained through database constraints
- Content access is checked before quiz submission
