package gymapp.catalogo;

import java.util.ArrayList;

import gymapp.modelo.Ejercicio;

public class CatalogoEjercicios {
	
	private ArrayList<Ejercicio> ejercicios;	
	
	
	public CatalogoEjercicios() {
		this.ejercicios = new ArrayList<>();
	}
	
	public void añadirEjercicio(Ejercicio e1) {
		ejercicios.add(e1);
	}

	public Ejercicio crearEjercicio(String nombre, String grupoMuscular) {
		if (nombre == null || nombre.trim().isEmpty() || grupoMuscular == null || grupoMuscular.trim().isEmpty()) {
			throw new IllegalArgumentException("Introduce el nombre y el grupo muscular.");
		}
		int id = 1;
		while (buscar(id) != null) {
			id++;
		}
		Ejercicio ejercicio = new Ejercicio(id, nombre.trim(), grupoMuscular.trim());
		añadirEjercicio(ejercicio);
		return ejercicio;
	}
	
	public void eliminarEjercicio(Ejercicio e1) {
		ejercicios.remove(e1);
	}
	
	public ArrayList<Ejercicio> obtenerEjercicios() {
		return new ArrayList<>(ejercicios);
	}

	public void mostrarEjercicios() {
		for(int i = 0; i < ejercicios.size();i++) {
			System.out.println(ejercicios.get(i));
		}
	}
	
	public Ejercicio buscar(int id) {
		int pos = -1;
		boolean encontrado = false;
		Ejercicio e1;
		for(int i = 0; i < ejercicios.size() && !encontrado;i++) {
			if(id == ejercicios.get(i).getId()) {
				encontrado = true;
				pos = i;
			}
		}
		if(pos == -1) {
			return null;
		}
		else {
			e1 = ejercicios.get(pos);
			return e1;
		}	
	}
	
	public int obtenerCantidadEjercicios() {
	    return this.ejercicios.size();
	}
	

}
