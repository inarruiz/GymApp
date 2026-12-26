package com.gymapp.android;

import android.content.Context;
import android.database.SQLException;
import android.webkit.JavascriptInterface;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import gymapp.catalogo.CatalogoEjercicios;
import gymapp.catalogo.CatalogoEntrenamiento;
import gymapp.modelo.Ejercicio;
import gymapp.modelo.EjercicioEntrenamiento;
import gymapp.modelo.Entrenamiento;
import gymapp.web.JsonEntrenamientos;

public class PuenteEntrenamientos {
    private final BaseDatosGymApp baseDatos;
    private CatalogoEntrenamiento catalogo;
    private CatalogoEjercicios ejercicios;

    public PuenteEntrenamientos(Context contexto) {
        baseDatos = new BaseDatosGymApp(contexto);
    }

    public void cerrar() {
        baseDatos.close();
    }

    private void cargarDatos() {
        if (catalogo == null) {
            CatalogoEntrenamiento sesiones = new CatalogoEntrenamiento();
            CatalogoEjercicios lista = new CatalogoEjercicios();
            baseDatos.cargar(sesiones, lista);
            catalogo = sesiones;
            ejercicios = lista;
        }
    }

    @JavascriptInterface
    public String consultarEntrenamientos() {
        try {
            cargarDatos();
        } catch (SQLException error) {
            return JsonEntrenamientos.error("No se pudieron leer los entrenamientos guardados. Vuelve a intentarlo.");
        }
        return "{\"entrenamientos\":" + JsonEntrenamientos.convertir(catalogo)
                + ",\"catalogo\":" + JsonEntrenamientos.convertirCatalogo(ejercicios) + "}";
    }

    @JavascriptInterface
    public String crearEntrenamiento(String nombre) {
        try {
            validarNombre(nombre);
            cargarDatos();
            int id = catalogo.crearEntrenamiento(nombre);
            baseDatos.guardarEntrenamiento(catalogo.buscar(id));
            return respuesta(id);
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        } catch (SQLException error) {
            return errorGuardado();
        }
    }

    @JavascriptInterface
    public String editarEntrenamiento(int id, String nombre, String fecha) {
        try {
            validarNombre(nombre);
            if (fecha == null || fecha.length() != 10) {
                return JsonEntrenamientos.error("Introduce una fecha válida.");
            }
            LocalDate dia = LocalDate.parse(fecha);
            if (dia.getYear() < 1) {
                return JsonEntrenamientos.error("Introduce una fecha válida.");
            }
            Entrenamiento sesion = buscarEntrenamiento(id);
            sesion.setNombre(nombre.trim());
            sesion.setFecha(dia);
            baseDatos.editarEntrenamiento(sesion);
            return respuesta(id);
        } catch (DateTimeParseException error) {
            return JsonEntrenamientos.error("Introduce una fecha válida.");
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        } catch (SQLException error) {
            return errorGuardado();
        }
    }

    @JavascriptInterface
    public String eliminarEntrenamiento(int id) {
        try {
            Entrenamiento sesion = buscarEntrenamiento(id);
            baseDatos.eliminarEntrenamiento(sesion);
            catalogo.eliminarEntrenamiento(sesion);
            return respuesta(0);
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        } catch (SQLException error) {
            return errorGuardado();
        }
    }

    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty() || nombre.length() > 80) {
            throw new IllegalArgumentException("Introduce un nombre de entre 1 y 80 caracteres.");
        }
    }

    @JavascriptInterface
    public String crearEjercicioCatalogo(String nombre, String grupoMuscular) {
        try {
            cargarDatos();
            Ejercicio ejercicio = nuevoEjercicio(nombre, grupoMuscular);
            baseDatos.guardarEjercicioCatalogo(ejercicio);
            ejercicios.añadirEjercicio(ejercicio);
            return respuesta(0);
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        } catch (SQLException error) {
            return errorGuardado();
        }
    }

    @JavascriptInterface
    public String editarEjercicioCatalogo(int id, String nombre, String grupoMuscular) {
        try {
            cargarDatos();
            Ejercicio ejercicio = buscarEjercicioDelCatalogo(id);
            validarEjercicio(nombre, grupoMuscular);
            ejercicio.setNombre(nombre.trim());
            ejercicio.setGrupoMuscular(grupoMuscular.trim());
            baseDatos.editarEjercicioCatalogo(ejercicio);
            return respuesta(0);
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        } catch (SQLException error) {
            return errorGuardado();
        }
    }

    @JavascriptInterface
    public String eliminarEjercicioCatalogo(int id) {
        try {
            cargarDatos();
            Ejercicio ejercicio = buscarEjercicioDelCatalogo(id);
            baseDatos.eliminarEjercicioCatalogo(ejercicio);
            ejercicios.eliminarEjercicio(ejercicio);
            return respuesta(0);
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        } catch (SQLException error) {
            return errorGuardado();
        }
    }

    @JavascriptInterface
    public String agregarEjercicio(int idEntrenamiento, int idEjercicio, String nombre, String grupoMuscular) {
        try {
            Entrenamiento entrenamiento = buscarEntrenamiento(idEntrenamiento);
            boolean nuevo = idEjercicio == 0;
            Ejercicio ejercicio = nuevo ? nuevoEjercicio(nombre, grupoMuscular) : buscarEjercicioDelCatalogo(idEjercicio);
            baseDatos.guardarEjercicio(entrenamiento, ejercicio, nuevo);
            if (nuevo) {
                ejercicios.añadirEjercicio(ejercicio);
            }
            return respuesta(idEntrenamiento);
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        } catch (SQLException error) {
            return errorGuardado();
        }
    }

    private Ejercicio nuevoEjercicio(String nombre, String grupoMuscular) {
        validarEjercicio(nombre, grupoMuscular);
        return new Ejercicio(0, nombre.trim(), grupoMuscular.trim());
    }

    private void validarEjercicio(String nombre, String grupoMuscular) {
        validarNombre(nombre);
        if (grupoMuscular == null || grupoMuscular.trim().isEmpty() || grupoMuscular.length() > 60) {
            throw new IllegalArgumentException("Introduce un grupo muscular de entre 1 y 60 caracteres.");
        }
    }

    private Ejercicio buscarEjercicioDelCatalogo(int idEjercicio) {
        Ejercicio ejercicio = ejercicios.buscar(idEjercicio);
        if (ejercicio == null) {
            throw new IllegalArgumentException("El ejercicio no está en el catálogo.");
        }
        return ejercicio;
    }

    @JavascriptInterface
    public String editarEjercicio(int idEntrenamiento, int posicion, int idEjercicio, int nuevaPosicion) {
        try {
            Entrenamiento entrenamiento = buscarEntrenamiento(idEntrenamiento);
            EjercicioEntrenamiento ejercicio = entrenamiento.obtenerEjercicio(posicion);
            Ejercicio sustituto = null;
            if (idEjercicio != 0) {
                sustituto = buscarEjercicioDelCatalogo(idEjercicio);
            }
            if (!entrenamiento.moverEjercicio(ejercicio, nuevaPosicion)) {
                return JsonEntrenamientos.error("Elige una posición válida que no separe un superset.");
            }
            if (sustituto != null) {
                ejercicio.setEjercicio(sustituto);
            }
            baseDatos.editarEjercicio(entrenamiento, ejercicio, posicion != nuevaPosicion);
            return respuesta(idEntrenamiento);
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        } catch (SQLException error) {
            return errorGuardado();
        }
    }

    @JavascriptInterface
    public String eliminarEjercicio(int idEntrenamiento, int posicion) {
        try {
            Entrenamiento entrenamiento = buscarEntrenamiento(idEntrenamiento);
            EjercicioEntrenamiento ejercicio = entrenamiento.obtenerEjercicio(posicion);
            entrenamiento.eliminarEjercicio(ejercicio);
            baseDatos.eliminarEjercicio(entrenamiento, ejercicio);
            return respuesta(idEntrenamiento);
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        } catch (SQLException error) {
            return errorGuardado();
        }
    }

    @JavascriptInterface
    public String registrarSerie(int idEntrenamiento, int posicion, String peso, String repeticiones, String descanso) {
        return guardarSerie(idEntrenamiento, posicion, 0, peso, repeticiones, descanso);
    }

    @JavascriptInterface
    public String editarSerie(int idEntrenamiento, int posicion, int numero, String peso, String repeticiones, String descanso) {
        if (numero < 1) {
            return JsonEntrenamientos.error("El número de serie no es válido.");
        }
        return guardarSerie(idEntrenamiento, posicion, numero, peso, repeticiones, descanso);
    }

    private String guardarSerie(int idEntrenamiento, int posicion, int numero, String peso, String repeticiones, String descanso) {
        if (peso == null || repeticiones == null || descanso == null) {
            return JsonEntrenamientos.error("Completa todos los datos de la serie.");
        }
        try {
            double kilos = Double.parseDouble(peso.replace(',', '.'));
            int repeticionesSerie = Integer.parseInt(repeticiones);
            int segundos = Integer.parseInt(descanso);
            EjercicioEntrenamiento ejercicio = buscarEntrenamiento(idEntrenamiento).obtenerEjercicio(posicion);
            if (numero == 0) {
                ejercicio.registrarSerie(kilos, repeticionesSerie, segundos);
                baseDatos.guardarSerie(ejercicio, ejercicio.obtenerSerie(ejercicio.obtenerCantidadSeries()));
            } else {
                ejercicio.editarSerie(numero, kilos, repeticionesSerie, segundos);
                baseDatos.editarSerie(ejercicio, ejercicio.obtenerSerie(numero));
            }
            return respuesta(idEntrenamiento);
        } catch (NumberFormatException error) {
            return JsonEntrenamientos.error("Introduce un peso válido y números enteros para las repeticiones y el descanso.");
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        } catch (SQLException error) {
            return errorGuardado();
        }
    }

    @JavascriptInterface
    public String eliminarSerie(int idEntrenamiento, int posicion, int numero) {
        try {
            EjercicioEntrenamiento ejercicio = buscarEntrenamiento(idEntrenamiento).obtenerEjercicio(posicion);
            ejercicio.eliminarSerie(ejercicio.obtenerSerie(numero));
            baseDatos.eliminarSerie(ejercicio, numero);
            return respuesta(idEntrenamiento);
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        } catch (SQLException error) {
            return errorGuardado();
        }
    }

    @JavascriptInterface
    public String crearSuperset(int idEntrenamiento, int primeraPosicion, int segundaPosicion) {
        try {
            Entrenamiento entrenamiento = buscarEntrenamiento(idEntrenamiento);
            if (!entrenamiento.crearSuperset(primeraPosicion, segundaPosicion)) {
                return JsonEntrenamientos.error("Elige dos ejercicios libres en posiciones distintas.");
            }
            baseDatos.guardarOrden(entrenamiento);
            return respuesta(idEntrenamiento);
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        } catch (SQLException error) {
            return errorGuardado();
        }
    }

    @JavascriptInterface
    public String deshacerSuperset(int idEntrenamiento, int numero) {
        try {
            Entrenamiento entrenamiento = buscarEntrenamiento(idEntrenamiento);
            if (!entrenamiento.deshacerSuperset(numero)) {
                return JsonEntrenamientos.error("El superset ya no existe.");
            }
            baseDatos.guardarOrden(entrenamiento);
            return respuesta(idEntrenamiento);
        } catch (IllegalArgumentException error) {
            return JsonEntrenamientos.error(error.getMessage());
        } catch (SQLException error) {
            return errorGuardado();
        }
    }

    private Entrenamiento buscarEntrenamiento(int id) {
        cargarDatos();
        Entrenamiento entrenamiento = catalogo.buscar(id);
        if (entrenamiento == null) {
            throw new IllegalArgumentException("El entrenamiento no existe.");
        }
        return entrenamiento;
    }

    private String respuesta(int id) {
        return "{\"id\":" + id + ",\"datos\":" + consultarEntrenamientos() + "}";
    }

    private String errorGuardado() {
        // Descarta los cambios que SQLite no confirmó. La siguiente consulta vuelve a leer el disco.
        catalogo = null;
        ejercicios = null;
        return JsonEntrenamientos.error("No se pudo guardar el cambio. Vuelve a intentarlo.");
    }
}
