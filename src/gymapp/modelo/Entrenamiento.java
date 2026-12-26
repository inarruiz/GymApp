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

	public void añadirEjercicioDelCatalogo(Ejercicio ejercicio) {
		añadirEjercicio(new EjercicioEntrenamiento(ejercicio, ejercicios.size() + 1));
	}

	public EjercicioEntrenamiento obtenerEjercicio(int posicion) {
		if (posicion < 1 || posicion > ejercicios.size()) {
			throw new IllegalArgumentException("La posición del ejercicio no es válida.");
		}
		return ejercicios.get(posicion - 1);
	}
	
	public int obtenerCantidadSupersets() {
		int agrupados = 0;
		for (EjercicioEntrenamiento ejercicio : ejercicios) {
			if (ejercicio.getNumeroSuperset() != 0) {
				agrupados++;
			}
		}
		return agrupados / 2;
	}

	public boolean crearSuperset(int primeraPosicion, int segundaPosicion) {
		return crearSuperset(obtenerEjercicio(primeraPosicion), obtenerEjercicio(segundaPosicion));
	}

	public boolean crearSuperset(EjercicioEntrenamiento primero, EjercicioEntrenamiento segundo) {
		if (primero == segundo || !ejercicios.contains(primero) || !ejercicios.contains(segundo)) {
			return false;
		}
		if (primero.getNumeroSuperset() != 0 || segundo.getNumeroSuperset() != 0) {
			return false;
		}

		int numero = obtenerCantidadSupersets() + 1;
		primero.setNumeroSuperset(numero);
		segundo.setNumeroSuperset(numero);
		ejercicios.remove(segundo);
		ejercicios.add(ejercicios.indexOf(primero) + 1, segundo);
		actualizarOrden();
		return true;
	}

	public boolean deshacerSuperset(int numero) {
		if (numero <= 0) {
			return false;
		}
		boolean encontrado = false;
		for (EjercicioEntrenamiento ejercicio : ejercicios) {
			if (ejercicio.getNumeroSuperset() == numero) {
				ejercicio.setNumeroSuperset(0);
				encontrado = true;
			}
		}
		actualizarOrden();
		return encontrado;
	}

	public void eliminarEjercicio(EjercicioEntrenamiento ejercicio) {
		if (!ejercicios.remove(ejercicio)) {
			return;
		}
		if (ejercicio.getNumeroSuperset() != 0) {
			deshacerSuperset(ejercicio.getNumeroSuperset());
			ejercicio.setNumeroSuperset(0);
		} else {
			actualizarOrden();
		}
	}

	public boolean moverEjercicio(EjercicioEntrenamiento ejercicio, int nuevaPosicion) {
		if (nuevaPosicion < 1 || nuevaPosicion > ejercicios.size() || !ejercicios.contains(ejercicio)) {
			return false;
		}
		if (ejercicio.getOrden() == nuevaPosicion) {
			return true;
		}
		if (ejercicio.getNumeroSuperset() != 0) {
			return false;
		}

		// Al avanzar, el ejercicio se inserta después de la posición de destino original.
		int limite = nuevaPosicion - 1;
		if (nuevaPosicion > ejercicio.getOrden()) {
			limite++;
		}
		if (limite > 0 && limite < ejercicios.size()) {
			int anterior = ejercicios.get(limite - 1).getNumeroSuperset();
			if (anterior != 0 && anterior == ejercicios.get(limite).getNumeroSuperset()) {
				return false;
			}
		}
		ejercicios.remove(ejercicio);
		ejercicios.add(nuevaPosicion - 1, ejercicio);
		actualizarOrden();
		return true;
	}

	private void actualizarOrden() {
		int numeroSuperset = 0;
		int supersetAnterior = 0;
		for (int i = 0; i < ejercicios.size(); i++) {
			EjercicioEntrenamiento ejercicio = ejercicios.get(i);
			ejercicio.setOrden(i + 1);
			int supersetActual = ejercicio.getNumeroSuperset();
			if (supersetActual != 0) {
				if (supersetActual != supersetAnterior) {
					numeroSuperset++;
				}
				ejercicio.setNumeroSuperset(numeroSuperset);
			}
			supersetAnterior = supersetActual;
		}
	}

	public void mostrarEjercicios() {
		if (ejercicios.isEmpty()) {
			System.out.println("Este entrenamiento todavía no tiene ejercicios.");
		}
		for (EjercicioEntrenamiento ejercicio : ejercicios) {
			System.out.println(ejercicio.getOrden() + ". " + ejercicio.getEjercicio().getNombre()
					+ " | Series: " + ejercicio.obtenerCantidadSeries() + ejercicio.textoSuperset());
		}
	}

	@Override
	public String toString() {
		return "Entrenamiento [id=" + id + ", fecha=" + fecha + ", nombre=" + nombre + ", ejercicios=" + ejercicios
				+ "]";
	}

	
	
	
}
