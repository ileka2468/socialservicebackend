# REST API Endpoints Documentation

This document provides a comprehensive list of the REST API endpoints available in the Spring Boot application. Use this as a reference when updating the frontend to connect to the new backend.

**Last Updated: June 16, 2025**

## Authentication Endpoints

| Method | Endpoint             | Request Body                                                                   | Response       | Description             |
| ------ | -------------------- | ------------------------------------------------------------------------------ | -------------- | ----------------------- |
| POST ✅   | `/api/auth/register` | `{ "email": "...", "password": "...", "firstName": "...", "lastName": "..." }` | JWT tokens     | Register a new user     |
| POST  ✅ | `/api/auth/login`    | `{ "email": "...", "password": "..." }`                                        | JWT tokens     | Log in a user           |
| POST ❌  | `/api/auth/refresh`  | Refresh token in cookie                                                        | New JWT tokens | Refresh an access token |
| POST   | `/api/auth/logout`   | -                                                                              | 200 OK         | Log out a user          |

## User Management

| Method | Endpoint                | Request Body                | Response       | Description                   |
| ------ | ----------------------- | --------------------------- | -------------- | ----------------------------- |
| GET    | `/api/users`            | -                           | List of users  | Get all users (admin only)    |
| GET    | `/api/users/{id}`       | -                           | User details   | Get a specific user           |
| PUT    | `/api/users/{id}`       | User data                   | Updated user   | Update a user                 |
| PUT    | `/api/users/{id}/admin` | `{ "isAdmin": true/false }` | Updated user   | Set admin status (admin only) |
| DELETE | `/api/users/{id}`       | -                           | 204 No Content | Delete a user (admin only)    |

## Document Management

| Method | Endpoint                         | Request Body           | Response                    | Description                           |
| ------ | -------------------------------- | ---------------------- | --------------------------- | ------------------------------------- |
| GET    | `/api/documents`                 | -                      | List of documents           | Get all documents                     |
| GET    | `/api/documents/{id}`            | -                      | Document details            | Get a specific document               |
| POST   | `/api/documents`                 | Document data          | Created document            | Create a document (admin only)        |
| PUT    | `/api/documents/{id}`            | Document data          | Updated document            | Update a document (admin only)        |
| DELETE | `/api/documents/{id}`            | -                      | 204 No Content              | Delete a document (admin only)        |
| POST   | `/api/documents/{id}/assign`     | `{ "userId": "..." }`  | Assignment details          | Assign document to user               |
| GET    | `/api/documents/next`            | -                      | Next available document     | Get next available document for user  |
| GET    | `/api/documents/available`       | -                      | List of available documents | List all available documents          |
| PUT    | `/api/documents/{id}/completion` | `{ "percentage": 85 }` | Updated document            | Update document completion percentage |

## Activity Management

| Method | Endpoint                                 | Request Body        | Response              | Description                     |
| ------ | ---------------------------------------- | ------------------- | --------------------- | ------------------------------- |
| GET    | `/api/activities`                        | -                   | List of activities    | Get all activities              |
| GET    | `/api/activities/{id}`                   | -                   | Activity details      | Get a specific activity         |
| POST   | `/api/activities`                        | Activity data       | Created activity      | Create an activity              |
| PUT    | `/api/activities/{id}`                   | Activity data       | Updated activity      | Update an activity              |
| DELETE | `/api/activities/{id}`                   | -                   | 204 No Content        | Delete an activity (admin only) |
| POST   | `/api/activities/{id}/sessions`          | Session data        | Created session       | Start a new activity session    |
| PUT    | `/api/activities/sessions/{id}/complete` | -                   | Session with duration | Complete an activity session    |
| PUT    | `/api/activities/sessions/{id}/resume`   | -                   | Updated session       | Resume a paused session         |
| PUT    | `/api/activities/sessions/{id}/time`     | `{ "minutes": 30 }` | Updated session       | Update session time             |
| POST   | `/api/activities/sessions/{id}/photos`   | Photo data          | Created photo         | Add photo to session            |

## Course Management

| Method | Endpoint                    | Request Body | Response                  | Description                   |
| ------ | --------------------------- | ------------ | ------------------------- | ----------------------------- |
| GET    | `/api/courses`              | -            | List of courses           | Get all courses               |
| GET    | `/api/courses/published`    | -            | List of published courses | Get published courses         |
| GET    | `/api/courses/{id}`         | -            | Course details            | Get a specific course         |
| POST   | `/api/courses`              | Course data  | Created course            | Create a course (admin only)  |
| PUT    | `/api/courses/{id}`         | Course data  | Updated course            | Update a course (admin only)  |
| DELETE | `/api/courses/{id}`         | -            | 204 No Content            | Delete a course (admin only)  |
| PUT    | `/api/courses/{id}/publish` | -            | Updated course            | Publish a course (admin only) |
| PUT    | `/api/courses/{id}/archive` | -            | Updated course            | Archive a course (admin only) |

## Chapter Management

| Method | Endpoint                           | Request Body         | Response         | Description                               |
| ------ | ---------------------------------- | -------------------- | ---------------- | ----------------------------------------- |
| GET    | `/api/chapters?courseId={id}`      | -                    | List of chapters | Get chapters in a course                  |
| GET    | `/api/chapters/{id}`               | -                    | Chapter details  | Get a specific chapter                    |
| POST   | `/api/chapters`                    | Chapter data         | Created chapter  | Create a chapter (admin only)             |
| PUT    | `/api/chapters/{id}`               | Chapter data         | Updated chapter  | Update a chapter (admin only)             |
| DELETE | `/api/chapters/{id}`               | -                    | 204 No Content   | Delete a chapter (admin only)             |
| PUT    | `/api/chapters/{courseId}/reorder` | Array of chapter IDs | 200 OK           | Reorder chapters in a course (admin only) |

## Lesson Management

| Method | Endpoint                           | Request Body        | Response        | Description                               |
| ------ | ---------------------------------- | ------------------- | --------------- | ----------------------------------------- |
| GET    | `/api/lessons?chapterId={id}`      | -                   | List of lessons | Get lessons in a chapter                  |
| GET    | `/api/lessons/{id}`                | -                   | Lesson details  | Get a specific lesson                     |
| POST   | `/api/lessons`                     | Lesson data         | Created lesson  | Create a lesson (admin only)              |
| PUT    | `/api/lessons/{id}`                | Lesson data         | Updated lesson  | Update a lesson (admin only)              |
| DELETE | `/api/lessons/{id}`                | -                   | 204 No Content  | Delete a lesson (admin only)              |
| PUT    | `/api/lessons/{chapterId}/reorder` | Array of lesson IDs | 200 OK          | Reorder lessons in a chapter (admin only) |

## Lesson Content Management

| Method | Endpoint                                  | Request Body         | Response         | Description                               |
| ------ | ----------------------------------------- | -------------------- | ---------------- | ----------------------------------------- |
| GET    | `/api/lesson-contents?lessonId={id}`      | -                    | List of contents | Get contents in a lesson                  |
| GET    | `/api/lesson-contents/{id}`               | -                    | Content details  | Get specific content                      |
| POST   | `/api/lesson-contents`                    | Content data         | Created content  | Create lesson content (admin only)        |
| PUT    | `/api/lesson-contents/{id}`               | Content data         | Updated content  | Update lesson content (admin only)        |
| DELETE | `/api/lesson-contents/{id}`               | -                    | 204 No Content   | Delete lesson content (admin only)        |
| PUT    | `/api/lesson-contents/{lessonId}/reorder` | Array of content IDs | 200 OK           | Reorder contents in a lesson (admin only) |
| POST   | `/api/lesson-contents/{id}/complete`      | -                    | 200 OK           | Mark content as completed                 |
| POST   | `/api/lesson-contents/{id}/track-time`    | `{ "seconds": 300 }` | 200 OK           | Track time spent on content               |

## Progress Tracking

| Method | Endpoint                          | Request Body | Response         | Description                          |
| ------ | --------------------------------- | ------------ | ---------------- | ------------------------------------ |
| GET    | `/api/progress/course/{courseId}` | -            | Progress details | Get course progress for current user |

## Quiz Management

| Method | Endpoint                               | Request Body | Response          | Description                   |
| ------ | -------------------------------------- | ------------ | ----------------- | ----------------------------- |
| POST   | `/api/quizzes/submit`                  | Quiz answers | Result with score | Submit a quiz attempt         |
| GET    | `/api/quizzes/attempts?contentId={id}` | -            | List of attempts  | Get quiz attempts for content |

## Authentication Requirements

- All endpoints except for `/api/auth/login`, `/api/auth/register`, and `/api/auth/refresh` require a valid JWT token in the `Authorization` header as a Bearer token
- Admin endpoints require the user to have admin role
- User-specific endpoints validate that the user has access to the requested resources

## Error Responses

All API errors follow a standard format:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Detailed error message",
  "timestamp": "2023-06-16T12:34:56.789Z",
  "path": "/api/endpoint"
}
```

Common HTTP status codes:

- 200 OK: Request succeeded
- 201 Created: Resource created successfully
- 204 No Content: Request succeeded, no content to return
- 400 Bad Request: Invalid request parameters
- 401 Unauthorized: Missing or invalid authentication
- 403 Forbidden: Valid authentication but insufficient permissions
- 404 Not Found: Resource not found
- 409 Conflict: Resource conflict (e.g., email already exists)
- 500 Internal Server Error: Server-side error

## Request Headers

- `Authorization: Bearer {jwt_token}` - Required for authenticated endpoints

## Service Profile Management

| Method | Endpoint                                  | Request Body                   | Response                 | Description                                   |
| ------ | ----------------------------------------- | ------------------------------ | ------------------------ | --------------------------------------------- |
| GET    | `/api/service-profiles/{profileId}`       | -                              | Service profile details  | Get a specific service profile                |
| GET    | `/api/service-profiles/user/{userId}`     | -                              | Service profile details  | Get service profile for a user                |
| POST   | `/api/service-profiles`                   | Service profile data           | Created service profile  | Create a service profile (admin only)         |
| PUT    | `/api/service-profiles/{profileId}`       | Service profile data           | Updated service profile  | Update a service profile (admin only)         |
| PATCH  | `/api/service-profiles/{profileId}/hours` | `{ "additionalHours": "..." }` | Updated service profile  | Update completed hours (admin only)           |
| GET    | `/api/service-profiles/overdue`           | -                              | List of overdue profiles | Get all overdue service profiles (admin only) |

## Service Tier Management

| Method | Endpoint                         | Request Body      | Response              | Description                        |
| ------ | -------------------------------- | ----------------- | --------------------- | ---------------------------------- |
| GET    | `/api/service-tiers`             | -                 | List of service tiers | Get all service tiers              |
| GET    | `/api/service-tiers/{tierId}`    | -                 | Service tier details  | Get a specific service tier        |
| GET    | `/api/service-tiers/name/{name}` | -                 | Service tier details  | Get service tier by name           |
| POST   | `/api/service-tiers`             | Service tier data | Created service tier  | Create a service tier (admin only) |
| PUT    | `/api/service-tiers/{tierId}`    | Service tier data | Updated service tier  | Update a service tier (admin only) |
| DELETE | `/api/service-tiers/{tierId}`    | -                 | 204 No Content        | Delete a service tier (admin only) |

## User Subscription Management

| Method | Endpoint                                     | Request Body                   | Response                          | Description                                   |
| ------ | -------------------------------------------- | ------------------------------ | --------------------------------- | --------------------------------------------- |
| GET    | `/api/subscriptions/user/{userId}`           | -                              | List of user subscriptions        | Get all subscriptions for a user              |
| GET    | `/api/subscriptions/user/{userId}/active`    | -                              | Active subscription               | Get active subscription for a user            |
| GET    | `/api/subscriptions/{subscriptionId}`        | -                              | Subscription details              | Get a specific subscription                   |
| POST   | `/api/subscriptions`                         | Subscription data              | Created subscription              | Create a subscription (admin only)            |
| PUT    | `/api/subscriptions/{subscriptionId}`        | Subscription data              | Updated subscription              | Update a subscription (admin only)            |
| PATCH  | `/api/subscriptions/{subscriptionId}/hours`  | `{ "additionalHours": "..." }` | Updated subscription              | Update hours used                             |
| PATCH  | `/api/subscriptions/{subscriptionId}/cancel` | -                              | 204 No Content                    | Cancel a subscription (admin only)            |
| GET    | `/api/subscriptions/active`                  | -                              | List of active subscriptions      | Get all active subscriptions (admin only)     |
| POST   | `/api/subscriptions/deactivate-expired`      | -                              | List of deactivated subscriptions | Deactivate expired subscriptions (admin only) |

## Cleanup Activity Management

| Method | Endpoint                                      | Request Body                     | Response                     | Description                                  |
| ------ | --------------------------------------------- | -------------------------------- | ---------------------------- | -------------------------------------------- |
| POST   | `/api/cleanup-activities`                     | Cleanup activity data            | Created cleanup activity     | Create a cleanup activity                    |
| GET    | `/api/cleanup-activities/{activityId}`        | -                                | Cleanup activity details     | Get a specific cleanup activity              |
| GET    | `/api/cleanup-activities/user`                | -                                | List of user's activities    | Get current user's cleanup activities        |
| GET    | `/api/cleanup-activities/user/{userId}`       | -                                | List of user's activities    | Get a user's cleanup activities (admin only) |
| GET    | `/api/cleanup-activities/status/{status}`     | -                                | List of activities by status | Get activities by status (admin only)        |
| GET    | `/api/cleanup-activities/date-range`          | Query params: startDate, endDate | List of activities in range  | Get activities in date range (admin only)    |
| PUT    | `/api/cleanup-activities/{activityId}`        | Updated activity data            | Updated cleanup activity     | Update a cleanup activity                    |
| POST   | `/api/cleanup-activities/{activityId}/review` | Review data                      | Reviewed cleanup activity    | Review a cleanup activity (admin only)       |

## Transcription Task Management

| Method | Endpoint                                           | Request Body            | Response                    | Description                              |
| ------ | -------------------------------------------------- | ----------------------- | --------------------------- | ---------------------------------------- |
| POST   | `/api/transcriptions`                              | Transcription task data | Created transcription task  | Create a transcription task              |
| GET    | `/api/transcriptions/{taskId}`                     | -                       | Transcription task details  | Get a specific transcription task        |
| GET    | `/api/transcriptions/user`                         | -                       | List of user's tasks        | Get current user's transcription tasks   |
| GET    | `/api/transcriptions/status/{status}`              | -                       | List of tasks by status     | Get tasks by status (admin only)         |
| GET    | `/api/transcriptions/document/{documentId}/latest` | -                       | Latest approved task        | Get latest approved task for a document  |
| PUT    | `/api/transcriptions/{taskId}`                     | Updated task data       | Updated transcription task  | Update a transcription task              |
| POST   | `/api/transcriptions/{taskId}/review`              | Review data             | Reviewed transcription task | Review a transcription task (admin only) |

## Payment Processing

| Method | Endpoint                                      | Request Body                    | Response                     | Description                        |
| ------ | --------------------------------------------- | ------------------------------- | ---------------------------- | ---------------------------------- |
| POST   | `/api/payments/create-payment-intent`         | Payment intent request          | Payment intent details       | Create a payment intent            |
| POST   | `/api/payments/create-subscription`           | Subscription request            | Subscription details         | Create a subscription              |
| POST   | `/api/payments/update-subscription`           | Subscription update request     | Updated subscription details | Update an existing subscription    |
| POST   | `/api/payments/create-checkout-session`       | Checkout session request        | Checkout session details     | Create a checkout session          |
| POST   | `/api/payments/create-customer-portal`        | Customer portal session request | Customer portal session URL  | Create a customer portal session   |
| GET    | `/api/payments/subscriptions/{userId}`        | -                               | List of user subscriptions   | Get all subscriptions for a user   |
| GET    | `/api/payments/subscriptions/{userId}/active` | -                               | Active subscription          | Get active subscription for a user |
| GET    | `/api/payments/subscription/{subscriptionId}` | -                               | Subscription details         | Get a specific subscription        |
| POST   | `/api/payments/webhook`                       | Stripe webhook payload          | Webhook processing result    | Handle Stripe webhook events       |

- `Content-Type: application/json` - Required for endpoints with request body
