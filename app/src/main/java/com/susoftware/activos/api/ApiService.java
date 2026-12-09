package com.susoftware.activos.api;

import com.susoftware.activos.models.Activo;
import com.susoftware.activos.models.LoginRequest;
import com.susoftware.activos.models.LoginResponse;
import retrofit2.http.Path;
import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {

    @POST("login")
    Call<LoginResponse> login(
            @Body LoginRequest request
    );

    @GET("activos")
    Call<List<Activo>> getActivos();

    @GET("activo/{id}")
    Call<Activo> getActivo(
            @Path("id") int id
    );

    @GET("buscar-activos/{texto}")
    Call<List<Activo>> buscarActivos(
            @Path("texto") String texto
    );
}