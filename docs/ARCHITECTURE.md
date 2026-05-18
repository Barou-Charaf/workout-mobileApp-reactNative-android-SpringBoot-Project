# Architecture

## Backend Clean Architecture

The backend follows a layered Spring Boot structure:

- `controller`: REST endpoints and HTTP status handling.
- `service`: business rules, current-user ownership checks, and orchestration.
- `repository`: Spring Data JPA database access.
- `entity`: JPA persistence models and relationships.
- `dto`: request and response contracts exposed to the Android app.
- `mapper`: conversion from entities to DTOs and DTOs to entities.
- `security`: JWT generation, JWT filter, Spring Security configuration.
- `exception`: global exception response handling.
- `config`: Swagger/OpenAPI configuration.

## Database Schema Explanation

### users

Stores app users. Every user has `ROLE_USER` by default.

Columns:

- `id`: primary key.
- `full_name`: user's display name.
- `email`: unique login email.
- `password`: BCrypt encoded password.
- `role`: enum value, currently `USER`.
- `created_at`: creation timestamp.

Relationships:

- One user has many workout plans.
- One user has many workout sessions.
- One user has many progress entries.

### exercises

Stores reusable exercise definitions.

Columns:

- `id`: primary key.
- `name`: exercise name.
- `muscle_group`: target muscle group.
- `description`: instructions or notes.
- `difficulty_level`: beginner, intermediate, advanced, or similar labels.

Relationships:

- One exercise can appear in many workout exercises.
- One exercise can have many progress entries.

### workout_plans

Stores user-owned plans.

Columns:

- `id`: primary key.
- `title`: plan name.
- `description`: plan notes.
- `created_at`: creation timestamp.
- `user_id`: owner foreign key.

Relationships:

- Many plans belong to one user.
- One plan has many workout exercises.
- One plan can be used by many workout sessions.

### workout_exercises

Join entity between workout plans and exercises, with workout prescription data.

Columns:

- `id`: primary key.
- `workout_plan_id`: foreign key.
- `exercise_id`: foreign key.
- `sets`: planned sets.
- `reps`: planned reps.
- `weight`: planned weight.
- `rest_time_seconds`: rest period.

### workout_sessions

Stores completed or planned workout sessions.

Columns:

- `id`: primary key.
- `user_id`: owner foreign key.
- `workout_plan_id`: selected plan foreign key.
- `session_date`: session date.
- `duration_minutes`: session duration.
- `notes`: session notes.
- `completed`: completion flag.

### progress_entries

Stores measurable exercise performance over time.

Columns:

- `id`: primary key.
- `user_id`: owner foreign key.
- `exercise_id`: tracked exercise foreign key.
- `date`: progress date.
- `weight`: lifted weight.
- `reps`: reps performed.
- `sets`: sets performed.

## Class Diagram Explanation

```mermaid
classDiagram
    User "1" --> "*" WorkoutPlan
    User "1" --> "*" WorkoutSession
    User "1" --> "*" Progress
    WorkoutPlan "1" --> "*" WorkoutExercise
    Exercise "1" --> "*" WorkoutExercise
    Exercise "1" --> "*" Progress
    WorkoutPlan "1" --> "*" WorkoutSession

    class User {
      Long id
      String fullName
      String email
      String password
      Role role
      LocalDateTime createdAt
    }

    class Exercise {
      Long id
      String name
      String muscleGroup
      String description
      String difficultyLevel
    }

    class WorkoutPlan {
      Long id
      String title
      String description
      LocalDateTime createdAt
    }

    class WorkoutExercise {
      Long id
      Integer sets
      Integer reps
      Double weight
      Integer restTimeSeconds
    }

    class WorkoutSession {
      Long id
      LocalDate sessionDate
      Integer durationMinutes
      String notes
      Boolean completed
    }

    class Progress {
      Long id
      LocalDate date
      Double weight
      Integer reps
      Integer sets
    }
```

## Android Architecture

The Android app keeps a simple native Java package structure:

- `activities`: one activity per screen.
- `adapters`: RecyclerView adapters for exercises, workout plans, and progress entries.
- `models`: Java model classes matching backend JSON DTOs.
- `api`: Retrofit service and client.
- `utils`: constants and JWT session storage.

`SessionManager` stores the JWT token in SharedPreferences. `RetrofitClient` attaches `Authorization: Bearer <token>` to protected API requests.
