package com.example.lab2_20210779;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab2_20210779.databinding.ActivityMainBinding;

/*
 * activity principal (menú) que:
 * - configura el spinner "Texto" (No / Sí) y habilita/deshabilita el campo "Escribir texto".
 * - verifica la conexión a internet antes de permitir "Comenzar".
 * - valida entradas y navega a TelecatActivity enviando los parámetros por extras.
 * nota: aquí no se crean hilos; solo se gestiona ui y verificación de red.
 */
public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private boolean conexionOk = false; // se marca true tras "Comprobar Conexión"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // usa view binding para acceder a las vistas sin findViewById
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // configura el spinner con opciones "No" y "Sí"
        ArrayAdapter<String> adp = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"No", "Sí"});
        binding.spinnerTexto.setAdapter(adp);

        // cuando el usuario elige "Sí", habilita el campo para escribir texto
        binding.spinnerTexto.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                boolean si = position == 1;
                binding.editEscribir.setEnabled(si);
                if (!si) binding.editEscribir.setText(""); // limpia si se vuelve a "No"
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // botón "comprobar conexión": valida internet y habilita "Comenzar" si hay conectividad
        binding.btnCheck.setOnClickListener(v -> {
            conexionOk = hayInternet();
            Toast.makeText(this, conexionOk ? "Conexión OK" : "Sin Internet", Toast.LENGTH_SHORT).show();
            binding.btnComenzar.setEnabled(conexionOk);
        });

        // botón "comenzar": valida entradas y navega a la pantalla de juego
        binding.btnComenzar.setOnClickListener(v -> {
            // exige haber comprobado conexión antes
            if (!conexionOk) {
                Toast.makeText(this, "Primero comprueba la conexión", Toast.LENGTH_SHORT).show();
                return;
            }

            // lee valores de los campos
            String cantStr = binding.editCantidad.getText() == null ? "" : binding.editCantidad.getText().toString().trim();
            boolean usarTexto = binding.spinnerTexto.getSelectedItemPosition() == 1;
            String txt = binding.editEscribir.getText() == null ? "" : binding.editEscribir.getText().toString().trim();

            // validaciones mínimas
            if (cantStr.isEmpty()) {
                Toast.makeText(this, "Ingresa la cantidad", Toast.LENGTH_SHORT).show();
                return;
            }
            if (usarTexto && txt.isEmpty()) {
                Toast.makeText(this, "Escribe el texto", Toast.LENGTH_SHORT).show();
                return;
            }

            // arma el intent con extras y navega a TelecatActivity
            Intent i = new Intent(this, TelecatActivity.class);
            i.putExtra("cantidad", Integer.parseInt(cantStr));
            i.putExtra("usarTexto", usarTexto);
            i.putExtra("texto", txt);
            startActivity(i);
        });
    }

    // verifica conectividad actual; true si hay wifi/datos/ethernet activos
    private boolean hayInternet() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
        return nc != null && (nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                || nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }
}
