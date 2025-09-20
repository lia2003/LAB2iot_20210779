package com.example.lab2_20210779;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lab2_20210779.databinding.ActivityHistoryBinding;

/* * activity que muestra el historial de partidas y permite volver al menú.
 * Usa ViewBinding (ActivityHistoryBinding) y un ArrayAdapter con una fila personalizada. */
public class HistoryActivity extends AppCompatActivity {
    private ActivityHistoryBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // infla el layout con ViewBinding y lo establece como contenido.
        binding = ActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // crea un ArrayAdapter usando nuestra fila "item_history.xml" y su TextView "itemText".
        // la data viene de HistoryStore.all(this), que devuelve la lista acumulada de partidas.
        ArrayAdapter<String> adp = new ArrayAdapter<>(
                this, R.layout.item_history, R.id.itemText, HistoryStore.all(this));
        binding.listHistory.setAdapter(adp);

        // botón "Volver a Jugar": pide confirmación antes de regresar al menú.
        binding.btnReplay.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Volver a jugar")
                    .setMessage("¿Está seguro que desea volver a jugar?")
                    .setNegativeButton("No", null) // Cierra el diálogo y se queda en esta pantalla.
                    .setPositiveButton("Sí", (d, i) -> {
                        // no borramos el historial aquí: se sigue acumulando entre partidas.
                        // navegamos a MainActivity limpiando la pila para evitar volver con back.
                        Intent back = new Intent(this, MainActivity.class);
                        back.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(back);
                        finish(); //cerramos esta Activity.
                    })
                    .show();
        });
    }
}
