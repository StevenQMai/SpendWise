package com.example.sprintproject.service;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.sprintproject.BuildConfig;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

/**
 * Service class for interacting with Groq API
 * Handles AI completion requests, title generation, and summary creation
 */
public class OllamaApiService {
    private static final String TAG = "OllamaApiService";
    private static final String BASE_URL = "https://api.groq.com/";
    
    // API key loaded from local.properties via BuildConfig
    private static final String API_KEY = BuildConfig.GROQ_API_KEY;
    
    // Authorization header prefix
    private static final String AUTH_BEARER = "Bearer ";
    
    // Available Groq models: llama-3.3-70b-versatile, llama-3.1-8b-instant, mixtral-8x7b-32768
    private static final String DEFAULT_MODEL = "llama-3.1-8b-instant";
    private static final int TIMEOUT_SECONDS = 30;

    private static OllamaApiService instance;
    private final OllamaApi api;

    private OllamaApiService() {
        // Configure logging
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        // Configure OkHttp client with timeouts
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build();

        // Build Retrofit instance
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        api = retrofit.create(OllamaApi.class);
    }

    public static synchronized OllamaApiService getInstance() {
        if (instance == null) {
            instance = new OllamaApiService();
        }
        return instance;
    }

    /**
     * Send a prompt to Groq and get AI response
     * @param prompt The prompt to send
     * @param callback Callback for result
     */
    public void sendPrompt(String prompt, ApiCallback callback) {
        OllamaRequest request = new OllamaRequest(DEFAULT_MODEL, prompt);
        
        api.generateCompletion(AUTH_BEARER + API_KEY, request)
                .enqueue(new Callback<OllamaResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<OllamaResponse> call, 
                                         @NonNull Response<OllamaResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            String aiResponse = response.body().getResponse();
                            Log.d(TAG, "AI Response received: " + aiResponse);
                            callback.onSuccess(aiResponse);
                        } else {
                            Log.e(TAG, "API Error: " + response.code());
                            callback.onError("API returned error code: "
                                    + response.code());
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<OllamaResponse> call,
                            @NonNull Throwable t) {
                        Log.e(TAG, "API Call Failed: " + t.getMessage());
                        callback.onError("Failed to connect to AI service: "
                                + t.getMessage());
                    }
                });
    }

    /**
     * Generate a conversation title based on first user message
     * @param firstMessage The first message
     * @param callback Callback for result
     */
    public void generateTitle(String firstMessage, TitleCallback callback) {
        String prompt = "Generate a short, descriptive title (maximum 5 words) "
                + "for a financial advice conversation that starts with: \""
                + firstMessage + "\". Return ONLY the title, nothing else.";
        
        OllamaRequest request = new OllamaRequest(DEFAULT_MODEL, prompt, 0.5);
        
        api.generateCompletion(AUTH_BEARER + API_KEY, request)
                .enqueue(new Callback<OllamaResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<OllamaResponse> call, 
                                         @NonNull Response<OllamaResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            String title = response.body().getResponse().trim();
                            // Clean up title (remove quotes, limit length)
                            title = title.replaceAll("(^\"|\"$)", "").trim();
                            if (title.length() > 50) {
                                title = title.substring(0, 47) + "...";
                            }
                            Log.d(TAG, "Generated title: " + title);
                            callback.onSuccess(title);
                        } else {
                            Log.e(TAG, "Title generation error: " + response.code());
                            callback.onError("Failed to generate title");
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<OllamaResponse> call,
                            @NonNull Throwable t) {
                        Log.e(TAG, "Title generation failed: " + t.getMessage());
                        callback.onError("Failed to generate title: "
                                + t.getMessage());
                    }
                });
    }
    
    /**
     * Generate a conversation title based on first user message and AI response
     * Creates more descriptive 3-6 word titles capturing conversation intent
     * @param userMessage The user's message
     * @param aiResponse The AI's response
     * @param callback Callback for result
     */
    public void generateTitleFromContext(String userMessage, String aiResponse,
                                         TitleCallback callback) {
        String prompt = "Generate a concise, descriptive title (3-6 words) "
                + "for a financial advice conversation.\n\n"
                + "User asked: \"" + userMessage + "\"\n\n"
                + "AI responded about: " + (aiResponse.length() > 200
                ? aiResponse.substring(0, 200) + "..." : aiResponse) + "\n\n"
                + "Return ONLY the title (3-6 words), nothing else. "
                + "Make it specific and helpful for identifying the conversation topic.";
        
        OllamaRequest request = new OllamaRequest(DEFAULT_MODEL, prompt, 0.5);
        
        api.generateCompletion("Bearer " + API_KEY, request)
                .enqueue(new Callback<OllamaResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<OllamaResponse> call, 
                                         @NonNull Response<OllamaResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            String title = response.body().getResponse().trim();
                            // Clean up title (remove quotes, limit length, ensure 3-6 words)
                            title = title.replaceAll("^\"|\"$", "").trim();
                            // Truncate to reasonable length if needed
                            if (title.length() > 60) {
                                title = title.substring(0, 57) + "...";
                            }
                            Log.d(TAG, "Generated contextual title: " + title);
                            callback.onSuccess(title);
                        } else {
                            Log.e(TAG, "Title generation error: " + response.code());
                            callback.onError("Failed to generate title");
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<OllamaResponse> call,
                            @NonNull Throwable t) {
                        Log.e(TAG, "Title generation failed: " + t.getMessage());
                        callback.onError("Failed to generate title: "
                                + t.getMessage());
                    }
                });
    }

    /**
     * Create a summary of conversation messages
     * @param conversationText The conversation text
     * @param callback Callback for result
     */
    public void createSummary(String conversationText, SummaryCallback callback) {
        String prompt = "Summarize the following financial advice conversation "
                + "in 2-3 sentences, "
                + "focusing on key topics and recommendations:\n\n"
                + conversationText;
        
        OllamaRequest request = new OllamaRequest(DEFAULT_MODEL, prompt, 0.3);
        
        api.generateCompletion(AUTH_BEARER + API_KEY, request)
                .enqueue(new Callback<OllamaResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<OllamaResponse> call, 
                                         @NonNull Response<OllamaResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            String summary = response.body().getResponse().trim();
                            Log.d(TAG, "Generated summary: " + summary);
                            callback.onSuccess(summary);
                        } else {
                            Log.e(TAG, "Summary generation error: "
                                    + response.code());
                            callback.onError("Failed to generate summary");
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<OllamaResponse> call,
                            @NonNull Throwable t) {
                        Log.e(TAG, "Summary generation failed: " + t.getMessage());
                        callback.onError("Failed to generate summary: "
                                + t.getMessage());
                    }
                });
    }

    // Callback interfaces
    public interface ApiCallback {
        /**
         * Called on success
         * @param response The response text
         */
        void onSuccess(String response);
        /**
         * Called on error
         * @param error Error message
         */
        void onError(String error);
    }

    public interface TitleCallback {
        /**
         * Called on success
         * @param title The title
         */
        void onSuccess(String title);
        /**
         * Called on error
         * @param error Error message
         */
        void onError(String error);
    }

    public interface SummaryCallback {
        /**
         * Called on success
         * @param summary The summary text
         */
        void onSuccess(String summary);
        /**
         * Called on error
         * @param error Error message
         */
        void onError(String error);
    }
}
