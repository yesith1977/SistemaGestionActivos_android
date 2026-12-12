package com.susoftware.activos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.susoftware.activos.models.Activo;
import com.susoftware.activos.models.ActivoOrdering;
import com.susoftware.activos.models.Ciudad;
import com.susoftware.activos.models.Oficina;
import com.susoftware.activos.models.LoginRequest;
import com.susoftware.activos.models.LoginResponse;
import com.susoftware.activos.models.MovimientoRequest;
import com.susoftware.activos.models.MovimientoResponse;
import com.susoftware.activos.models.TipoMovimiento;

import org.junit.Test;

import java.io.IOException;
import java.util.List;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class LoginAndApiTest {

    @Test
    public void loginRequestIsSerializedWithCredentials() {
        LoginRequest request = new LoginRequest("admin@example.com", "secreto");

        String json = new Gson().toJson(request);

        assertTrue(json.contains("\"email\":\"admin@example.com\""));
        assertTrue(json.contains("\"password\":\"secreto\""));
    }

    @Test
    public void loginResponseIsParsed() {
        String json = "{\"success\":true,\"id\":7,"
                + "\"nombre\":\"Administrador\",\"email\":\"admin@example.com\","
                + "\"message\":\"Bienvenido\"}";

        LoginResponse response = new Gson().fromJson(json, LoginResponse.class);

        assertTrue(response.isSuccess());
        assertEquals(7, response.getId());
        assertEquals("Administrador", response.getNombre());
        assertEquals("admin@example.com", response.getEmail());
        assertEquals("Bienvenido", response.getMessage());
    }

    @Test
    public void loginResponseParsesFailureMessage() {
        LoginResponse response = new Gson().fromJson(
                "{\"success\":false,\"message\":\"Usuario no encontrado\"}",
                LoginResponse.class
        );

        assertTrue(!response.isSuccess());
        assertEquals("Usuario no encontrado", response.getMessage());
    }

    @Test
    public void apiLoginPostsRequestAndReturnsSuccess()
            throws IOException, InterruptedException {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse()
                    .setResponseCode(200)
                    .setBody("{\"success\":true,\"id\":7,"
                            + "\"nombre\":\"Administrador\",\"email\":\"admin@example.com\"}")
                    .addHeader("Content-Type", "application/json"));
            server.start();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(server.url("/api/"))
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            com.susoftware.activos.api.ApiService api =
                    retrofit.create(com.susoftware.activos.api.ApiService.class);

            retrofit2.Response<LoginResponse> result =
                    api.login(new LoginRequest("admin@example.com", "secreto"))
                            .execute();

            RecordedRequest request = server.takeRequest();
            assertEquals("/api/login", request.getPath());
            assertEquals("POST", request.getMethod());
            assertTrue(request.getBody().readUtf8().contains("admin@example.com"));
            assertTrue(result.isSuccessful());
            assertTrue(result.body() != null && result.body().isSuccess());
        }
    }

    @Test
    public void apiActivosReturnsAssetList() throws IOException, InterruptedException {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse()
                    .setResponseCode(200)
                    .setBody("[{\"idact\":1,\"rpm\":\"1800\",\"marca\":\"Dell\","
                            + "\"serial_sn\":\"ABC123\",\"responsable\":\"Juan\","
                            + "\"estado\":1}]")
                    .addHeader("Content-Type", "application/json"));
            server.start();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(server.url("/api/"))
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            com.susoftware.activos.api.ApiService api =
                    retrofit.create(com.susoftware.activos.api.ApiService.class);

            retrofit2.Response<List<Activo>> result =
                    api.getActivos("Bearer test-token").execute();
            RecordedRequest recordedRequest = server.takeRequest();

            assertEquals("Bearer test-token", recordedRequest.getHeader("Authorization"));
            assertTrue(result.isSuccessful());
            assertTrue(result.body() != null);
            assertEquals(1, result.body().size());
            assertEquals("Dell", result.body().get(0).getMarca());
        }
    }

    @Test
    public void newestAssetsAreOrderedByDescendingId() {
        List<Activo> activos = new Gson().fromJson(
                "[{\"ID\":1776,\"marca\":\"Medio\"},"
                        + "{\"ID\":1778,\"marca\":\"Nuevo\"},"
                        + "{\"ID\":1777,\"marca\":\"Antiguo\"}]",
                new com.google.gson.reflect.TypeToken<List<Activo>>() { }.getType()
        );

        List<Activo> ordenados = ActivoOrdering.newestFirst(activos);

        assertEquals(1778, ordenados.get(0).getIdact());
        assertEquals(1777, ordenados.get(1).getIdact());
        assertEquals(1776, ordenados.get(2).getIdact());
        assertEquals(3, activos.size());
    }

    @Test
    public void assetParsesLastMovementAndMovementCatalogEntry() {
        Gson gson = new Gson();
        Activo activo = gson.fromJson(
                "{\"idact\":1778,\"rpm\":\"24948\",\"marca\":\"HONEYWELL\","
                        + "\"ultimo_mov\":\"Traslado\","
                        + "\"fecha_ultimo_mov\":\"2026-12-01\","
                        + "\"ciudad_actual\":1,\"oficina_actual\":8,"
                        + "\"responsable_nombre\":\"Nombre Prueba\"}",
                Activo.class
        );
        TipoMovimiento movimiento = gson.fromJson(
                "{\"idmov\":2,\"movimiento\":\"Traslado\"}",
                TipoMovimiento.class
        );

        assertEquals("Traslado", activo.getUltimo_mov());
        assertEquals("2026-12-01", activo.getFecha_ultimo_mov());
        assertEquals(Integer.valueOf(1), activo.getCiudad_actual());
        assertEquals(Integer.valueOf(8), activo.getOficina_actual());
        assertEquals("Nombre Prueba", activo.getResponsableNombre());
        assertEquals(2, movimiento.getIdmov());
        assertEquals("Traslado", movimiento.toString());
    }

    @Test
    public void detectsRepeatedMovementByIdOrName() {
        List<TipoMovimiento> catalog = new Gson().fromJson(
                "[{\"idmov\":4,\"movimiento\":\"RECIBIDO\"},"
                        + "{\"idmov\":7,\"movimiento\":\"ENTREGADO/ENVIADO\"}]",
                new com.google.gson.reflect.TypeToken<List<TipoMovimiento>>() { }.getType()
        );

        assertTrue(TipoMovimiento.esMismoTipo("4", catalog.get(0), catalog));
        assertTrue(TipoMovimiento.esMismoTipo(
                "ENTREGADO/ENVIADO", catalog.get(1), catalog
        ));
        assertTrue(!TipoMovimiento.esMismoTipo("4", catalog.get(1), catalog));
    }

    @Test
    public void movementIdResolvesToCatalogName() {
        List<TipoMovimiento> catalog = new Gson().fromJson(
                "[{\"idmov\":11,\"movimiento\":\"INVENTARIO/INICIAL\"}]",
                new com.google.gson.reflect.TypeToken<List<TipoMovimiento>>() { }.getType()
        );

        assertEquals("INVENTARIO/INICIAL", TipoMovimiento.resolverNombre("11", catalog));
        assertEquals("Traslado", TipoMovimiento.resolverNombre("Traslado", catalog));
        assertTrue(TipoMovimiento.resolverNombre("99", catalog) == null);

        Activo activo = new Gson().fromJson(
                "{\"idact\":1778,\"rpm\":\"24948\",\"ultimo_mov\":11}",
                Activo.class
        );
        assertEquals("11", activo.getUltimo_mov());
        assertEquals("INVENTARIO/INICIAL", TipoMovimiento.resolverNombre(
                activo.getUltimo_mov(), catalog
        ));
    }

    @Test
    public void apiLoadsCitiesAndOfficesForSelectedCity() throws IOException, InterruptedException {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse()
                    .setResponseCode(200)
                    .setBody("[{\"idciu\":1,\"sigla\":\"BOG\",\"nombrec\":\"Bogota\"}]")
                    .addHeader("Content-Type", "application/json"));
            server.enqueue(new MockResponse()
                    .setResponseCode(200)
                    .setBody("[{\"oidofi\":8,\"oficina\":\"Sede Central\","
                            + "\"sigla\":\"SC\",\"direccion\":\"Centro\",\"idciu\":1}]")
                    .addHeader("Content-Type", "application/json"));
            server.start();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(server.url("/api/"))
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            com.susoftware.activos.api.ApiService api =
                    retrofit.create(com.susoftware.activos.api.ApiService.class);

            retrofit2.Response<List<Ciudad>> cities =
                    api.getCiudades("Bearer test-token").execute();
            RecordedRequest cityRequest = server.takeRequest();
            retrofit2.Response<List<Oficina>> offices =
                    api.getOficinas("Bearer test-token", 1).execute();
            RecordedRequest officeRequest = server.takeRequest();

            assertTrue(cities.isSuccessful());
            assertEquals("Bearer test-token", cityRequest.getHeader("Authorization"));
            assertEquals("/api/ciudades", cityRequest.getPath());
            assertEquals("Bogota", cities.body().get(0).getNombrec());
            assertTrue(offices.isSuccessful());
            assertEquals("Bearer test-token", officeRequest.getHeader("Authorization"));
            assertEquals("/api/oficinas/1", officeRequest.getPath());
            assertEquals("Sede Central", offices.body().get(0).getOficina());
            assertEquals("Sede Central", offices.body().get(0).toString());
        }
    }

    @Test
    public void apiLoadsMovementCatalog() throws IOException, InterruptedException {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse()
                    .setResponseCode(200)
                    .setBody("[{\"idmov\":2,\"movimiento\":\"Traslado\"}]")
                    .addHeader("Content-Type", "application/json"));
            server.start();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(server.url("/api/"))
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            com.susoftware.activos.api.ApiService api =
                    retrofit.create(com.susoftware.activos.api.ApiService.class);

            retrofit2.Response<List<TipoMovimiento>> result =
                    api.getMovimientos("Bearer test-token").execute();
            RecordedRequest recordedRequest = server.takeRequest();

            assertTrue(result.isSuccessful());
            assertEquals("Bearer test-token", recordedRequest.getHeader("Authorization"));
            assertEquals("/api/movimientos", recordedRequest.getPath());
            assertEquals("Traslado", result.body().get(0).getMovimiento());
        }
    }

    @Test
    public void loginResponseParsesSanctumToken() {
        LoginResponse response = new Gson().fromJson(
                "{\"success\":true,\"id\":7,\"token\":\"sanctum-token\"}",
                LoginResponse.class
        );

        assertEquals("sanctum-token", response.getToken());
    }

    @Test
    public void movementPostSendsBearerTokenAndDoesNotSendResponsible()
            throws IOException, InterruptedException {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse()
                    .setResponseCode(201)
                    .setBody("{\"success\":true,\"message\":\"Movimiento guardado\"}")
                    .addHeader("Content-Type", "application/json"));
            server.start();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(server.url("/api/"))
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            com.susoftware.activos.api.ApiService api =
                    retrofit.create(com.susoftware.activos.api.ApiService.class);
            MovimientoRequest request = new MovimientoRequest(
                    1778,
                    2,
                    "2026-12-01",
                    "Traslado de activo",
                    1,
                    8,
                    "Ana Pérez",
                    "123456789"
            );

            retrofit2.Response<MovimientoResponse> result = api.guardarMovimiento(
                    "Bearer sanctum-token",
                    request
            ).execute();

            RecordedRequest recordedRequest = server.takeRequest();
            String body = recordedRequest.getBody().readUtf8();
            assertTrue(result.isSuccessful());
            assertEquals("POST", recordedRequest.getMethod());
            assertEquals("/api/movimientos", recordedRequest.getPath());
            assertEquals("Bearer sanctum-token", recordedRequest.getHeader("Authorization"));
            assertTrue(body.contains("\"activo_id\":1778"));
            assertTrue(body.contains("\"tipo_movimiento\":2"));
            assertTrue(body.contains("\"fecha_movimiento\":\"2026-12-01\""));
            assertTrue(body.contains("\"observacion\":\"Traslado de activo\""));
            assertTrue(body.contains("\"ciudad\":1"));
            assertTrue(body.contains("\"oficina\":8"));
            assertTrue(body.contains("\"nombrere\":\"Ana Pérez\""));
            assertTrue(body.contains("\"guia\":\"123456789\""));
            assertTrue(!body.contains("responsable"));
        }
    }

    @Test
    public void movementRequestOmitsReceptionFieldsWhenNotApplicable() {
        MovimientoRequest request = new MovimientoRequest(
                1778,
                2,
                "2026-12-01",
                "Traslado de activo",
                null,
                null,
                null,
                null
        );

        String json = new Gson().toJson(request);

        assertTrue(!json.contains("nombrere"));
        assertTrue(!json.contains("\"guia\""));
    }
}