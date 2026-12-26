package gymapp.modelo;

import java.util.ArrayList;

public class EjercicioEntrenamiento {
	private Ejercicio ejercicio;
	private int orden;
	private int numeroSuperset = 0;
	private ArrayList<Serie> aSerie = new ArrayList<Serie>();
	
	public EjercicioEntrenamiento(Ejercicio ejercicio, int orden) {
		this(ejercicio, orden, 0);
	}

	public EjercicioEntrenamiento(Ejercicio ejercicio, int orden, int numeroSuperset) {
		setEjercicio(ejercicio);
		this.orden = orden;
		this.numeroSuperset = numeroSuperset;
	}

	public Ejercicio getEjercicio() {
		return ejercicio;
	}

	public void setEjercicio(Ejercicio ejercicio) {
		// El historial conserva los datos del ejercicio en el momento de añadirlo.
		this.ejercicio = new Ejercicio(ejercicio.getId(), ejercicio.getNombre(), ejercicio.getGrupoMuscular());
	}

	public int getOrden() {
		return orden;
	}

	public void setOrden(int orden) {
		this.orden = orden;
	}
	
	public int getNumeroSuperset() {
		return numeroSuperset;
	}

	void setNumeroSuperset(int numeroSuperset) {
		this.numeroSuperset = numeroSuperset;
	}

	public String textoSuperset() {
		if (numeroSuperset == 0) {
			return "";
		}
		return " | Superset " + numeroSuperset;
	}

	public void añadirSerie(Serie serie) {
		aSerie.add(serie);
	}

	public void registrarSerie(double peso, int repeticiones, int descanso) {
		validarSerie(peso, repeticiones, descanso);
		añadirSerie(new Serie(obtenerCantidadSeries() + 1, peso, repeticiones, descanso));
	}

	public void editarSerie(int numero, double peso, int repeticiones, int descanso) {
		Serie serie = obtenerSerie(numero);
		validarSerie(peso, repeticiones, descanso);
		serie.setPeso(peso);
		serie.setRepeticiones(repeticiones);
		serie.setTiempoDescanso(descanso);
	}

	private void validarSerie(double peso, int repeticiones, int descanso) {
		if (!Double.isFinite(peso) || peso < 0 || repeticiones < 1 || descanso < 0) {
			throw new IllegalArgumentException("El peso y el descanso deben ser cero o positivos. Introduce al menos una repetición.");
		}
	}
	
	public int obtenerCantidadSeries() {
		return aSerie.size();
	}

	public Serie obtenerSerie(int numero) {
		if (numero < 1 || numero > aSerie.size()) {
			throw new IllegalArgumentException("La serie no existe en este ejercicio.");
		}
		return aSerie.get(numero - 1);
	}

	public void eliminarSerie(Serie serie) {
		aSerie.remove(serie);
		for (int i = 0; i < aSerie.size(); i++) {
			aSerie.get(i).setNumero(i + 1);
		}
	}

	public void mostrarSeries() {
		System.out.println(orden + ". " + ejercicio.getNombre() + textoSuperset());
		if (aSerie.isEmpty()) {
			System.out.println("Este ejercicio todavía no tiene series registradas.");
		}
		for (Serie serie : aSerie) {
			serie.mostrar();
		}
	}

	@Override
	public String toString() {
		return "EjercicioEntrenamiento [ejercicio=" + ejercicio + ", orden=" + orden
				+ textoSuperset() + ", aSerie=" + aSerie + "]";
	}
	
	
	
	
	
}
