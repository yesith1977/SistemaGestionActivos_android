package com.susoftware.activos;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import android.content.Intent;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;
import com.susoftware.activos.api.ApiClient;
import com.susoftware.activos.api.ApiService;
import com.susoftware.activos.models.Activo;
import com.susoftware.activos.models.Ciudad;
import com.susoftware.activos.models.MovimientoRequest;
import com.susoftware.activos.models.MovimientoResponse;
import com.susoftware.activos.models.Oficina;
import com.susoftware.activos.models.TipoMovimiento;

import java.io.IOException;
import java.text.Collator;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovimientoActivity extends SesionActivity {

    private TextInputLayout tilActivo;
    private TextInputLayout tilTipo;
    private TextInputLayout tilCiudadDestino;
    private TextInputLayout tilDestino;
    private TextInputLayout tilFecha;
    private TextInputLayout tilObservaciones;
    private TextInputLayout tilNombreRecibe;
    private TextInputLayout tilGuia;
    private EditText txtActivo;
    private AutoCompleteTextView txtTipo;
    private AutoCompleteTextView txtCiudadDestino;
    private AutoCompleteTextView txtDestino;
    private EditText txtFecha;
    private EditText txtObservaciones;
    private EditText txtNombreRecibe;
    private EditText txtGuia;
    private TextView txtUltimoMovimiento;
    private MaterialCardView cardUltimoMovimiento;
    private Button btnGuardar;
    private View layoutDatosRecepcion;
    private final Handler rpmSearchHandler = new Handler(Looper.getMainLooper());
    private final Runnable automaticRpmSearch = () -> validarRpm(false);
    private int rpmRequestVersion = 0;
    private int officeRequestVersion = 0;
    private Ciudad selectedDestinationCity;
    private Oficina selectedDestinationOffice;
    private TipoMovimiento selectedMovementType;
    private boolean userChangedDestination;
    private boolean citiesLoaded;
    private boolean officesLoaded;
    private List<TipoMovimiento> tiposMovimiento;
    private Activo ultimoActivoConsultado;
    private final Calendar selectedMovementDate = Calendar.getInstance();
    private boolean formularioGuardado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movimiento);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.movement_screen_title);
        }

        tilActivo = findViewById(R.id.tilActivo);
        tilTipo = findViewById(R.id.tilTipo);
        tilCiudadDestino = findViewById(R.id.tilCiudadDestino);
        tilDestino = findViewById(R.id.tilDestino);
        tilFecha = findViewById(R.id.tilFecha);
        tilObservaciones = findViewById(R.id.tilObservaciones);
        tilNombreRecibe = findViewById(R.id.tilNombreRecibe);
        tilGuia = findViewById(R.id.tilGuia);

        txtActivo = findViewById(R.id.txtActivo);
        txtTipo = findViewById(R.id.txtTipo);
        txtCiudadDestino = findViewById(R.id.txtCiudadDestino);
        txtDestino = findViewById(R.id.txtDestino);
        txtFecha = findViewById(R.id.txtFecha);
        txtObservaciones = findViewById(R.id.txtObservaciones);
        txtNombreRecibe = findViewById(R.id.txtNombreRecibe);
        txtGuia = findViewById(R.id.txtGuia);
        layoutDatosRecepcion = findViewById(R.id.layoutDatosRecepcion);
        txtUltimoMovimiento = findViewById(R.id.txtUltimoMovimiento);
        cardUltimoMovimiento = findViewById(R.id.cardUltimoMovimiento);

        txtTipo.setOnClickListener(v -> txtTipo.showDropDown());
        txtTipo.setOnItemClickListener((parent, view, position, id) -> {
            selectedMovementType = (TipoMovimiento) parent.getItemAtPosition(position);
            if (esMovimientoRepetido(ultimoActivoConsultado, selectedMovementType)) {
                bloquearMovimientoRepetido(selectedMovementType);
                return;
            }
            tilTipo.setError(null);
            actualizarDisponibilidadCombos();
            actualizarVisibilidadDatosRecepcion();
        });
        cargarTiposMovimiento();

        txtCiudadDestino.setOnClickListener(v -> txtCiudadDestino.showDropDown());
        txtCiudadDestino.setOnItemClickListener((parent, view, position, id) -> {
            userChangedDestination = true;
            selectedDestinationCity = (Ciudad) parent.getItemAtPosition(position);
            tilCiudadDestino.setError(null);
            cargarOficinasDestino(selectedDestinationCity.getIdciu(), null, null, 0);
        });
        txtDestino.setOnClickListener(v -> txtDestino.showDropDown());
        txtDestino.setOnItemClickListener((parent, view, position, id) -> {
            userChangedDestination = true;
            selectedDestinationOffice = (Oficina) parent.getItemAtPosition(position);
            tilDestino.setError(null);
        });
        cargarCiudades();

        actualizarFechaVisible();
        txtFecha.setOnClickListener(v -> showDatePicker());
        tilFecha.setEndIconOnClickListener(v -> showDatePicker());

        txtActivo.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                rpmSearchHandler.removeCallbacks(automaticRpmSearch);
                rpmRequestVersion++;
                ultimoActivoConsultado = null;
                userChangedDestination = false;
                selectedDestinationCity = null;
                selectedDestinationOffice = null;
                officesLoaded = false;
                tilActivo.setError(null);
                tilActivo.setHelperText(null);
                cardUltimoMovimiento.setVisibility(View.GONE);
                txtCiudadDestino.setText("", false);
                txtDestino.setText("", false);
                txtDestino.setAdapter(null);
                actualizarDisponibilidadCombos();
                btnGuardar.setEnabled(!formularioGuardado);
                if (!s.toString().trim().isEmpty()) {
                    rpmSearchHandler.postDelayed(automaticRpmSearch, 600);
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        btnGuardar = findViewById(R.id.btnGuardarMovimiento);
        btnGuardar.setOnClickListener(v -> validateForm());
        Button btnNuevo = findViewById(R.id.btnNuevoMovimiento);
        btnNuevo.setOnClickListener(v -> limpiarFormulario());
    }

    private void cargarTiposMovimiento() {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        SharedPreferences prefs = getSharedPreferences("MOV", MODE_PRIVATE);

        String token = prefs.getString("token", "");

        apiService.getMovimientos(
                "Bearer " + token
        ).enqueue(new Callback<List<TipoMovimiento>>() {
            @Override
            public void onResponse(
                    Call<List<TipoMovimiento>> call,
                    Response<List<TipoMovimiento>> response
            ) {
                // Comprobar si el token ha caducado o es inválido
                if (manejarSesionCaducada(response.code(), token)) {
                    return;
                }

                if (!response.isSuccessful() || response.body() == null
                        || response.body().isEmpty()) {
                    tilTipo.setError(getString(R.string.movement_types_load_error));
                    return;
                }

                tiposMovimiento = response.body();
                List<TipoMovimiento> tiposVisibles = new ArrayList<>();
                for (TipoMovimiento tipo : tiposMovimiento) {
                    String nombre = tipo.getMovimiento();
                    if (nombre == null || !getString(
                            R.string.movement_type_initial_inventory
                    ).equalsIgnoreCase(nombre.trim())) {
                        tiposVisibles.add(tipo);
                    }
                }
                if (tiposVisibles.isEmpty()) {
                    tilTipo.setError(getString(R.string.movement_types_load_error));
                    return;
                }

                Collator collator = Collator.getInstance(Locale.forLanguageTag("es-CO"));
                Collections.sort(tiposVisibles, (left, right) -> {
                    String leftName = left.getMovimiento();
                    String rightName = right.getMovimiento();
                    if (leftName == null) {
                        return rightName == null ? 0 : 1;
                    }
                    if (rightName == null) {
                        return -1;
                    }
                    return collator.compare(leftName.trim(), rightName.trim());
                });

                ArrayAdapter<TipoMovimiento> typeAdapter = new ArrayAdapter<>(
                        MovimientoActivity.this,
                        android.R.layout.simple_list_item_1,
                        tiposVisibles
                );
                txtTipo.setAdapter(typeAdapter);
                actualizarDisponibilidadCombos();
                tilTipo.setError(null);
                if (ultimoActivoConsultado != null) {
                    mostrarUltimoMovimiento(ultimoActivoConsultado);
                    if (esActivoDadoDeBaja(ultimoActivoConsultado)) {
                        bloquearActivoDadoDeBaja();
                    }
                }
            }

            @Override
            public void onFailure(Call<List<TipoMovimiento>> call, Throwable t) {
                tilTipo.setError(getString(R.string.movement_types_load_error));
                Toast.makeText(
                        MovimientoActivity.this,
                        getString(R.string.movement_network_error, t.getMessage()),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void showDatePicker() {
        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedMovementDate.set(year, month, dayOfMonth);
                    actualizarFechaVisible();
                },
                selectedMovementDate.get(Calendar.YEAR),
                selectedMovementDate.get(Calendar.MONTH),
                selectedMovementDate.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void actualizarFechaVisible() {
        txtFecha.setText(DateFormat.getDateInstance(DateFormat.MEDIUM)
                .format(selectedMovementDate.getTime()));
    }

    private void validateForm() {
        tilActivo.setError(null);
        tilActivo.setHelperText(null);
        tilTipo.setError(null);
        tilCiudadDestino.setError(null);
        tilDestino.setError(null);
        tilFecha.setError(null);
        tilObservaciones.setError(null);
        tilNombreRecibe.setError(null);
        tilGuia.setError(null);

        boolean valid = true;
        valid &= requireValue(txtActivo, tilActivo);
        valid &= requireValue(txtTipo, tilTipo);
        valid &= requireValue(txtObservaciones, tilObservaciones);
        if (selectedMovementType == null) {
            tilTipo.setError(getString(R.string.movement_required_field));
            valid = false;
        }
        if (esMovimientoEntregadoEnviado()) {
            valid &= requireValue(txtCiudadDestino, tilCiudadDestino);
            valid &= requireValue(txtDestino, tilDestino);
            if (selectedDestinationCity == null) {
                tilCiudadDestino.setError(getString(R.string.movement_required_field));
                valid = false;
            }
            if (selectedDestinationOffice == null) {
                tilDestino.setError(getString(R.string.movement_required_field));
                valid = false;
            }
        }
        if (requiereDatosRecepcion()) {
            valid &= requireValue(txtNombreRecibe, tilNombreRecibe);
            valid &= requireValue(txtGuia, tilGuia);
        }
        valid &= requireValue(txtFecha, tilFecha);

        if (valid) {
            rpmSearchHandler.removeCallbacks(automaticRpmSearch);
            validarRpm(true);
        }
    }

    private void validarRpm(boolean showSaveNotice) {
        String rpm = txtActivo.getText().toString().trim();
        final int requestVersion = ++rpmRequestVersion;
        if (rpm.isEmpty()) {
            tilActivo.setError(getString(R.string.movement_required_field));
            cardUltimoMovimiento.setVisibility(View.GONE);
            return;
        }
        btnGuardar.setEnabled(false);

        SharedPreferences prefs =
                getSharedPreferences("MOV", MODE_PRIVATE);

        String token = prefs.getString("token", "");

        ApiService apiService =
                ApiClient.getClient().create(ApiService.class);

        apiService.buscarActivos(
                "Bearer " + token,
                rpm
        ).enqueue(new Callback<List<Activo>>() {
            @Override
            public void onResponse(
                    Call<List<Activo>> call,
                    Response<List<Activo>> response
            ) {
                if (manejarSesionCaducada(response.code(), token)) {
                    return;
                }

                if (requestVersion != rpmRequestVersion
                        || !rpm.equals(txtActivo.getText().toString().trim())) {
                    return;
                }
                btnGuardar.setEnabled(!formularioGuardado);
                if (!response.isSuccessful() || response.body() == null) {
                    tilActivo.setError(getString(R.string.movement_rpm_validation_failed));
                    cardUltimoMovimiento.setVisibility(View.GONE);
                    return;
                }

                Activo matchingAsset = null;
                for (Activo activo : response.body()) {
                    if (activo.getRpm() != null
                            && activo.getRpm().trim().equalsIgnoreCase(rpm)) {
                        matchingAsset = activo;
                        break;
                    }
                }

                if (matchingAsset == null) {
                    tilActivo.setError(getString(R.string.movement_rpm_not_found));
                    cardUltimoMovimiento.setVisibility(View.GONE);
                    return;
                }

                if (esActivoDadoDeBaja(matchingAsset)) {
                    bloquearActivoDadoDeBaja();
                    return;
                }
                if (showSaveNotice
                        && esMovimientoRepetido(matchingAsset, selectedMovementType)) {
                    bloquearMovimientoRepetido(selectedMovementType);
                    return;
                }

                tilActivo.setHelperText(getString(
                        R.string.movement_rpm_valid,
                        matchingAsset.getMarca() == null ? "" : matchingAsset.getMarca()
                ));
                ultimoActivoConsultado = matchingAsset;
                mostrarUltimoMovimiento(matchingAsset);
                cardUltimoMovimiento.setVisibility(View.VISIBLE);
                cargarUbicacionActual(matchingAsset.getIdact(), rpm, requestVersion);
                if (showSaveNotice) {
                    guardarMovimiento(matchingAsset);
                }
            }

            @Override
            public void onFailure(Call<List<Activo>> call, Throwable t) {
                if (requestVersion != rpmRequestVersion
                        || !rpm.equals(txtActivo.getText().toString().trim())) {
                    return;
                }
                btnGuardar.setEnabled(!formularioGuardado);
                tilActivo.setError(getString(R.string.movement_rpm_validation_failed));
                cardUltimoMovimiento.setVisibility(View.GONE);
                Toast.makeText(
                        MovimientoActivity.this,
                        getString(R.string.movement_network_error, t.getMessage()),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void guardarMovimiento(Activo activo) {
        String token = getSharedPreferences("MOV", MODE_PRIVATE)
                .getString("token", "");
        if (token == null || token.trim().isEmpty()) {
            btnGuardar.setEnabled(!formularioGuardado);
            Toast.makeText(
                    this,
                    R.string.movement_auth_token_missing,
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        Integer ciudad = esMovimientoEntregadoEnviado()
                ? selectedDestinationCity.getIdciu()
                : null;
        Integer oficina = esMovimientoEntregadoEnviado()
                ? selectedDestinationOffice.getOidofi()
                : null;
        String fechaMovimiento = new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                .format(selectedMovementDate.getTime());
        MovimientoRequest request = new MovimientoRequest(
                activo.getIdact(),
                selectedMovementType.getIdmov(),
                fechaMovimiento,
                txtObservaciones.getText().toString().trim(),
                ciudad,
                oficina,
                requiereDatosRecepcion() ? txtNombreRecibe.getText().toString().trim() : null,
                requiereDatosRecepcion() ? txtGuia.getText().toString().trim() : null
        );

        btnGuardar.setEnabled(false);
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.guardarMovimiento("Bearer " + token.trim(), request)
                .enqueue(new Callback<MovimientoResponse>() {
                    @Override
                    public void onResponse(
                            Call<MovimientoResponse> call,
                            Response<MovimientoResponse> response
                    ) {
                        if (manejarSesionCaducada(response.code(), token)) {
                            return;
                        }

                        btnGuardar.setEnabled(!formularioGuardado);
                        MovimientoResponse result = response.body();
                        if (response.isSuccessful() && result != null
                                && result.isSuccess()) {
                            formularioGuardado = true;
                            txtActivo.setText("");
                            actualizarEstadoCampos();
                            Toast.makeText(
                                    MovimientoActivity.this,
                                    result.getMessage() == null
                                            ? getString(R.string.movement_save_success)
                                            : result.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }
                        String errorDetail = result == null ? null : result.getMessage();
                        if ((errorDetail == null || errorDetail.trim().isEmpty())
                                && response.errorBody() != null) {
                            try {
                                errorDetail = response.errorBody().string();
                            } catch (IOException e) {
                                errorDetail = null;
                            }
                        }
                        if (errorDetail == null || errorDetail.trim().isEmpty()) {
                            errorDetail = getString(
                                    R.string.movement_save_failed,
                                    response.code(),
                                    response.message()
                            );
                        }
                        Toast.makeText(
                                MovimientoActivity.this,
                                errorDetail,
                                Toast.LENGTH_LONG
                        ).show();
                    }

                    @Override
                    public void onFailure(Call<MovimientoResponse> call, Throwable t) {
                        btnGuardar.setEnabled(!formularioGuardado);
                        Toast.makeText(
                                MovimientoActivity.this,
                                getString(R.string.movement_save_network_error, t.getMessage()),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void mostrarUltimoMovimiento(Activo activo) {
        String lastMovement = activo.getUltimo_mov();
        String movementName;
        if (lastMovement == null || lastMovement.trim().isEmpty()) {
            movementName = getString(R.string.movement_last_none);
        } else {
            movementName = TipoMovimiento.resolverNombre(lastMovement, tiposMovimiento);
            if (movementName == null || movementName.trim().isEmpty()) {
                movementName = getString(R.string.movement_name_unavailable);
            }
        }
        String movementDate = activo.getFecha_ultimo_mov();
        txtUltimoMovimiento.setText(getString(
                R.string.movement_last_format,
                movementName,
                movementDate == null || movementDate.trim().isEmpty()
                        ? getString(R.string.movement_date_unknown)
                        : movementDate
        ));
    }

    private boolean esMovimientoRepetido(Activo activo, TipoMovimiento tipoSeleccionado) {
        if (activo == null || tipoSeleccionado == null
                || tipoSeleccionado.getMovimiento() == null) {
            return false;
        }
        String nombreTipo = tipoSeleccionado.getMovimiento().trim();
        boolean esTipoControlado = getString(R.string.movement_type_received)
                .equalsIgnoreCase(nombreTipo)
                || getString(R.string.movement_type_delivery_sent)
                        .equalsIgnoreCase(nombreTipo);
        return esTipoControlado && TipoMovimiento.esMismoTipo(
                activo.getUltimo_mov(),
                tipoSeleccionado,
                tiposMovimiento
        );
    }

    private void bloquearMovimientoRepetido(TipoMovimiento tipo) {
        String nombre = tipo == null ? "" : tipo.getMovimiento();
        String error = getString(R.string.movement_already_has_type, nombre);
        selectedMovementType = null;
        txtTipo.setText("", false);
        tilTipo.setError(error);
        Toast.makeText(this, error, Toast.LENGTH_LONG).show();
        actualizarDisponibilidadCombos();
        actualizarVisibilidadDatosRecepcion();
    }

    private boolean esActivoDadoDeBaja(Activo activo) {
        String ultimoMovimiento = activo.getUltimo_mov();
        if (ultimoMovimiento == null || ultimoMovimiento.trim().isEmpty()) {
            return false;
        }

        String nombreMovimiento = TipoMovimiento.resolverNombre(
                ultimoMovimiento,
                tiposMovimiento
        );
        if (nombreMovimiento == null || nombreMovimiento.trim().isEmpty()) {
            nombreMovimiento = ultimoMovimiento;
        }
        return getString(R.string.movement_type_decommissioned)
                .equalsIgnoreCase(nombreMovimiento.trim());
    }

    private void bloquearActivoDadoDeBaja() {
        Toast.makeText(
                this,
                R.string.movement_asset_decommissioned,
                Toast.LENGTH_LONG
        ).show();
        txtActivo.setText("");
        tilActivo.setError(getString(R.string.movement_asset_decommissioned));
    }

    private void cargarUbicacionActual(int assetId, String rpm, int requestVersion) {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        SharedPreferences prefs =
                getSharedPreferences("MOV", MODE_PRIVATE);

        String token = prefs.getString("token", "");

        apiService.getActivo(
                "Bearer " + token,
                assetId
        ).enqueue(new Callback<Activo>() {
            @Override
            public void onResponse(Call<Activo> call, Response<Activo> response) {
                if (manejarSesionCaducada(response.code(), token)) {
                    return;
                }

                if (!esBusquedaRpmActual(rpm, requestVersion)) {
                    return;
                }
                Activo detalle = response.body();
                if (!response.isSuccessful() || detalle == null
                        || detalle.getCiudad_actual() == null
                        || detalle.getOficina_actual() == null) {
                    marcarUbicacionActualNoEncontrada();
                    return;
                }
                seleccionarUbicacionActualEnCombos(
                        detalle.getCiudad_actual(),
                        detalle.getOficina_actual(),
                        rpm,
                        requestVersion
                );
            }

            @Override
            public void onFailure(Call<Activo> call, Throwable t) {
                if (esBusquedaRpmActual(rpm, requestVersion)) {
                    marcarUbicacionActualNoEncontrada();
                }
            }
        });
    }

    private void seleccionarUbicacionActualEnCombos(
            int cityId,
            int officeId,
            String rpm,
            int requestVersion
    ) {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        SharedPreferences prefs =
                getSharedPreferences("MOV", MODE_PRIVATE);

        String token = prefs.getString("token", "");

        apiService.getCiudades(
                "Bearer " + token
        ).enqueue(new Callback<List<Ciudad>>() {
            @Override
            public void onResponse(
                    Call<List<Ciudad>> call,
                    Response<List<Ciudad>> response

            ) {
                // Comprobar si la sesión caducó
                if (manejarSesionCaducada(response.code(), token)) {
                    return;
                }

                if (!esBusquedaRpmActual(rpm, requestVersion) || userChangedDestination) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    for (Ciudad ciudad : response.body()) {
                        if (ciudad.getIdciu() == cityId) {
                            selectedDestinationCity = ciudad;
                            selectedDestinationOffice = null;
                            txtCiudadDestino.setText(ciudad.toString(), false);
                            tilCiudadDestino.setError(null);
                            cargarOficinasDestino(cityId, officeId, rpm, requestVersion);
                            return;
                        }
                    }
                }
                marcarUbicacionActualNoEncontrada();
            }

            @Override
            public void onFailure(Call<List<Ciudad>> call, Throwable t) {
                if (esBusquedaRpmActual(rpm, requestVersion) && !userChangedDestination) {
                    marcarUbicacionActualNoEncontrada();
                }
            }
        });
    }

    private void marcarUbicacionActualNoEncontrada() {
        tilCiudadDestino.setError(getString(R.string.movement_current_location_not_found));
        tilDestino.setError(getString(R.string.movement_current_location_not_found));
    }

    private boolean esBusquedaRpmActual(String rpm, int requestVersion) {
        return requestVersion == rpmRequestVersion
                && rpm.equals(txtActivo.getText().toString().trim())
                && ultimoActivoConsultado != null;
    }

    private void cargarCiudades() {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        SharedPreferences prefs =
                getSharedPreferences("MOV", MODE_PRIVATE);

        String token = prefs.getString("token", "");

        apiService.getCiudades(
                "Bearer " + token
        ).enqueue(new Callback<List<Ciudad>>() {
            @Override
            public void onResponse(
                    Call<List<Ciudad>> call,
                    Response<List<Ciudad>> response
            ) {
                // Comprobar si la sesión caducó
                if (manejarSesionCaducada(response.code(), token)) {
                    return;
                }

                if (!response.isSuccessful() || response.body() == null
                        || response.body().isEmpty()) {
                    tilCiudadDestino.setError(getString(R.string.movement_cities_load_error));
                    return;
                }

                ArrayAdapter<Ciudad> cityAdapter = new ArrayAdapter<>(
                        MovimientoActivity.this,
                        android.R.layout.simple_list_item_1,
                        response.body()
                );
                txtCiudadDestino.setAdapter(cityAdapter);
                citiesLoaded = true;
                actualizarDisponibilidadCombos();
                tilCiudadDestino.setError(null);
            }

            @Override
            public void onFailure(Call<List<Ciudad>> call, Throwable t) {
                tilCiudadDestino.setError(getString(R.string.movement_cities_load_error));
            }
        });
    }

    private void cargarOficinasDestino(
            int cityId,
            Integer officeIdToSelect,
            String rpm,
            int rpmRequestVersion
    ) {
        int officeVersion = ++officeRequestVersion;
        officesLoaded = false;
        selectedDestinationOffice = null;
        txtDestino.setText("", false);
        txtDestino.setAdapter(null);
        actualizarDisponibilidadCombos();
        tilDestino.setError(null);

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        SharedPreferences prefs =
                getSharedPreferences("MOV", MODE_PRIVATE);

        String token = prefs.getString("token", "");

        apiService.getOficinas(
                "Bearer " + token,
                cityId
        ).enqueue(new Callback<List<Oficina>>() {
            @Override
            public void onResponse(
                    Call<List<Oficina>> call,
                    Response<List<Oficina>> response
            ) {
                // Comprobar si la sesión caducó
                if (manejarSesionCaducada(response.code(), token)) {
                    return;
                }

                if (officeVersion != officeRequestVersion
                        || selectedDestinationCity == null
                        || selectedDestinationCity.getIdciu() != cityId
                        || (rpm != null && (!esBusquedaRpmActual(rpm, rpmRequestVersion)
                                || userChangedDestination))) {
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    tilDestino.setError(getString(R.string.movement_offices_load_error));
                    return;
                }
                if (response.body().isEmpty()) {
                    tilDestino.setError(getString(R.string.movement_offices_empty));
                    return;
                }

                ArrayAdapter<Oficina> officeAdapter = new ArrayAdapter<>(
                        MovimientoActivity.this,
                        android.R.layout.simple_list_item_1,
                        response.body()
                );
                txtDestino.setAdapter(officeAdapter);
                officesLoaded = true;
                actualizarDisponibilidadCombos();
                if (officeIdToSelect != null) {
                    for (Oficina oficina : response.body()) {
                        if (oficina.getOidofi() == officeIdToSelect) {
                            selectedDestinationOffice = oficina;
                            txtDestino.setText(oficina.toString(), false);
                            break;
                        }
                    }
                    if (selectedDestinationOffice == null) {
                        tilDestino.setError(
                                getString(R.string.movement_current_location_not_found)
                        );
                        return;
                    }
                }
                tilDestino.setError(null);
            }

            @Override
            public void onFailure(Call<List<Oficina>> call, Throwable t) {
                if (officeVersion == officeRequestVersion
                        && (rpm == null || (!userChangedDestination
                                && esBusquedaRpmActual(rpm, rpmRequestVersion)))) {
                    tilDestino.setError(getString(R.string.movement_offices_load_error));
                }
            }
        });
    }

    private boolean esMovimientoEntregadoEnviado() {
        if (selectedMovementType == null
                || selectedMovementType.getMovimiento() == null) {
            return false;
        }
        return getString(R.string.movement_type_delivery_sent)
                .equalsIgnoreCase(selectedMovementType.getMovimiento().trim());
    }

    private boolean requiereDatosRecepcion() {
        if (selectedMovementType == null
                || selectedMovementType.getMovimiento() == null) {
            return false;
        }
        String movementName = selectedMovementType.getMovimiento().trim();
        return getString(R.string.movement_type_received).equalsIgnoreCase(movementName)
                || getString(R.string.movement_type_delivery_sent)
                        .equalsIgnoreCase(movementName);
    }

    private void actualizarVisibilidadDatosRecepcion() {
        layoutDatosRecepcion.setVisibility(
                requiereDatosRecepcion() ? View.VISIBLE : View.GONE
        );
    }

    private void actualizarEstadoCampos() {
        boolean editable = !formularioGuardado;
        tilTipo.setEnabled(editable);
        tilCiudadDestino.setEnabled(editable);
        tilDestino.setEnabled(editable);
        tilFecha.setEnabled(editable);
        tilObservaciones.setEnabled(editable);
        tilNombreRecibe.setEnabled(editable);
        tilGuia.setEnabled(editable);
        txtFecha.setEnabled(editable);
        txtObservaciones.setEnabled(editable);
        txtNombreRecibe.setEnabled(editable);
        txtGuia.setEnabled(editable);
        txtActivo.setEnabled(true);
        btnGuardar.setEnabled(editable);
        actualizarDisponibilidadCombos();
    }

    private void actualizarDisponibilidadCombos() {
        boolean editable = !formularioGuardado;
        boolean habilitado = editable && esMovimientoEntregadoEnviado();
        txtTipo.setEnabled(editable && tiposMovimiento != null);
        txtCiudadDestino.setEnabled(habilitado && citiesLoaded);
        txtDestino.setEnabled(habilitado && officesLoaded);
    }

    private void limpiarFormulario() {
        formularioGuardado = false;
        rpmSearchHandler.removeCallbacks(automaticRpmSearch);
        rpmRequestVersion++;
        officeRequestVersion++;
        ultimoActivoConsultado = null;
        selectedMovementType = null;
        selectedDestinationCity = null;
        selectedDestinationOffice = null;
        userChangedDestination = false;
        officesLoaded = false;

        txtActivo.setText("");
        txtTipo.setText("", false);
        txtCiudadDestino.setText("", false);
        txtDestino.setText("", false);
        txtDestino.setAdapter(null);
        txtObservaciones.setText("");
        txtNombreRecibe.setText("");
        txtGuia.setText("");
        selectedMovementDate.setTimeInMillis(System.currentTimeMillis());
        actualizarFechaVisible();

        tilActivo.setError(null);
        tilActivo.setHelperText(null);
        tilTipo.setError(null);
        tilCiudadDestino.setError(null);
        tilDestino.setError(null);
        tilFecha.setError(null);
        tilObservaciones.setError(null);
        tilNombreRecibe.setError(null);
        tilGuia.setError(null);
        cardUltimoMovimiento.setVisibility(View.GONE);
        actualizarVisibilidadDatosRecepcion();
        actualizarEstadoCampos();
    }

    private boolean requireValue(TextView input, TextInputLayout layout) {
        if (input.getText() == null || input.getText().toString().trim().isEmpty()) {
            layout.setError(getString(R.string.movement_required_field));
            return false;
        }
        return true;
    }
    // Evita redirigir varias veces al inicio de sesión
    private boolean sesionCaducadaRedirigida = false;

    // Controla las respuestas HTTP 401
    private boolean manejarSesionCaducada(
            int codigoHttp,
            String tokenSolicitud
    ) {

        if (codigoHttp != 401) {
            return false;
        }

        SharedPreferences preferencias =
                getSharedPreferences("MOV", MODE_PRIVATE);

        String tokenActual = preferencias.getString("token", "");

        // Evitar que una respuesta antigua cierre una sesión nueva
        if (tokenActual == null
                || tokenSolicitud == null
                || !tokenActual.equals(tokenSolicitud)) {
            return true;
        }

        if (sesionCaducadaRedirigida) {
            return true;
        }

        sesionCaducadaRedirigida = true;

        rpmSearchHandler.removeCallbacks(automaticRpmSearch);
        rpmRequestVersion++;

        SessionManager.cerrarSesion(this);

        Toast.makeText(
                this,
                "Tu sesión ha caducado. Inicia sesión nuevamente.",
                Toast.LENGTH_LONG
        ).show();

        Intent intent = new Intent(
                this,
                MainActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();

        return true;
    }

    @Override
    protected void onDestroy() {
        rpmSearchHandler.removeCallbacks(automaticRpmSearch);
        rpmRequestVersion++;
        super.onDestroy();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
