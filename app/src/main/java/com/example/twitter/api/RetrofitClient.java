package com.example.twitter.api;

import com.example.twitter.BuildConfig;
import com.google.gson.GsonBuilder;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static final String X_API_BASE_URL = "https://api.x.com/2/";
    private static XApi xApi;

    public static XApi getXApi() {
        if (xApi == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(X_API_BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().create()))
                    .build();

            xApi = retrofit.create(XApi.class);
        }
        return xApi;
    }

    public static String getXAuth() {
        return "Bearer " + BuildConfig.X_BEARER_TOKEN;
    }
}