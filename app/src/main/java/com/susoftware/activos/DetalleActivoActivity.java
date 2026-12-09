package com.susoftware.activos;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class DetalleActivoActivity
        extends AppCompatActivity {

    TextView txtMarca;
    TextView txtRpm;
    TextView txtSerial;
    TextView txtResponsable;
    TextView txtEstado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_detalle_activo
        );

        if (getSupportActionBar() != null) {
            getSupportActionBar()
                    .setDisplayHomeAsUpEnabled(true);

            getSupportActionBar()
                    .setTitle("Detalle del Activo");
        }

        txtMarca = findViewById(R.id.txtMarca);
        txtRpm = findViewById(R.id.txtRpm);
        txtSerial = findViewById(R.id.txtSerial);
        txtResponsable =
                findViewById(R.id.txtResponsable);
        txtEstado =
                findViewById(R.id.txtEstado);

        txtMarca.setText(
                "Marca: " +
                        getIntent().getStringExtra("marca")
        );

        txtRpm.setText(
                "RPM: " +
                        getIntent().getStringExtra("rpm")
        );

        txtSerial.setText(
                "Serial: " +
                        getIntent().getStringExtra("serial")
        );

        txtResponsable.setText(
                "Responsable: " +
                        getIntent().getStringExtra("responsable")
        );

        txtEstado.setText(
                "Estado: " +
                        getIntent().getStringExtra("estado")
        );
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}