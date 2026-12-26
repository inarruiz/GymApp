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

    @JavascriptInterface
    public String registrarSerie(int idEntrenamiento, int posicion, String peso, String repeticiones, String descanso) {
        if (peso == null || repeticiones == null || descanso == null) {
            return JsonEntrenamientos.error("Completa todos los datos de la serie.");
        }
        try {
            double kilos = Double.parseDouble(peso.replace(',', '.'));
            int repeticionesSerie = Integer.parseInt(repeticiones);
            int segundos = Integer.parseInt(descanso);
            buscarEntrenamiento(idEntrenamiento).obtenerEjercicio(posicion)
                    .registrarSerie(kilos, repeticionesSerie, segundos);
            return respuesta(idEntrenamiento);
        } catch (NumberFormatException error) {
            return JsonEntrenamientos.error("Introduce un peso válido y números enteros para las repeticiones y el descanso.");
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        }
    }

    @JavascriptInterface
    public String crearSuperset(int idEntrenamiento, int primeraPosicion, int segundaPosicion) {
        try {
            Entrenamiento entrenamiento = buscarEntrenamiento(idEntrenamiento);
            if (!entrenamiento.crearSuperset(primeraPosicion, segundaPosicion)) {
                return JsonEntrenamientos.error("Elige dos ejercicios libres en posiciones distintas.");
            }
            return respuesta(idEntrenamiento);
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        }
    }

    @JavascriptInterface
    public String deshacerSuperset(int idEntrenamiento, int numero) {
        Entrenamiento entrenamiento = catalogo.buscar(idEntrenamiento);
        if (entrenamiento == null || !entrenamiento.deshacerSuperset(numero)) {
            return JsonEntrenamientos.error("El superset ya no existe.");
        }
        return respuesta(idEntrenamiento);
    }

    private Entrenamiento buscarEntrenamiento(int id) {
        Entrenamiento entrenamiento = catalogo.buscar(id);
        if (entrenamiento == null) {
            throw new IllegalArgumentException("El entrenamiento no existe.");
        }
        return entrenamiento;
    }

    private String respuesta(int id) {
        return "{\"id\":" + id + ",\"datos\":" + consultarEntrenamientos() + "}";
    }
}
