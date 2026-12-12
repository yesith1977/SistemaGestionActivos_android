package com.susoftware.activos.api;

import com.susoftware.activos.models.Activo;
import com.susoftware.activos.models.Ciudad;
import com.susoftware.activos.models.Oficina;
import com.susoftware.activos.models.RegistroHistorial;
import com.susoftware.activos.models.LoginRequest;
import com.susoftware.activos.models.LoginResponse;
import com.susoftware.activos.models.MovimientoRequest;
import com.susoftware.activos.models.MovimientoResponse;
import com.susoftware.activos.models.TipoMovimiento;
import retrofit2.http.Path;
import retrofit2.http.Header;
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
    Call<List<Activo>> getActivos(
            @Header("Authorization") String authorization
    );

    @GET("activo/{id}")
    Call<Activo> getActivo(
            @Header("Authorization") String authorization,
            @Path("id") int id
    );

    @GET("activo/{id}/historial")
    Call<List<RegistroHistorial>> getHistorial(
            @Header("Authorization") String authorization,
            @Path("id") int id
    );

    @GET("buscar-activos/{texto}")
    Call<List<Activo>> buscarActivos(
            @Header("Authorization") String authorization,
            @Path("texto") String texto
    );

    @GET("movimientos")
    Call<List<TipoMovimiento>> getMovimientos(
            @Header("Authorization") String authorization
    );

    @GET("ciudades")
    Call<List<Ciudad>> getCiudades(
            @Header("Authorization") String authorization
    );

    @GET("oficinas/{idciu}")
    Call<List<Oficina>> getOficinas(
            @Header("Authorization") String authorization,
            @Path("idciu") int idciu
    );

    @POST("movimientos")
    Call<MovimientoResponse> guardarMovimiento(
            @Header("Authorization") String authorization,
            @Body MovimientoRequest movimiento
    );
}