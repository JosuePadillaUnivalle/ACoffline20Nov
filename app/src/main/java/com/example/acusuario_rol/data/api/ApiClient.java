package com.example.acusuario_rol.data.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Cliente Retrofit configurado para consumir la API REST.
 * IMPORTANTE: Esta es la ÚNICA conexión externa de la app.
 * Flujo: Android → API REST (Somee) → SQL Server (Somee)
 * La app NUNCA se conecta directamente a SQL Server.
 */
public class ApiClient {
    
    private static final String BASE_URL = "http://demomoviljosue.somee.com/";
    private static ApiClient instance;
    private ApiService apiService;
    
    private ApiClient() {
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build();
        
        Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build();
        
        apiService = retrofit.create(ApiService.class);
    }
    
    public static synchronized ApiClient getInstance() {
        if (instance == null) {
            instance = new ApiClient();
        }
        return instance;
    }
    
    public ApiService getApiService() {
        return apiService;
    }
}

