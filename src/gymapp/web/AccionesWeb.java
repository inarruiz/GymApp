package gymapp.web;

import java.util.HashMap;

import gymapp.catalogo.CatalogoEjercicios;
import gymapp.catalogo.CatalogoEntrenamiento;
import gymapp.modelo.Ejercicio;
import gymapp.modelo.Entrenamiento;

public class AccionesWeb {
	private final CatalogoEntrenamiento entrenamientos;
	private final CatalogoEjercicios ejercicios;

	public AccionesWeb(CatalogoEntrenamiento entrenamientos, CatalogoEjercicios ejercicios) {
		this.entrenamientos = entrenamientos;
		this.ejercicios = ejercicios;
	}

	public int ejecutar(String ruta, HashMap<String, String> datos) {
		if (ruta.equals("/api/entrenamientos")) {
			return entrenamientos.crearEntrenamiento(texto(datos, "nombre"));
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
			if (!sesion.crearSuperset(entero(datos, "primero"), entero(datos, "segundo"))) {
				throw new IllegalArgumentException("Elige dos ejercicios libres en posiciones distintas.");
			}
			break;
		case "/api/deshacer-superset":
			int numero = entero(datos, "superset");
			if (!sesion.deshacerSuperset(numero)) {
				throw new IllegalArgumentException("El superset ya no existe.");
			}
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
			ejercicio = ejercicios.crearEjercicio(nombre, grupo);
		} else {
			ejercicio = ejercicios.buscar(id);
			if (ejercicio == null) {
				throw new IllegalArgumentException("El ejercicio ya no está en el catálogo.");
			}
		}
		sesion.añadirEjercicioDelCatalogo(ejercicio);
	}

	private void registrarSerie(Entrenamiento sesion, HashMap<String, String> datos) {
		int posicion = entero(datos, "posicion");
		double peso = Double.parseDouble(texto(datos, "peso").replace(',', '.'));
		int repeticiones = entero(datos, "repeticiones");
		int descanso = entero(datos, "descanso");
		sesion.obtenerEjercicio(posicion).registrarSerie(peso, repeticiones, descanso);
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
