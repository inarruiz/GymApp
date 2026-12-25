package gymapp.consola;

import java.util.Scanner;
import java.time.LocalDate;

import gymapp.catalogo.CatalogoEjercicios;
import gymapp.catalogo.CatalogoEntrenamiento;
import gymapp.modelo.Ejercicio;
import gymapp.modelo.EjercicioEntrenamiento;
import gymapp.modelo.Entrenamiento;
import gymapp.modelo.Serie;

public class GestionEntrenamientos {
	public static void añadirEntrenamiento(Scanner sc, CatalogoEntrenamiento catalogo) {
		int id;
		String nombre;
		LocalDate fecha;
		System.out.println("ID del entrenamiento:");
		id = EntradaConsola.leerIdPositivo(sc);
		while (catalogo.buscar(id) != null) {
			System.out.println("Ese ID ya existe. Introduce otro ID:");
			id = EntradaConsola.leerIdPositivo(sc);
		}

		System.out.println("Nombre del entrenamiento:");
		nombre = sc.nextLine();
		while(nombre.isBlank()) {
			System.out.println("El nombre no puede estar vacío.");
			nombre = sc.nextLine();
		}
		fecha = LocalDate.now();
		
		Entrenamiento entrenamiento1 = new Entrenamiento(id,nombre,fecha);
		catalogo.añadirEntrenamiento(entrenamiento1);
		System.out.println("Entrenamiento añadido correctamente");
	}
	
	public static void mostrarEntrenamientos(CatalogoEntrenamiento catalogo) {
		catalogo.mostrarEntrenamiento();
	}
	
	public static void buscarEntrenamiento(Scanner sc, CatalogoEntrenamiento catalogo) {
		int id;
		Entrenamiento e1;
		System.out.println("¿Qué entrenamiento buscas? Introduce su ID:");
		id = EntradaConsola.leerIdPositivo(sc);
		e1 = catalogo.buscar(id);
		if(e1 == null) {
			System.out.println("No se ha encontrado el entrenamiento que buscas");
		}
		else {
			System.out.println(e1.toString());
		}
	}
	
	public static void añadirEjercicioAEntrenamiento(Scanner sc, CatalogoEntrenamiento catalogoEntrenamientos,CatalogoEjercicios catalogoEjercicios) {
		if (catalogoEntrenamientos.obtenerCantidadEntrenamiento() == 0) {
			System.out.println("Primero debes añadir un entrenamiento.");
			return;
		}
		if (catalogoEjercicios.obtenerCantidadEjercicios() == 0) {
			System.out.println("Primero debes añadir un ejercicio al catálogo.");
			return;
		}

		Entrenamiento entrenamiento = seleccionarEntrenamiento(sc, catalogoEntrenamientos);
		if (entrenamiento == null) {
			return;
		}

		catalogoEjercicios.mostrarEjercicios();
		System.out.println("Introduce el ID del ejercicio:");
		int idEjercicio = EntradaConsola.leerIdPositivo(sc);
		Ejercicio ejercicio = catalogoEjercicios.buscar(idEjercicio);
		if (ejercicio == null) {
			System.out.println("Ejercicio no encontrado.");
			return;
		}

		int orden = entrenamiento.getEjercicios().size() + 1;
		EjercicioEntrenamiento ejercicioEntrenamiento = new EjercicioEntrenamiento(ejercicio, orden);
		entrenamiento.añadirEjercicio(ejercicioEntrenamiento);
		System.out.println("Ejercicio añadido al entrenamiento:");
		System.out.println(entrenamiento);
	}

	private static Entrenamiento seleccionarEntrenamiento(Scanner sc, CatalogoEntrenamiento catalogo) {
		if (catalogo.obtenerCantidadEntrenamiento() == 0) {
			System.out.println("Primero debes añadir un entrenamiento.");
			return null;
		}
		catalogo.mostrarResumen();
		System.out.println("Introduce el ID del entrenamiento:");
		int id = EntradaConsola.leerIdPositivo(sc);
		Entrenamiento entrenamiento = catalogo.buscar(id);
		if (entrenamiento == null) {
			System.out.println("Entrenamiento no encontrado.");
		}
		return entrenamiento;
	}

	private static EjercicioEntrenamiento seleccionarEjercicio(Scanner sc, CatalogoEntrenamiento catalogo) {
		Entrenamiento entrenamiento = seleccionarEntrenamiento(sc, catalogo);
		if (entrenamiento == null) {
			return null;
		}
		if (entrenamiento.getEjercicios().isEmpty()) {
			System.out.println("Este entrenamiento todavía no tiene ejercicios.");
			return null;
		}

		for (EjercicioEntrenamiento ejercicio : entrenamiento.getEjercicios()) {
			System.out.println(ejercicio.getOrden() + ". " + ejercicio.getEjercicio().getNombre());
		}
		System.out.println("Introduce la posición del ejercicio en el entrenamiento:");
		int posicion = EntradaConsola.leerEntero(sc);
		while (posicion < 1 || posicion > entrenamiento.getEjercicios().size()) {
			System.out.println("Introduce una posición del 1 al " + entrenamiento.getEjercicios().size() + ":");
			posicion = EntradaConsola.leerEntero(sc);
		}
		return entrenamiento.getEjercicios().get(posicion - 1);
	}

	public static void registrarSerie(Scanner sc, CatalogoEntrenamiento catalogo) {
		EjercicioEntrenamiento ejercicio = seleccionarEjercicio(sc, catalogo);
		if (ejercicio == null) {
			return;
		}

		System.out.println("Peso en kg:");
		double peso = EntradaConsola.leerPeso(sc);
		System.out.println("Número de repeticiones:");
		int repeticiones = EntradaConsola.leerEntero(sc);
		while (repeticiones <= 0) {
			System.out.println("Introduce al menos una repetición:");
			repeticiones = EntradaConsola.leerEntero(sc);
		}
		System.out.println("Tiempo de descanso en segundos:");
		int descanso = EntradaConsola.leerEntero(sc);
		while (descanso < 0) {
			System.out.println("Introduce un descanso igual o mayor que cero:");
			descanso = EntradaConsola.leerEntero(sc);
		}

		int numero = ejercicio.obtenerCantidadSeries() + 1;
		Serie serie = new Serie(numero, peso, repeticiones, descanso);
		ejercicio.añadirSerie(serie);
		System.out.println("Serie registrada correctamente.");
		ejercicio.mostrarSeries();
	}

	public static void consultarSeries(Scanner sc, CatalogoEntrenamiento catalogo) {
		EjercicioEntrenamiento ejercicio = seleccionarEjercicio(sc, catalogo);
		if (ejercicio != null) {
			ejercicio.mostrarSeries();
		}
	}

	public static void gestionarEntrenamientos(Scanner sc, CatalogoEntrenamiento catalogo,
			CatalogoEjercicios catalogoEjercicios) {
		int opcion = 0;
		do {
			System.out.println("====== GESTIONAR ENTRENAMIENTOS ======\r\n"
					+ "\r\n"
					+ "1. Añadir entrenamiento\r\n"
					+ "2. Mostrar entrenamiento\r\n"
					+ "3. Buscar entrenamiento\r\n"
					+ "4. Editar nombre del entrenamiento\r\n"
					+ "5. Eliminar entrenamiento\r\n"
					+ "6. Añadir ejercicio a un entrenamiento\r\n"
					+ "7. Registrar serie\r\n"
					+ "8. Consultar series\r\n"
					+ "9. Volver\r\n"
					+ "\r\n"
					+ "Selecciona una opción:");
			opcion = EntradaConsola.leerEntero(sc);
			switch(opcion) {
			case 1:
				añadirEntrenamiento(sc, catalogo);
				break;
			case 2:
				if(catalogo.obtenerCantidadEntrenamiento() == 0) {
					System.out.println("No hay entrenamientos añadidos");
				}
				else {
					catalogo.mostrarEntrenamiento();
				}
				break;
			case 3:
				if(catalogo.obtenerCantidadEntrenamiento() == 0) {
					System.out.println("No hay entrenamientos añadidos");
				}
				else {
					buscarEntrenamiento(sc, catalogo);
				}
				break;
			case 4:
				if(catalogo.obtenerCantidadEntrenamiento() == 0) {
					System.out.println("No hay entrenamientos añadidos");
				}
				else {
					modificarEntrenamiento(sc,catalogo);
				}
				break;
			case 5:
				if(catalogo.obtenerCantidadEntrenamiento() == 0) {
					System.out.println("No hay entrenamientos añadidos");
				}
				else {
					eliminarEntrenamiento(sc,catalogo);
				}
				break;
			case 6:
				añadirEjercicioAEntrenamiento(sc, catalogo, catalogoEjercicios);
				break;
			case 7:
				registrarSerie(sc, catalogo);
				break;
			case 8:
				consultarSeries(sc, catalogo);
				break;
			case 9:
				System.out.println("Volviendo al menú principal");
				break;	
			default:
				System.out.println("Introduce una opción del 1 al 9.");
			}
		}while(opcion != 9);
		
	}
	
	public static void modificarEntrenamiento(Scanner sc, CatalogoEntrenamiento catalogo) {
		int id;
		String nombre;
		Entrenamiento e1 = null;
		
			System.out.println("¿Qué entrenamiento buscas? Introduce su ID:");
			id = EntradaConsola.leerIdPositivo(sc);
			e1 = catalogo.buscar(id);
			
			if(e1 == null) {
			    System.out.println("Entrenamiento no encontrado");
			}
			else {
				System.out.println("Que nombre le quieres poner?");
				nombre = sc.nextLine();
				while(nombre.isBlank()) {
					System.out.println("El nombre no puede estar vacío.");
					nombre = sc.nextLine();
				}
				e1.setNombre(nombre);
				System.out.println("Nombre actualizado");
			}
	}
		
	
	public static void eliminarEntrenamiento(Scanner sc, CatalogoEntrenamiento catalogo) {
		int id;
		String eliminar;
		Entrenamiento e1 = null;
		System.out.println("¿Qué entrenamiento deseas eliminar? Introduce su ID:");
		id = EntradaConsola.leerIdPositivo(sc);
		e1 = catalogo.buscar(id);
		if(e1 == null) {
		    System.out.println("Entrenamiento no encontrado");
		}
		else {
			System.out.println("¿Estás seguro de eliminar el entrenamiento " + e1 + "? (si/no)");
			eliminar = sc.next();
			while(!eliminar.equalsIgnoreCase("si") && !eliminar.equalsIgnoreCase("no")) {
				System.out.println("Error, debes introducir si o no");
				eliminar = sc.next();
			}
			if(eliminar.equalsIgnoreCase("si")) {
				catalogo.eliminarEntrenamiento(e1);
				System.out.println("Entrenamiento eliminado correctamente");
			}
			else {
				System.out.println("Finalmente, no se ha eliminado el entrenamiento");
			}
			
		}
	}

}
