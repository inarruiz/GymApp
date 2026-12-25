package gymapp.consola;

import java.util.Scanner;
import java.time.LocalDate;

import gymapp.catalogo.CatalogoEjercicios;
import gymapp.catalogo.CatalogoEntrenamiento;
import gymapp.modelo.Ejercicio;
import gymapp.modelo.EjercicioEntrenamiento;
import gymapp.modelo.Entrenamiento;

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

		catalogoEntrenamientos.mostrarEntrenamiento();
		System.out.println("Introduce el ID del entrenamiento:");
		int idEntrenamiento = EntradaConsola.leerIdPositivo(sc);
		Entrenamiento entrenamiento = catalogoEntrenamientos.buscar(idEntrenamiento);
		if (entrenamiento == null) {
			System.out.println("Entrenamiento no encontrado.");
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
					+ "7. Volver\r\n"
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
				System.out.println("Volviendo al menú principal");
				break;	
			default:
				System.out.println("Introduce una opción del 1 al 7.");
			}
		}while(opcion != 7);
		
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
