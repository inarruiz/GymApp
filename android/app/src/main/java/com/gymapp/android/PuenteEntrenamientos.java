package com.gymapp.android;

import android.webkit.JavascriptInterface;

import gymapp.catalogo.CatalogoEjercicios;
import gymapp.catalogo.CatalogoEntrenamiento;
import gymapp.modelo.Ejercicio;
import gymapp.modelo.Entrenamiento;
import gymapp.web.JsonEntrenamientos;

public class PuenteEntrenamientos {
    private final CatalogoEntrenamiento catalogo = new CatalogoEntrenamiento();
    private final CatalogoEjercicios ejercicios = new CatalogoEjercicios();

    @JavascriptInterface
    public String consultarEntrenamientos() {
        return "{\"entrenamientos\":" + JsonEntrenamientos.convertir(catalogo)
                + ",\"catalogo\":" + JsonEntrenamientos.convertirCatalogo(ejercicios) + "}";
    }

    @JavascriptInterface
    public String crearEntrenamiento(String nombre) {
        if (nombre == null || nombre.trim().isEmpty() || nombre.length() > 80) {
            return "{\"error\":\"Introduce un nombre de entre 1 y 80 caracteres.\"}";
        }
        int id = catalogo.crearEntrenamiento(nombre);
        return respuesta(id);
    }

    @JavascriptInterface
    public String agregarEjercicio(int idEntrenamiento, int idEjercicio, String nombre, String grupoMuscular) {
        Entrenamiento entrenamiento = catalogo.buscar(idEntrenamiento);
        if (entrenamiento == null) {
            return "{\"error\":\"El entrenamiento no existe.\"}";
        }

        Ejercicio ejercicio;
        if (idEjercicio == 0) {
            if (nombre == null || nombre.trim().isEmpty() || nombre.length() > 80) {
                return "{\"error\":\"Introduce un nombre de entre 1 y 80 caracteres.\"}";
            }
            if (grupoMuscular == null || grupoMuscular.trim().isEmpty() || grupoMuscular.length() > 60) {
                return "{\"error\":\"Introduce un grupo muscular de entre 1 y 60 caracteres.\"}";
            }
            ejercicio = ejercicios.crearEjercicio(nombre, grupoMuscular);
        } else {
            ejercicio = ejercicios.buscar(idEjercicio);
            if (ejercicio == null) {
                return "{\"error\":\"El ejercicio no está en el catálogo.\"}";
            }
        }
        entrenamiento.añadirEjercicioDelCatalogo(ejercicio);
        return respuesta(idEntrenamiento);
    }

    private String respuesta(int id) {
        return "{\"id\":" + id + ",\"datos\":" + consultarEntrenamientos() + "}";
    }
}
