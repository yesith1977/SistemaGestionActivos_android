package com.susoftware.activos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.susoftware.activos.api.ApiClient;
import com.susoftware.activos.api.ApiService;
import com.susoftware.activos.models.LoginRequest;
import com.susoftware.activos.models.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private EditText txtEmail;
    private EditText txtPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtEmail = findViewById(R.id.txtEmail);
        txtPassword = findViewById(R.id.txtPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> login());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Login");
        }
    }

    private void login() {

        String email = txtEmail.getText().toString().trim();
        String password = txtPassword.getText().toString().trim();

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

                            getSharedPreferences("MOV", MODE_PRIVATE)
                                    .edit()
                                    .putString("nombre",
                                            response.body().getNombre())
                                    .putString("email",
                                            response.body().getEmail())
                                    .apply();

                            Intent intent =
                                    new Intent(
                                            MainActivity.this,
                                            DashboardActivity.class
                                    );

                            startActivity(intent);
                            finish();

                        } else {

                            Toast.makeText(
                                    MainActivity.this,
                                    "Credenciales incorrectas",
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
}