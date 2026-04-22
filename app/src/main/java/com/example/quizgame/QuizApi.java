package com.example.quizgame;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

public interface QuizApi {
    @GET("questions.json") // This is a placeholder, user can change to their API
    Call<List<Question>> getOnlineQuestions();
}