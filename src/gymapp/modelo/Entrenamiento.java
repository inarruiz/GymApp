package gymapp.modelo;

import java.time.LocalDate;
import java.util.ArrayList;

public class Entrenamiento {

	private int id;
	private LocalDate fecha;
	private String nombre;
	private ArrayList<EjercicioEntrenamiento> ejercicios = new ArrayList<>();
	
	public Entrenamiento(int id,String nombre, LocalDate fecha) {
		this.id = id;
		this.nombre = nombre;
		this.fecha = fecha;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}

	public ArrayList<EjercicioEntrenamiento> getEjercicios() {
		return ejercicios;
	}
	
	public void añadirEjercicio(EjercicioEntrenamiento ejercicio){
		ejercicios.add(ejercicio);
	}
	
	public void eliminarEjercicio(EjercicioEntrenamiento ejercicio) {
		ejercicios.remove(ejercicio);
		actualizarOrden();
	}

	public void moverEjercicio(EjercicioEntrenamiento ejercicio, int nuevaPosicion) {
		if (nuevaPosicion < 1 || nuevaPosicion > ejercicios.size() || !ejercicios.contains(ejercicio)) {
			return;
		}
		ejercicios.remove(ejercicio);
		ejercicios.add(nuevaPosicion - 1, ejercicio);
		actualizarOrden();
	}

	private void actualizarOrden() {
		for (int i = 0; i < ejercicios.size(); i++) {
			ejercicios.get(i).setOrden(i + 1);
		}
	}

	public void mostrarEjercicios() {
		if (ejercicios.isEmpty()) {
			System.out.println("Este entrenamiento todavía no tiene ejercicios.");
		}
		for (EjercicioEntrenamiento ejercicio : ejercicios) {
			System.out.println(ejercicio.getOrden() + ". " + ejercicio.getEjercicio().getNombre()
					+ " | Series: " + ejercicio.obtenerCantidadSeries());
		}
	}

	@Override
	public String toString() {
		return "Entrenamiento [id=" + id + ", fecha=" + fecha + ", nombre=" + nombre + ", ejercicios=" + ejercicios
				+ "]";
	}

	
	
	
}
