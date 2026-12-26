package com.gymapp.android;

import android.webkit.JavascriptInterface;

import gymapp.catalogo.CatalogoEntrenamiento;
import gymapp.web.JsonEntrenamientos;

public class PuenteEntrenamientos {
    private final CatalogoEntrenamiento catalogo = new CatalogoEntrenamiento();

    @JavascriptInterface
    public String consultarEntrenamientos() {
        return "{\"entrenamientos\":" + JsonEntrenamientos.convertir(catalogo) + ",\"catalogo\":[]}";
    }

    @JavascriptInterface
    public String crearEntrenamiento(String nombre) {
        if (nombre == null || nombre.trim().isEmpty() || nombre.length() > 80) {
            return "{\"error\":\"Introduce un nombre de entre 1 y 80 caracteres.\"}";
        }
        int id = catalogo.crearEntrenamiento(nombre);
        return "{\"id\":" + id + ",\"datos\":" + consultarEntrenamientos() + "}";
    }
}
