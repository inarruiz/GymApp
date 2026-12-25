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
	
	public int obtenerCantidadSeries() {
		return aSerie.size();
	}

	public Serie obtenerSerie(int numero) {
		return aSerie.get(numero - 1);
	}

	public void eliminarSerie(Serie serie) {
		aSerie.remove(serie);
		for (int i = 0; i < aSerie.size(); i++) {
			aSerie.get(i).setNumero(i + 1);
		}
	}

	public void mostrarSeries() {
		System.out.println(orden + ". " + ejercicio.getNombre());
		if (aSerie.isEmpty()) {
			System.out.println("Este ejercicio todavía no tiene series registradas.");
		}
		for (Serie serie : aSerie) {
			serie.mostrar();
		}
	}

	@Override
	public String toString() {
		return "EjercicioEntrenamiento [ejercicio=" + ejercicio + ", orden=" + orden + ", aSerie=" + aSerie + "]";
	}
	
	
	
	
	
}
