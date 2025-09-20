package com.example.lab2_20210779;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.bumptech.glide.Glide;
import com.example.lab2_20210779.databinding.ActivityTelecatBinding;

import java.util.Locale;
import java.util.UUID;

/*
 * activity de juego (telecat): muestra un contador regresivo y cambia la imagen cada 4 segundos.
 * usa workmanager para ejecutar la cuenta en segundo plano y publicar progreso.
 * la ui observa ese progreso, actualiza el tiempo y decide cuándo cargar la siguiente imagen.
 */
public class TelecatActivity extends AppCompatActivity {

    private ActivityTelecatBinding binding;
    private int cantidad, totalSeg;
    private boolean usarTexto;
    private String texto;
    // guarda el índice de la última imagen mostrada para no recargar innecesariamente
    private int ultimoIndiceMostrado = -1;
    // id del trabajo en workmanager para observar su progreso/estado
    private UUID workId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // infla la vista con viewbinding
        binding = ActivityTelecatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // lee los parámetros recibidos desde el menú
        Intent in = getIntent();
        cantidad = in.getIntExtra("cantidad", 1);
        usarTexto = in.getBooleanExtra("usarTexto", false);
        texto = in.getStringExtra("texto");

        // tiempo total del juego = cantidad * 4 segundos
        totalSeg = Math.max(1, cantidad * 4);
        binding.txtCantidad.setText("Cantidad = " + cantidad);

        // crea y encola un trabajo de cuenta regresiva con el total en segundos
        OneTimeWorkRequest req = new OneTimeWorkRequest.Builder(CountdownWorker.class)
                .setInputData(new Data.Builder().putInt("totalSeconds", totalSeg).build())
                .build();
        workId = req.getId();
        WorkManager.getInstance(this).enqueue(req);

        // observa el progreso del worker:
        // - el worker corre en hilo de fondo (no bloquea la ui)
        // - este observer entrega los cambios en el hilo principal para actualizar vistas
        WorkManager.getInstance(this).getWorkInfoByIdLiveData(workId)
                .observe(this, info -> {
                    if (info == null) return;

                    if (info.getState() == WorkInfo.State.RUNNING && info.getProgress() != null) {
                        int left = info.getProgress().getInt("left", totalSeg);
                        // muestra el tiempo restante formateado mm:ss
                        binding.txtTiempo.setText(formatea(left));

                        // calcula cuántos segundos transcurrieron y qué imagen toca
                        int transcurridos = totalSeg - left;
                        int indice = Math.min(transcurridos / 4, cantidad - 1);

                        // solo carga imagen cuando cambia el índice (cada 4 segundos)
                        if (indice != ultimoIndiceMostrado) {
                            ultimoIndiceMostrado = indice;
                            cargarImagen();
                        }
                    }

                    // al terminar la cuenta regresiva habilita el botón "siguiente"
                    if (info.getState().isFinished()) {
                        binding.btnSiguiente.setEnabled(true);
                    }
                });

        // al pulsar "siguiente", guarda la interacción en el historial y navega
        binding.btnSiguiente.setOnClickListener(v -> {
            String entry = "Interacción" + HistoryStore.nextIndex(this) + ": " + cantidad + " imágenes";
            HistoryStore.add(this, entry);

            startActivity(new Intent(this, HistoryActivity.class));
            finish();
        });
    }

    // descarga y muestra una imagen de cataas (o con texto si corresponde)
    // glide realiza la petición en hilos de fondo; antes validamos conectividad
    private void cargarImagen() {
        if (!hayInternet()) {
            Toast.makeText(this, "Sin Internet", Toast.LENGTH_SHORT).show();
            return;
        }
        String base = usarTexto
                ? "https://cataas.com/cat/says/" + Uri.encode(texto)
                : "https://cataas.com/cat";
        // parámetro para evitar caché y forzar imagen distinta
        String url = base + "?t=" + System.currentTimeMillis();

        Glide.with(this).load(url).into(binding.imageCat);
    }

    // formatea segundos a mm:ss
    private String formatea(int s) {
        int m = s / 60, ss = s % 60;
        return String.format(Locale.US, "%02d:%02d", m, ss);
    }

    // verifica conectividad básica (wifi/datos/ethernet)
    private boolean hayInternet() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
        return nc != null && (nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                || nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }
}
