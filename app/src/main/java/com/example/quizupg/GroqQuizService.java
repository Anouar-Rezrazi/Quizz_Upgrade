package com.example.quizupg;

import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GroqQuizService {

    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    
    private static final OkHttpClient httpClient = new OkHttpClient();
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Gson gson = new Gson();

    public interface QuizCallback {
        void onSuccess(List<QuestionModel> questions);
        void onError(Throwable t);
    }

    public static void generateQuiz(String topic, QuizCallback callback) {
        Log.d("GroqQuizService", "Starting quiz generation for topic: " + topic);
        
        if (BuildConfig.GROQ_API_KEY == null || BuildConfig.GROQ_API_KEY.isEmpty()) {
            callback.onError(new Exception("Groq API Key is missing! Add 'groq.api.key=YOUR_KEY' to local.properties"));
            return;
        }

        executor.execute(() -> {
            try {
                String prompt = "Generate 5 trivia questions about '" + topic + "'. " +
                        "Return ONLY a clean JSON array. " +
                        "Each object must have 'question' (string), 'options' (array of 4 strings), and 'answerIndex' (integer 0-3). " +
                        "Do not include markdown formatting like ```json.";

                Log.d("GroqQuizService", "Sending prompt: " + prompt);

                // Build request body
                JsonObject messageObj = new JsonObject();
                messageObj.addProperty("role", "user");
                messageObj.addProperty("content", prompt);

                JsonObject requestBody = new JsonObject();
                requestBody.addProperty("model", "llama-3.1-8b-instant");
                requestBody.add("messages", gson.toJsonTree(new Object[]{messageObj}));
                requestBody.addProperty("temperature", 0.7);
                requestBody.addProperty("max_tokens", 1024);

                String jsonBody = gson.toJson(requestBody);
                Log.d("GroqQuizService", "Request body: " + jsonBody);

                // Make HTTP request
                Request request = new Request.Builder()
                        .url(GROQ_API_URL)
                        .addHeader("Authorization", "Bearer " + BuildConfig.GROQ_API_KEY)
                        .addHeader("Content-Type", "application/json")
                        .post(RequestBody.create(jsonBody, MediaType.parse("application/json")))
                        .build();

                Response response = httpClient.newCall(request).execute();

                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "Unknown error";
                    Log.e("GroqQuizService", "API Error: " + response.code() + " - " + errorBody);
                    callback.onError(new Exception("Groq API Error: " + response.code() + " - " + errorBody));
                    return;
                }

                String responseBody = response.body().string();
                Log.d("GroqQuizService", "Received response: " + responseBody);

                // Parse response
                JsonObject responseJson = gson.fromJson(responseBody, JsonObject.class);
                String content = responseJson.getAsJsonArray("choices")
                        .get(0).getAsJsonObject()
                        .getAsJsonObject("message")
                        .get("content").getAsString();

                Log.d("GroqQuizService", "Extracted content: " + content);

                // Clean response
                String jsonText = content.replace("```json", "").replace("```", "").trim();

                java.lang.reflect.Type listType = new TypeToken<ArrayList<QuestionModel>>(){}.getType();
                List<QuestionModel> questions = gson.fromJson(jsonText, listType);

                if (questions != null && !questions.isEmpty()) {
                    Log.d("GroqQuizService", "Successfully parsed " + questions.size() + " questions");
                    callback.onSuccess(questions);
                } else {
                    callback.onError(new Exception("Parsed question list is empty"));
                }

            } catch (IOException e) {
                Log.e("GroqQuizService", "Network error", e);
                callback.onError(new Exception("Network error: " + e.getMessage(), e));
            } catch (Exception e) {
                Log.e("GroqQuizService", "Error generating quiz", e);
                callback.onError(e);
            }
        });
    }
}
