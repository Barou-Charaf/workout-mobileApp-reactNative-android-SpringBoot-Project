# API Documentation

Base URL:

```text
http://localhost:9090
```

Protected endpoints require:

```http
Authorization: Bearer <jwt-token>
```

Swagger UI:

```text
http://localhost:9090/swagger-ui.html
```

## Authentication

### POST /api/auth/register

Request:

```json
{
  "fullName": "Alex Carter",
  "email": "alex@example.com",
  "password": "password123"
}
```

Response:

```json
{
  "token": "jwt-token",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "fullName": "Alex Carter",
    "email": "alex@example.com",
    "role": "USER",
    "createdAt": "2026-05-13T10:30:00"
  }
}
```

### POST /api/auth/login

Request:

```json
{
  "email": "alex@example.com",
  "password": "password123"
}
```

Response:

```json
{
  "token": "jwt-token",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "fullName": "Alex Carter",
    "email": "alex@example.com",
    "role": "USER",
    "createdAt": "2026-05-13T10:30:00"
  }
}
```

## Exercises

### GET /api/exercises

Response:

```json
[
  {
    "id": 1,
    "name": "Bench Press",
    "muscleGroup": "Chest",
    "description": "Barbell press from a flat bench.",
    "difficultyLevel": "Intermediate"
  }
]
```

### GET /api/exercises/{id}

Returns one exercise.

### POST /api/exercises

Request:

```json
{
  "name": "Squat",
  "muscleGroup": "Legs",
  "description": "Barbell back squat.",
  "difficultyLevel": "Intermediate"
}
```

### PUT /api/exercises/{id}

Uses the same body as create.

### DELETE /api/exercises/{id}

Returns `204 No Content`.

## Workout Plans

### GET /api/workout-plans

Returns plans owned by the current user.

### GET /api/workout-plans/{id}

Response:

```json
{
  "id": 1,
  "title": "Push Day",
  "description": "Chest, shoulders, triceps",
  "createdAt": "2026-05-13T11:00:00",
  "userId": 1,
  "exercises": [
    {
      "id": 7,
      "exerciseId": 1,
      "exerciseName": "Bench Press",
      "muscleGroup": "Chest",
      "sets": 4,
      "reps": 8,
      "weight": 80.0,
      "restTimeSeconds": 120
    }
  ]
}
```

### POST /api/workout-plans

Request:

```json
{
  "title": "Push Day",
  "description": "Chest, shoulders, triceps"
}
```

### PUT /api/workout-plans/{id}

Uses the same body as create.

### DELETE /api/workout-plans/{id}

Returns `204 No Content`.

## Workout Exercises

### POST /api/workout-plans/{planId}/exercises

Request:

```json
{
  "exerciseId": 1,
  "sets": 4,
  "reps": 8,
  "weight": 80.0,
  "restTimeSeconds": 120
}
```

### PUT /api/workout-exercises/{id}

Uses the same body as create.

### DELETE /api/workout-exercises/{id}

Returns `204 No Content`.

## Workout Sessions

### GET /api/sessions

Returns sessions owned by the current user.

### POST /api/sessions

Request:

```json
{
  "workoutPlanId": 1,
  "sessionDate": "2026-05-13",
  "durationMinutes": 65,
  "notes": "Strong top set.",
  "completed": true
}
```

Response:

```json
{
  "id": 1,
  "workoutPlanId": 1,
  "workoutPlanTitle": "Push Day",
  "sessionDate": "2026-05-13",
  "durationMinutes": 65,
  "notes": "Strong top set.",
  "completed": true
}
```

### PUT /api/sessions/{id}

Uses the same body as create.

### DELETE /api/sessions/{id}

Returns `204 No Content`.

## Progress

### GET /api/progress

Returns progress entries owned by the current user.

### POST /api/progress

Request:

```json
{
  "exerciseId": 1,
  "date": "2026-05-13",
  "weight": 82.5,
  "reps": 6,
  "sets": 4
}
```

Response:

```json
{
  "id": 1,
  "exerciseId": 1,
  "exerciseName": "Bench Press",
  "date": "2026-05-13",
  "weight": 82.5,
  "reps": 6,
  "sets": 4
}
```

### GET /api/progress/exercise/{exerciseId}

Returns progress entries for the current user and selected exercise.

## Error Response

```json
{
  "timestamp": "2026-05-13T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/exercises",
  "validationErrors": {
    "name": "must not be blank"
  }
}
```
