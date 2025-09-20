package com.example.lab2_20210779;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/*
 * almacén de historial persistente usando SharedPreferences.
 * guarda la lista de interacciones como un arreglo json en una sola clave.
 */
public class HistoryStore {
    // nombre del archivo de preferencias
    private static final String PREFS = "telecat_prefs";
    // clave donde se guarda el arreglo json con el historial
    private static final String KEY   = "history_list";

    // obtiene el objeto SharedPreferences de la app
    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // devuelve todas las entradas guardadas como lista de strings
    public static List<String> all(Context ctx) {
        // lee la cadena json; si no existe, usa "[]"
        String json = prefs(ctx).getString(KEY, "[]");
        List<String> out = new ArrayList<>();
        try {
            // parsea el json a JSONArray y copia cada elemento a la lista
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                out.add(arr.getString(i));
            }
        } catch (Exception ignored) {
            // si hay error de parsing, devolvemos la lista vacía
        }
        return out;
    }

    // agrega una entrada al historial y persiste el cambio
    public static void add(Context ctx, String entry) {
        List<String> list = all(ctx); // carga lo existente
        list.add(entry);              // agrega el nuevo ítem
        save(ctx, list);              // guarda la lista completa de vuelta
    }

    // calcula el próximo índice (1-based) en base al tamaño actual
    public static int nextIndex(Context ctx) {
        return all(ctx).size() + 1;
    }

    // elimina todo el historial (deja la clave sin valor)
    public static void clear(Context ctx) {
        prefs(ctx).edit().remove(KEY).apply();
    }

    // serializa la lista a json y la guarda en preferencias
    private static void save(Context ctx, List<String> list) {
        JSONArray arr = new JSONArray();
        // convierte cada string de la lista en un elemento del JSONArray
        for (String s : list) {
            arr.put(s);
        }
        // escribe el json resultante como string en la clave KEY
        prefs(ctx).edit().putString(KEY, arr.toString()).apply();
    }
}
