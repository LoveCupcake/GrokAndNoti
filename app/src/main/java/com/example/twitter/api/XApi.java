package com.example.twitter.api;

import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface XApi {
    @GET("tweets")
    Call<List<Tweet>> getTimeline(@Header("Authorization") String auth);

    @POST("tweets")
    Call<Tweet> postTweet(@Header("Authorization") String auth, @Body Map<String, String> tweet);
}