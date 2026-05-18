# Setup Instructions

## Requirements

- JDK 17.
- Maven 3.9 or newer.
- MySQL 8 or compatible.
- Android Studio with Android Gradle Plugin 8.7 support.
- Android emulator or device.

## Backend Setup

1. Open `backend/src/main/resources/application.properties`.
2. Set your MySQL credentials:

```properties
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

3. Replace the JWT secret with a long random value:

```properties
app.jwt.secret=change-this-secret-to-a-very-long-random-string-with-at-least-32-bytes
```

4. Start MySQL.
5. Run the backend:

```bash
cd backend
mvn spring-boot:run
```

The app uses `spring.jpa.hibernate.ddl-auto=update`, so Hibernate creates or updates tables automatically.

## Backend Java 17 Compatibility

The Maven build is pinned to Java 17:

```xml
<java.version>17</java.version>
```

The selected Spring Boot 3.3.x, Spring Security 6, Spring Data JPA, springdoc-openapi 2.6, Lombok, MySQL Connector/J, and JJWT 0.12.x dependencies are compatible with JDK 17.

## Android Setup

1. Open the `android` folder in Android Studio.
2. Sync Gradle.
3. Confirm the backend is running on your computer at port `9090`.
4. For Android emulator, keep:

```java
public static final String BASE_URL = "http://10.0.2.2:9090/";
```

5. For a physical Android device, replace `10.0.2.2` with your computer's LAN IP address, for example:

```java
public static final String BASE_URL = "http://192.168.1.50:9090/";
```

6. Run the app.

## Android Java 17 Compatibility

The Android app sets Java 17 source and target compatibility:

```gradle
compileOptions {
    sourceCompatibility JavaVersion.VERSION_17
    targetCompatibility JavaVersion.VERSION_17
}
```

Retrofit, OkHttp, AndroidX RecyclerView, CardView, AppCompat, and Material Components versions in `android/app/build.gradle` are compatible with the Android Gradle Plugin version used by the project.

## Test Flow

1. Register a user from the Android app.
2. Use Swagger or Postman to create a few exercises.
3. In the app, open Exercises to verify the list loads.
4. Create a workout plan in the app.
5. Use Swagger or Postman to add workout exercises to the plan.
6. Start a workout session from the app.
7. Log progress from the app.

## Useful Backend Commands

```bash
mvn clean test
mvn spring-boot:run
```

## Useful Android Commands

```bash
gradle assembleDebug
```

If you add a Gradle wrapper from Android Studio, Windows PowerShell can use:

```powershell
.\gradlew.bat assembleDebug
```
