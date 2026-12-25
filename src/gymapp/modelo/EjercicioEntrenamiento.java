package gymapp.modelo;

import java.util.ArrayList;

public class EjercicioEntrenamiento {
	private Ejercicio ejercicio;
	private int orden;
	private ArrayList<Serie> aSerie = new ArrayList<Serie>();
	
	public EjercicioEntrenamiento(Ejercicio ejercicio, int orden) {
		this.ejercicio = ejercicio;
		this.orden = orden;
	}

	public Ejercicio getEjercicio() {
		return ejercicio;
	}

	public void setEjercicio(Ejercicio ejercicio) {
		this.ejercicio = ejercicio;
	}

	public int getOrden() {
		return orden;
	}

	public void setOrden(int orden) {
		this.orden = orden;
	}
	
	public void añadirSerie(Serie serie) {
		aSerie.add(serie);
	}
	
	public void mostrarSeries() {
		for(int i = 0; i < aSerie.size();i++) {
			System.out.println(aSerie.get(i));
		}
	}

	@Override
	public String toString() {
		return "EjercicioEntrenamiento [ejercicio=" + ejercicio + ", orden=" + orden + ", aSerie=" + aSerie + "]";
	}
	
	
	
	
	
}
