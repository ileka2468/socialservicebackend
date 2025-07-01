# Supabase to Spring Boot Migration Documentation

This document outlines the migration from Supabase RPC functions and table operations to Spring Boot REST endpoints. It serves as a comprehensive guide for understanding how the original Supabase functionality maps to the new Spring Boot implementation.

## Table of Contents

1. [Authentication and User Management](#authentication-and-user-management)
2. [Document Management](#document-management)
3. [Activity Management](#activity-management)
4. [Education and Course Management](#education-and-course-management)
5. [Quiz and Progress Tracking](#quiz-and-progress-tracking)
6. [Admin Functions](#admin-functions)

## Authentication and User Management

| Original Supabase Function/Operation              | New Spring Boot Endpoint    | Description                                                   |
| ------------------------------------------------- | --------------------------- | ------------------------------------------------------------- |
| `supabase.auth.signUp()`                          | `POST /api/auth/register`   | User registration endpoint                                    |
| `supabase.auth.signIn()`                          | `POST /api/auth/login`      | User login endpoint                                           |
| `supabase.auth.signOut()`                         | `POST /api/auth/logout`     | User logout endpoint                                          |
| `supabase.auth.refreshSession()`                  | `POST /api/auth/refresh`    | Refresh JWT token                                             |
| `public.is_admin()`                               | JWT-based role checking     | Admin status is stored in JWT and checked via Spring Security |
| `public.set_user_admin(user_email, admin_status)` | `PUT /api/users/{id}/admin` | Set user admin status                                         |

### Authentication Flow

The new authentication flow uses JWT tokens:

- Access tokens are provided in the Authorization header as Bearer tokens
- Refresh tokens are stored as HTTP-only cookies for better security
- Token validation is handled by Spring Security filters
- Role-based access control is enforced using Spring Security annotations

## Document Management

| Original Supabase Function/Operation                      | New Spring Boot Endpoint                | Description                                          |
| --------------------------------------------------------- | --------------------------------------- | ---------------------------------------------------- |
| `public.assign_document(p_document_id, p_user_id)`        | `POST /api/documents/{id}/assign`       | Assign a document to a user                          |
| `public.get_next_available_document(p_user_id)`           | `GET /api/documents/next`               | Get the next available document for a user           |
| `public.list_available_documents(...)`                    | `GET /api/documents/available`          | List all available documents with optional filters   |
| `public.release_expired_assignments()`                    | Scheduled task in Spring                | Automatically release expired document assignments   |
| `public.update_document_completion(p_document_id)`        | `PUT /api/documents/{id}/completion`    | Update document completion percentage                |
| `public.get_latest_approved_transcription(p_document_id)` | `GET /api/documents/{id}/transcription` | Get the latest approved transcription for a document |

### Document Assignment Process

The document assignment process follows these steps:

1. Check for available documents based on user eligibility
2. Assign documents to users with expiration timestamps
3. Track document completion percentage
4. Release expired assignments automatically using Spring's scheduling capabilities

## Activity Management

| Original Supabase Function/Operation                            | New Spring Boot Endpoint                       | Description                                         |
| --------------------------------------------------------------- | ---------------------------------------------- | --------------------------------------------------- |
| `public.complete_session(session_id)`                           | `PUT /api/activities/sessions/{id}/complete`   | Complete an activity session                        |
| `public.update_session_time(session_id)`                        | `PUT /api/activities/sessions/{id}/time`       | Update session duration                             |
| `public.resume_session(p_session_id)`                           | `PUT /api/activities/sessions/{id}/resume`     | Resume a paused activity session                    |
| `public.is_session_valid(p_session_id)`                         | Validation in service layer                    | Check if a session is valid (not expired/completed) |
| `public.create_transcription_task(p_session_id, p_document_id)` | `POST /api/documents/transcription`            | Create a new transcription task                     |
| `public.review_transcription(p_task_id, p_approved, ...)`       | `PUT /api/documents/transcription/{id}/review` | Review and approve/reject a transcription           |

### Activity Tracking

The activity tracking system monitors:

- User activity sessions with start/end times
- Service hour accumulation
- Activity types and locations
- Session state management (active, paused, completed)

## Education and Course Management

| Original Supabase Function/Operation                  | New Spring Boot Endpoint                      | Description                      |
| ----------------------------------------------------- | --------------------------------------------- | -------------------------------- |
| `public.enroll_in_course(p_course_id)`                | `POST /api/courses/{id}/enroll`               | Enroll a user in a course        |
| `public.get_course_progress(p_course_id, p_user_id)`  | `GET /api/progress/course/{courseId}`         | Get user's progress in a course  |
| `public.get_course_stats(p_course_id)`                | `GET /api/courses/{id}/stats`                 | Get course statistics            |
| `public.complete_course(p_course_id)`                 | (Automatic based on content completion)       | Mark a course as completed       |
| `public.reorder_chapters(p_course_id, p_order)`       | `PUT /api/chapters/{courseId}/reorder`        | Reorder chapters within a course |
| `public.reorder_lessons(p_chapter_id, p_order)`       | `PUT /api/lessons/{chapterId}/reorder`        | Reorder lessons within a chapter |
| `public.reorder_lesson_content(p_lesson_id, p_order)` | `PUT /api/lesson-contents/{lessonId}/reorder` | Reorder content within a lesson  |

### Course Structure

The education module manages:

- Course creation and management
- Chapter and lesson organization
- Multiple content types (text, video, quiz)
- User progress tracking at various levels

## Quiz and Progress Tracking

| Original Supabase Function/Operation                                | New Spring Boot Endpoint                                                                | Description                           |
| ------------------------------------------------------------------- | --------------------------------------------------------------------------------------- | ------------------------------------- |
| `public.submit_quiz_attempt(p_content_id, p_answers)`               | `POST /api/quizzes/submit`                                                              | Submit answers for a quiz             |
| `public.is_content_completed(p_user_id, p_content_id)`              | Service layer logic                                                                     | Check if content is completed by user |
| `public.has_completed_prerequisites(p_user_id, p_content_id)`       | Service layer logic                                                                     | Check if prerequisites are completed  |
| `public.update_user_progress(p_content_id, p_user_id, p_completed)` | `POST /api/lesson-contents/{id}/complete` & `POST /api/lesson-contents/{id}/track-time` | Update user progress on content       |

### Progress Tracking System

The progress tracking system:

- Tracks time spent on each content item
- Records completion status at content, lesson, chapter, and course levels
- Manages quiz attempts, scores, and passing thresholds
- Provides progress statistics and completion percentages

## Admin Functions

| Original Supabase Function/Operation              | New Spring Boot Endpoint          | Description                   |
| ------------------------------------------------- | --------------------------------- | ----------------------------- |
| `public.set_user_admin(user_email, admin_status)` | `PUT /api/users/{id}/admin`       | Set user admin status         |
| RLS policies                                      | Spring Security                   | Role-based access control     |
| Database triggers                                 | Spring events and scheduled tasks | Event-driven state management |

### Admin Capabilities

Admin users can:

- Manage courses, chapters, lessons, and content
- Review and approve transcriptions
- Assign documents to users
- Manage user roles and permissions
- View system statistics and reports

## Schema Migration Details

### User Management

- `auth.users` → `users` table with Spring Security integration
- Role-based access control via Spring Security

### Document Management

- `historical_documents` → `HistoricalDocument` entity
- `document_assignments` → `DocumentAssignment` entity
- `transcription_tasks` → `TranscriptionTask` entity (pending implementation)

### Activity Management

- `activities` → `Activity` entity
- `activity_sessions` → `ActivitySession` entity
- `activity_photos` → `ActivityPhoto` entity
- `service_profiles` → (pending implementation)
- `service_tiers` → (pending implementation)

### Education Management

- `courses` → `Course` entity
- `chapters` → `Chapter` entity
- `lessons` → `Lesson` entity
- `lesson_content` → `LessonContent` entity
- `quiz_attempts` → `QuizAttempt` entity
- `user_progress` → `UserProgress` entity

## Implementation Differences

### Authentication

- Supabase used built-in auth providers; Spring uses custom JWT implementation
- Token management is more explicit in Spring Boot
- Refresh tokens handled via HTTP-only cookies for security

### Database Access

- Supabase used RLS policies; Spring uses service-layer authorization
- Direct table access is replaced with repository patterns
- SQL functions are replaced with Java service methods

### Scheduled Tasks

- Supabase used database functions triggered by cron jobs
- Spring uses the `@Scheduled` annotation for periodic tasks

### Transaction Management

- Supabase used database transactions
- Spring uses `@Transactional` annotation for transaction management

## API Changes for Frontend Integration

To update the frontend to work with the new backend:

1. Replace Supabase client initialization with direct API calls
2. Update authentication flow to use Bearer tokens
3. Update API endpoints according to the mapping above
4. Replace RLS-dependent queries with appropriate API calls
5. Update error handling to match Spring Boot response format
