# Gym Workout Tracker

Full-stack gym workout tracker with a Java 17 Spring Boot backend and two mobile clients:

- `backend`: REST API with Spring Boot 3.3.5, Spring Web, Spring Data JPA, Spring Security, JWT, validation, Lombok, MySQL, email verification, Google auth support, Mistral AI workout generation, and Swagger/OpenAPI.
- `android`: native Android app built with Java and XML layouts, Retrofit, SharedPreferences JWT storage, RecyclerView, CardView, Material Components, and Google sign-in hooks.
- `react-native-mobile`: Expo React Native app with JavaScript, NativeWind/Tailwind styling, AsyncStorage JWT storage, responsive phone layouts, and the same core app features.

The backend runs on port `9090`.

## Features

- Email/password login with JWT authentication.
- Email verification code before normal registration.
- Google login support when Google OAuth client IDs are configured.
- Exercise CRUD with predefined muscle groups and difficulty levels.
- Workout plan creation from the user's own saved exercises.
- Add multiple exercises to each workout plan.
- Workout session tracking by selecting workout plan titles.
- Progress tracking by exercise.
- Mistral AI coach that can generate exercises, create a workout plan, and associate those exercises with the plan.
- Swagger UI for backend API testing.

## Project Structure

```text
backend/
  application-local.example.properties
  src/main/java/com/example/gymtracker/
    config/
    controller/
    dto/
    entity/
    exception/
    mapper/
    repository/
    security/
    service/
  src/main/resources/application.properties

android/
  app/src/main/java/com/example/gymtracker/
    activities/
    adapters/
    api/
    models/
    utils/
  app/src/main/res/layout/

react-native-mobile/
  App.js
  app.json
  package.json
  tailwind.config.js
  global.css

docs/
  API.md
  ARCHITECTURE.md
  SETUP.md

design/
  mockups/
```

## Requirements

- JDK 17
- Maven
- MySQL
- Android Studio
- Node.js LTS
- Expo Go for testing the React Native app on a phone

## Local Secrets

Do not put passwords, API keys, Gmail app passwords, or JWT secrets in tracked files.

Create your local backend config from the example:

```bash
cd backend
copy application-local.example.properties application-local.properties
```

Then edit `backend/application-local.properties` with your local values:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/gym_mobile_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password

app.jwt.secret=change-this-to-a-long-random-secret-at-least-32-characters
app.google.client-id=your-google-web-client-id.apps.googleusercontent.com
app.mistral.api-key=your_mistral_api_key

spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your_email@gmail.com
spring.mail.password=your_google_app_password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
app.email.dev-fallback-enabled=true
```

`backend/application-local.properties` is ignored by Git. The tracked `backend/src/main/resources/application.properties` only contains placeholders and environment-variable fallbacks.

## Backend Setup

1. Start MySQL.
2. Create the database manually, or let Spring Boot create it from the JDBC URL:

```sql
CREATE DATABASE gym_mobile_db;
```

3. Run the backend:

```bash
cd backend
mvn spring-boot:run
```

4. Open Swagger:

```text
http://localhost:9090/swagger-ui.html
```

To verify compilation without starting the server:

```bash
cd backend
mvn -q -DskipTests compile
```

## Native Android App

Open the `android` folder in Android Studio.

Useful details:

- Java 17 compatibility is enabled.
- `compileSdk` and `targetSdk` are `35`.
- `minSdk` is `24`.
- AndroidX is enabled in `android/gradle.properties`.
- Retrofit talks to the Spring Boot backend.
- JWT is stored with SharedPreferences.

For the Android emulator, backend localhost should be:

```text
http://10.0.2.2:9090/
```

For a physical Android phone, use your computer's Wi-Fi IP instead:

```text
http://YOUR_COMPUTER_WIFI_IP:9090/
```

## React Native App

Install and run:

```bash
cd react-native-mobile
npm install
npm start
```

This app is pinned to Expo SDK 54, React Native `0.81.5`, and React `19.1.0` so it works with the current Expo Go generation.

Backend URL behavior is handled in `react-native-mobile/App.js`:

- Web uses `http://localhost:9090/`.
- Android emulator should use `http://10.0.2.2:9090/`.
- A real phone should use your computer Wi-Fi IP, for example `http://192.168.1.35:9090/`.

If your phone cannot reach the backend, confirm:

- The backend is running on port `9090`.
- The phone and computer are on the same Wi-Fi.
- Windows Firewall allows Java/Spring Boot on port `9090`.
- The configured computer IP in `App.js` is current.

## Email Verification

Normal registration calls:

```text
POST /api/auth/register/request-code
POST /api/auth/register/verify
```

For Gmail SMTP, use a Google App Password, not your normal Gmail password.

If SMTP is not configured and `app.email.dev-fallback-enabled=true`, verification codes are printed in the backend console so local testing can continue.

## AI Coach

The AI coach endpoint uses Mistral through the backend:

```text
POST /api/ai/workout-plan
```

Set this in `backend/application-local.properties`:

```properties
app.mistral.api-key=your_mistral_api_key
```

The backend asks Mistral for a structured workout plan, creates missing exercises for the logged-in user, creates the workout plan, and attaches the generated exercises to that plan.

## Main API Groups

```text
POST   /api/auth/register/request-code
POST   /api/auth/register/verify
POST   /api/auth/register
POST   /api/auth/login
POST   /api/auth/google

GET    /api/exercises
GET    /api/exercises/{id}
POST   /api/exercises
PUT    /api/exercises/{id}
DELETE /api/exercises/{id}

GET    /api/workout-plans
GET    /api/workout-plans/{id}
POST   /api/workout-plans
PUT    /api/workout-plans/{id}
DELETE /api/workout-plans/{id}

POST   /api/workout-plans/{planId}/exercises
PUT    /api/workout-exercises/{id}
DELETE /api/workout-exercises/{id}

GET    /api/sessions
POST   /api/sessions
PUT    /api/sessions/{id}
DELETE /api/sessions/{id}

GET    /api/progress
POST   /api/progress
GET    /api/progress/exercise/{exerciseId}

POST   /api/ai/workout-plan
```

Protected endpoints require:

```text
Authorization: Bearer <jwt_token>
```

## Documentation

More detailed project notes are available in:

- `docs/API.md`
- `docs/ARCHITECTURE.md`
- `docs/SETUP.md`

## Git Safety

These local files are intentionally ignored:

- `backend/application-local.properties`
- `backend/mistral.properties`
- `android/local.properties`
- `.env`
- `.env.*`
- `*.local.properties`

If a real secret was ever committed before, rotate it before pushing to GitHub.
