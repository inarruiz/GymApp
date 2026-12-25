package gymapp.web;

import java.time.LocalDate;
import java.util.HashMap;

import gymapp.catalogo.CatalogoEjercicios;
import gymapp.catalogo.CatalogoEntrenamiento;
import gymapp.modelo.Ejercicio;
import gymapp.modelo.EjercicioEntrenamiento;
import gymapp.modelo.Entrenamiento;
import gymapp.modelo.Serie;

public class AccionesWeb {
	private final CatalogoEntrenamiento entrenamientos;
	private final CatalogoEjercicios ejercicios;

	public AccionesWeb(CatalogoEntrenamiento entrenamientos, CatalogoEjercicios ejercicios) {
		this.entrenamientos = entrenamientos;
		this.ejercicios = ejercicios;
	}

	public int ejecutar(String ruta, HashMap<String, String> datos) {
		if (ruta.equals("/api/entrenamientos")) {
			String nombre = texto(datos, "nombre");
			int id = 1;
			while (entrenamientos.buscar(id) != null) {
				id++;
			}
			entrenamientos.añadirEntrenamiento(new Entrenamiento(id, nombre, LocalDate.now()));
			return id;
		}

		Entrenamiento sesion = entrenamientos.buscar(entero(datos, "entrenamiento"));
		if (sesion == null) {
			throw new IllegalArgumentException("El entrenamiento ya no existe.");
		}
		switch (ruta) {
		case "/api/ejercicios":
			añadirEjercicio(sesion, datos);
			break;
		case "/api/series":
			registrarSerie(sesion, datos);
			break;
		case "/api/supersets":
			EjercicioEntrenamiento primero = ejercicioEn(sesion, entero(datos, "primero"));
			EjercicioEntrenamiento segundo = ejercicioEn(sesion, entero(datos, "segundo"));
			if (!sesion.crearSuperset(primero, segundo)) {
				throw new IllegalArgumentException("Elige dos ejercicios libres en posiciones distintas.");
			}
			break;
		case "/api/deshacer-superset":
			int numero = entero(datos, "superset");
			if (numero < 1 || numero > sesion.obtenerCantidadSupersets()) {
				throw new IllegalArgumentException("El superset ya no existe.");
			}
			sesion.deshacerSuperset(numero);
			break;
		default:
			throw new IllegalArgumentException("Acción desconocida.");
		}
		return sesion.getId();
	}

	private void añadirEjercicio(Entrenamiento sesion, HashMap<String, String> datos) {
		int id = entero(datos, "ejercicio");
		Ejercicio ejercicio;
		if (id == 0) {
			String nombre = texto(datos, "nombre");
			String grupo = texto(datos, "grupoMuscular");
			id = 1;
			while (ejercicios.buscar(id) != null) {
				id++;
			}
			ejercicio = new Ejercicio(id, nombre, grupo);
			ejercicios.añadirEjercicio(ejercicio);
		} else {
			ejercicio = ejercicios.buscar(id);
			if (ejercicio == null) {
				throw new IllegalArgumentException("El ejercicio ya no está en el catálogo.");
			}
		}
		sesion.añadirEjercicio(new EjercicioEntrenamiento(ejercicio, sesion.getEjercicios().size() + 1));
	}

	private void registrarSerie(Entrenamiento sesion, HashMap<String, String> datos) {
		EjercicioEntrenamiento ejercicio = ejercicioEn(sesion, entero(datos, "posicion"));
		double peso = Double.parseDouble(texto(datos, "peso").replace(',', '.'));
		int repeticiones = entero(datos, "repeticiones");
		int descanso = entero(datos, "descanso");
		if (!Double.isFinite(peso) || peso < 0 || repeticiones < 1 || descanso < 0) {
			throw new IllegalArgumentException("El peso y el descanso deben ser positivos o cero y las repeticiones al menos 1.");
		}
		ejercicio.añadirSerie(new Serie(ejercicio.obtenerCantidadSeries() + 1, peso, repeticiones, descanso));
	}

	private EjercicioEntrenamiento ejercicioEn(Entrenamiento sesion, int posicion) {
		if (posicion < 1 || posicion > sesion.getEjercicios().size()) {
			throw new IllegalArgumentException("La posición del ejercicio no es válida.");
		}
		return sesion.getEjercicios().get(posicion - 1);
	}

	private String texto(HashMap<String, String> datos, String campo) {
		String valor = datos.get(campo);
		if (valor == null || valor.isBlank()) {
			throw new IllegalArgumentException("Completa todos los campos.");
		}
		return valor.strip();
	}

	private int entero(HashMap<String, String> datos, String campo) {
		return Integer.parseInt(texto(datos, campo));
	}
}
