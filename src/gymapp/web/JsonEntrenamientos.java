package gymapp.web;

import java.util.ArrayList;

import gymapp.catalogo.CatalogoEjercicios;
import gymapp.catalogo.CatalogoEntrenamiento;
import gymapp.modelo.Ejercicio;
import gymapp.modelo.EjercicioEntrenamiento;
import gymapp.modelo.Entrenamiento;
import gymapp.modelo.Serie;

public class JsonEntrenamientos {

	public static String convertirCatalogo(CatalogoEjercicios catalogo) {
		StringBuilder json = new StringBuilder("[");
		ArrayList<Ejercicio> ejercicios = catalogo.obtenerEjercicios();
		for (int i = 0; i < ejercicios.size(); i++) {
			if (i > 0) {
				json.append(",");
			}
			Ejercicio ejercicio = ejercicios.get(i);
			json.append("{\"id\":").append(ejercicio.getId());
			json.append(",\"nombre\":").append(texto(ejercicio.getNombre()));
			json.append(",\"grupoMuscular\":").append(texto(ejercicio.getGrupoMuscular())).append("}");
		}
		return json.append("]").toString();
	}

	public static String convertir(CatalogoEntrenamiento catalogo) {
		StringBuilder json = new StringBuilder("[");
		ArrayList<Entrenamiento> entrenamientos = catalogo.obtenerEntrenamientos();
		for (int i = 0; i < entrenamientos.size(); i++) {
			if (i > 0) {
				json.append(",");
			}
			Entrenamiento entrenamiento = entrenamientos.get(i);
			json.append("{\"id\":").append(entrenamiento.getId());
			json.append(",\"nombre\":").append(texto(entrenamiento.getNombre()));
			json.append(",\"fecha\":").append(texto(entrenamiento.getFecha().toString()));
			json.append(",\"ejercicios\":[");
			ArrayList<EjercicioEntrenamiento> ejercicios = entrenamiento.getEjercicios();
			for (int j = 0; j < ejercicios.size(); j++) {
				if (j > 0) {
					json.append(",");
				}
				añadirEjercicio(json, ejercicios.get(j));
			}
			json.append("]}");
		}
		return json.append("]").toString();
	}

	private static void añadirEjercicio(StringBuilder json, EjercicioEntrenamiento ejercicio) {
		json.append("{\"orden\":").append(ejercicio.getOrden());
		json.append(",\"nombre\":").append(texto(ejercicio.getEjercicio().getNombre()));
		json.append(",\"grupoMuscular\":").append(texto(ejercicio.getEjercicio().getGrupoMuscular()));
		json.append(",\"numeroSuperset\":").append(ejercicio.getNumeroSuperset());
		json.append(",\"series\":[");
		for (int numero = 1; numero <= ejercicio.obtenerCantidadSeries(); numero++) {
			if (numero > 1) {
				json.append(",");
			}
			Serie serie = ejercicio.obtenerSerie(numero);
			json.append("{\"numero\":").append(serie.getNumero());
			json.append(",\"peso\":").append(serie.getPeso());
			json.append(",\"repeticiones\":").append(serie.getRepeticiones());
			json.append(",\"descanso\":").append(serie.getTiempoDescanso()).append("}");
		}
		json.append("]}");
	}

	public static String error(String mensaje) {
		return "{\"error\":" + texto(mensaje) + "}";
	}

	private static String texto(String valor) {
		StringBuilder json = new StringBuilder("\"");
		for (int i = 0; i < valor.length(); i++) {
			char caracter = valor.charAt(i);
			if (caracter == '"' || caracter == '\\') {
				json.append('\\').append(caracter);
			} else if (caracter < ' ') {
				json.append(String.format("\\u%04x", (int) caracter));
			} else {
				json.append(caracter);
			}
		}
		return json.append("\"").toString();
	}
}
