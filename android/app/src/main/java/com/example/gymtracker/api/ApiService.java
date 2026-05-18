package com.example.gymtracker.api;

import com.example.gymtracker.models.AuthModels.AuthResponse;
import com.example.gymtracker.models.AuthModels.GoogleAuthRequest;
import com.example.gymtracker.models.AuthModels.LoginRequest;
import com.example.gymtracker.models.AuthModels.MessageResponse;
import com.example.gymtracker.models.AuthModels.RegisterRequest;
import com.example.gymtracker.models.AuthModels.VerifyRegisterRequest;
import com.example.gymtracker.models.AiModels.AiPlanRequest;
import com.example.gymtracker.models.Exercise;
import com.example.gymtracker.models.ProgressEntry;
import com.example.gymtracker.models.WorkoutExercise;
import com.example.gymtracker.models.WorkoutPlan;
import com.example.gymtracker.models.WorkoutSession;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    @POST("api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("api/auth/register/request-code")
    Call<MessageResponse> requestRegisterCode(@Body RegisterRequest request);

    @POST("api/auth/register/verify")
    Call<AuthResponse> verifyRegister(@Body VerifyRegisterRequest request);

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("api/auth/google")
    Call<AuthResponse> googleLogin(@Body GoogleAuthRequest request);

    @GET("api/exercises")
    Call<List<Exercise>> getExercises();

    @GET("api/exercises/{id}")
    Call<Exercise> getExercise(@Path("id") long id);

    @POST("api/exercises")
    Call<Exercise> createExercise(@Body Exercise exercise);

    @PUT("api/exercises/{id}")
    Call<Exercise> updateExercise(@Path("id") long id, @Body Exercise exercise);

    @DELETE("api/exercises/{id}")
    Call<Void> deleteExercise(@Path("id") long id);

    @GET("api/workout-plans")
    Call<List<WorkoutPlan>> getWorkoutPlans();

    @GET("api/workout-plans/{id}")
    Call<WorkoutPlan> getWorkoutPlan(@Path("id") long id);

    @POST("api/workout-plans")
    Call<WorkoutPlan> createWorkoutPlan(@Body WorkoutPlan request);

    @PUT("api/workout-plans/{id}")
    Call<WorkoutPlan> updateWorkoutPlan(@Path("id") long id, @Body WorkoutPlan request);

    @DELETE("api/workout-plans/{id}")
    Call<Void> deleteWorkoutPlan(@Path("id") long id);

    @POST("api/workout-plans/{planId}/exercises")
    Call<WorkoutExercise> addWorkoutExercise(@Path("planId") long planId, @Body WorkoutExercise request);

    @PUT("api/workout-exercises/{id}")
    Call<WorkoutExercise> updateWorkoutExercise(@Path("id") long id, @Body WorkoutExercise request);

    @DELETE("api/workout-exercises/{id}")
    Call<Void> deleteWorkoutExercise(@Path("id") long id);

    @GET("api/sessions")
    Call<List<WorkoutSession>> getSessions();

    @POST("api/sessions")
    Call<WorkoutSession> createSession(@Body WorkoutSession request);

    @PUT("api/sessions/{id}")
    Call<WorkoutSession> updateSession(@Path("id") long id, @Body WorkoutSession request);

    @DELETE("api/sessions/{id}")
    Call<Void> deleteSession(@Path("id") long id);

    @GET("api/progress")
    Call<List<ProgressEntry>> getProgress();

    @POST("api/progress")
    Call<ProgressEntry> createProgress(@Body ProgressEntry request);

    @GET("api/progress/exercise/{exerciseId}")
    Call<List<ProgressEntry>> getProgressByExercise(@Path("exerciseId") long exerciseId);

    @POST("api/ai/workout-plan")
    Call<WorkoutPlan> generateWorkoutPlan(@Body AiPlanRequest request);
}
