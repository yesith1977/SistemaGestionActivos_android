package com.susoftware.activos.api;

import android.util.Log;

import com.susoftware.activos.BuildConfig;

import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.MediaType;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static Retrofit retrofit;

    // SOLO PRUEBAS
    private static final boolean SIMULAR_401 = false;

    public static Retrofit getClient() {

        if (retrofit == null) {

            OkHttpClient.Builder builder =
                    new OkHttpClient.Builder();

            if (BuildConfig.DEBUG && SIMULAR_401) {

                builder.addInterceptor(chain -> {

                    Request request = chain.request();

                    if (request.method().equals("GET")
                            && request.url().host().equals(
                            "activos.susoftware.net")
                            && request.url().encodedPath().equals(
                            "/api/activos")) {

                        Log.d(
                                "MOV_TEST_401",
                                "Simulando HTTP 401 en activos"
                        );

                        return new Response.Builder()
                                .request(request)
                                .protocol(Protocol.HTTP_1_1)
                                .code(401)
                                .message("Unauthorized")
                                .body(ResponseBody.create(
                                        MediaType.parse("application/json"),
                                        "{\"message\":\"Unauthenticated.\"}"
                                ))
                                .build();
                    }

                    return chain.proceed(request);
                });
            }

            retrofit = new Retrofit.Builder()
                    .baseUrl("https://activos.susoftware.net/api/")
                    .client(builder.build())
                    .addConverterFactory(
                            GsonConverterFactory.create()
                    )
                    .build();
        }

        return retrofit;
    }
}