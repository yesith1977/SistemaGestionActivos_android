package com.susoftware.activos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.susoftware.activos.api.ApiClient;
import com.susoftware.activos.api.ApiService;
import com.susoftware.activos.models.LoginRequest;
import com.susoftware.activos.models.LoginResponse;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private EditText txtEmail;
    private EditText txtPassword;
    private Button btnLogin;
    private CheckBox checkRemember;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        txtEmail = findViewById(R.id.txtEmail);
        txtPassword = findViewById(R.id.txtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        checkRemember = findViewById(R.id.checkRemember);

        android.content.SharedPreferences preferences =
                getSharedPreferences("MOV", MODE_PRIVATE);
        boolean rememberEmail = preferences.getBoolean("remember_email", false);
        checkRemember.setChecked(rememberEmail);
        if (rememberEmail) {
            txtEmail.setText(preferences.getString("remembered_email", ""));
        }

        findViewById(R.id.txtForgotPassword).setOnClickListener(v ->
                Toast.makeText(
                        this,
                        R.string.login_forgot_help,
                        Toast.LENGTH_LONG
                ).show()
        );

        btnLogin.setOnClickListener(v -> login());
    }

    private void login() {

        String email = txtEmail.getText().toString().trim();
        String password = txtPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(
                    this,
                    getString(R.string.login_empty_fields),
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        LoginRequest request =
                new LoginRequest(email, password);

        ApiService apiService =
                ApiClient.getClient().create(ApiService.class);

        apiService.login(request).enqueue(
                new Callback<LoginResponse>() {

                    @Override
                    public void onResponse(
                            Call<LoginResponse> call,
                            Response<LoginResponse> response) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isSuccess()) {

                            Toast.makeText(
                                    MainActivity.this,
                                    "Bienvenido " +
                                            response.body().getNombre(),
                                    Toast.LENGTH_SHORT
                            ).show();

                            android.content.SharedPreferences.Editor preferences =
                                    getSharedPreferences("MOV", MODE_PRIVATE).edit()
                                            .putString("nombre", response.body().getNombre())
                                            .putString("email", response.body().getEmail())
                                            .putBoolean("remember_email", checkRemember.isChecked());
                            String token = response.body().getToken();
                            if (token == null || token.trim().isEmpty()) {
                                preferences.remove("token");
                            } else {
                                preferences.putString("token", token);
                            }
                            if (checkRemember.isChecked()) {
                                preferences.putString("remembered_email", email);
                            } else {
                                preferences.remove("remembered_email");
                            }
                            preferences.apply();
                            SessionManager.registrarActividad(MainActivity.this);

                            Intent intent =
                                    new Intent(
                                            MainActivity.this,
                                            DashboardActivity.class
                                    );

                            startActivity(intent);
                            finish();

                        } else {
                            String errorMessage = obtenerMensajeErrorLogin(response);
                            Toast.makeText(
                                    MainActivity.this,
                                    errorMessage,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<LoginResponse> call,
                            Throwable t) {

                        Toast.makeText(
                                MainActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private String obtenerMensajeErrorLogin(Response<LoginResponse> response) {
        LoginResponse body = response.body();
        if (body != null && body.getMessage() != null
                && !body.getMessage().trim().isEmpty()) {
            return body.getMessage();
        }

        if (response.errorBody() != null) {
            try {
                String rawBody = response.errorBody().string();
                LoginResponse errorResponse = new Gson().fromJson(
                        rawBody,
                        LoginResponse.class
                );
                if (errorResponse != null && errorResponse.getMessage() != null
                        && !errorResponse.getMessage().trim().isEmpty()) {
                    return errorResponse.getMessage();
                }
            } catch (IOException | JsonParseException e) {
                return getString(
                        R.string.login_server_error,
                        response.code(),
                        response.message()
                );
            }
        }

        return getString(
                R.string.login_server_error,
                response.code(),
                response.message()
        );
    }
}