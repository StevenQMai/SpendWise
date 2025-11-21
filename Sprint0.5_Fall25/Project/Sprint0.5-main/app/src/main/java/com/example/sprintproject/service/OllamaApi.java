package com.example.sprintproject.service;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

/**
 * Retrofit interface for Groq API endpoints
 */
public interface OllamaApi {
    @POST("/openai/v1/chat/completions")
    Call<OllamaResponse> generateCompletion(
            @Header("Authorization") String authorization,
            @Body OllamaRequest request
    );
}
