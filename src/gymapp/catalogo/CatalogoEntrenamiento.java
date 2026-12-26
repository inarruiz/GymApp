package gymapp.catalogo;

import java.time.LocalDate;
import java.util.ArrayList;

import gymapp.modelo.Entrenamiento;

public class CatalogoEntrenamiento {
	
	private ArrayList<Entrenamiento> entrenamientos;
	
	public CatalogoEntrenamiento() {
		this.entrenamientos = new ArrayList<>();
	}
	
	public void añadirEntrenamiento(Entrenamiento e1) {
		entrenamientos.add(e1);
	}

	public int crearEntrenamiento(String nombre) {
		if (nombre == null || nombre.trim().isEmpty()) {
			throw new IllegalArgumentException("Introduce el nombre del entrenamiento.");
		}
		int id = 1;
		while (buscar(id) != null) {
			id++;
		}
		añadirEntrenamiento(new Entrenamiento(id, nombre.trim(), LocalDate.now()));
		return id;
	}
	
	public void eliminarEntrenamiento(Entrenamiento e1) {
		entrenamientos.remove(e1);
	}
	
	public void mostrarEntrenamiento() {
		for(int i = 0; i < entrenamientos.size();i++) {
			System.out.println(entrenamientos.get(i));
		}
	}
	
	public ArrayList<Entrenamiento> obtenerEntrenamientos() {
		return new ArrayList<>(entrenamientos);
	}

	public void mostrarResumen() {
		for (Entrenamiento entrenamiento : entrenamientos) {
			System.out.println("ID " + entrenamiento.getId() + " | " + entrenamiento.getNombre()
					+ " | " + entrenamiento.getFecha());
		}
	}

	public Entrenamiento buscar(int id) {
		int pos = -1;
		boolean encontrado = false;
		Entrenamiento e1;
		for(int i = 0; i < entrenamientos.size() && !encontrado;i++) {
			if(id == entrenamientos.get(i).getId()) {
				encontrado = true;
				pos = i;
			}
		}
		if(pos == -1) {
			return null;
		}
		else {
			e1 = entrenamientos.get(pos);
			return e1;
		}	
	}
	
	public int obtenerCantidadEntrenamiento() {
	    return this.entrenamientos.size();
	}

}
