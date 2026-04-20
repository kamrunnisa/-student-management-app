package com.rtes.learnsphere;

import okhttp3.OkHttpClient;
import okhttp3.Interceptor;
import okhttp3.Response;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import androidx.annotation.RequiresApi;

import java.io.IOException;

public class ApiClient {
    // Simple configuration - you can change this to your actual server URL
    // Use your computer's IP address instead of localhost for real devices
    public static final String BASE_URL = "http://10.0.2.2/backend/";

    private static Retrofit retrofit;
    private static final String TAG = "ApiClient";

    public static Retrofit getClient() {
        return getClient(null);
    }

    public static Retrofit getClient(Context appContext) {
        try {
            Log.d(TAG, "Initializing API client with base URL: " + BASE_URL);;

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .retryOnConnectionFailure(true);

            if (appContext != null) {
                clientBuilder.addInterceptor(new Interceptor() {
                    @RequiresApi(api = Build.VERSION_CODES.GINGERBREAD)
                    @Override
                    public Response intercept(Chain chain) throws IOException {
                        Request original = chain.request();
                        try {
                            SessionManager sm = new SessionManager(appContext);
                            String token = sm.getToken();
                            if (token != null && !token.isEmpty()) {
                                Request withAuth = original.newBuilder()
                                        .addHeader("Authorization", "Bearer " + token)
                                        .build();
                                Log.d(TAG, "Added authorization header");
                                return chain.proceed(withAuth);
                            } else {
                                Log.w(TAG, "No authentication token available");
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error adding authorization header", e);
                        }
                        return chain.proceed(original);
                    }
                });
            }

            OkHttpClient client = clientBuilder.build();

            com.google.gson.Gson gson = new com.google.gson.GsonBuilder()
                    .setLenient()
                    .create();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .build();

            Log.d(TAG, "API client initialized successfully");
            return retrofit;

        } catch (Exception e) {
            Log.e(TAG, "Error initializing API client", e);
            throw new RuntimeException("Failed to initialize API client", e);
        }
    }
}