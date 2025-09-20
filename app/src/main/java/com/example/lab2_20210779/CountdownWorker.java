package com.example.lab2_20210779;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

/* * worker que realiza una cuenta regresiva en segundo plano.
 * doWork() NO corre en el hilo principal: WorkManager lo ejecuta en un hilo de fondo.
 * La UI observa el progreso de este Worker para mostrar el tiempo restante. */
public class CountdownWorker extends Worker {

    public CountdownWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        // Lee el total de segundos enviado por la Activity (clave "totalSeconds").
        int total = getInputData().getInt("totalSeconds", 0);

        // Cuenta regresiva: desde 'total' hasta 0.
        // Este bucle se ejecuta en un hilo de fondo (no bloquea la UI).
        for (int left = total; left >= 0; left--) {

            // Publica el progreso con la cantidad de segundos restantes ("left").
            // La Activity puede observar este valor y actualizar la interfaz.
            setProgressAsync(new Data.Builder().putInt("left", left).build());

            try {
                // Espera 1 segundo antes de la siguiente actualización.
                // Es seguro aquí porque estamos en un hilo de fondo.
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                // Si el hilo es interrumpido, indicamos que el trabajo falló.
                return Result.failure();
            }
        }

        // Al terminar la cuenta regresiva correctamente, devolvemos éxito.
        return Result.success();
    }
}
