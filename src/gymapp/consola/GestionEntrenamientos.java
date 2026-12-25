package gymapp.consola;

import java.util.Scanner;
import java.time.LocalDate;

import gymapp.catalogo.CatalogoEjercicios;
import gymapp.catalogo.CatalogoEntrenamiento;
import gymapp.modelo.Ejercicio;
import gymapp.modelo.EjercicioEntrenamiento;
import gymapp.modelo.Entrenamiento;
import gymapp.modelo.Serie;
import gymapp.web.ServidorWeb;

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

		Ejercicio ejercicio = seleccionarEjercicioDelCatalogo(sc, catalogoEjercicios);
		if (ejercicio == null) {
			return;
		}

		int orden = entrenamiento.getEjercicios().size() + 1;
		EjercicioEntrenamiento ejercicioEntrenamiento = new EjercicioEntrenamiento(ejercicio, orden);
		entrenamiento.añadirEjercicio(ejercicioEntrenamiento);
		System.out.println("Ejercicio añadido al entrenamiento:");
		System.out.println(entrenamiento);
	}

	private static Ejercicio seleccionarEjercicioDelCatalogo(Scanner sc, CatalogoEjercicios catalogo) {
		if (catalogo.obtenerCantidadEjercicios() == 0) {
			System.out.println("Primero debes añadir un ejercicio al catálogo.");
			return null;
		}
		catalogo.mostrarEjercicios();
		System.out.println("Introduce el ID del ejercicio:");
		int id = EntradaConsola.leerIdPositivo(sc);
		Ejercicio ejercicio = catalogo.buscar(id);
		if (ejercicio == null) {
			System.out.println("Ejercicio no encontrado.");
		}
		return ejercicio;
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
		return seleccionarEjercicio(sc, entrenamiento);
	}

	private static EjercicioEntrenamiento seleccionarEjercicio(Scanner sc, Entrenamiento entrenamiento) {
		entrenamiento.mostrarEjercicios();
		if (entrenamiento.getEjercicios().isEmpty()) {
			return null;
		}
		System.out.println("Introduce la posición del ejercicio en el entrenamiento:");
		int posicion = EntradaConsola.leerEnRango(sc, entrenamiento.getEjercicios().size());
		return entrenamiento.getEjercicios().get(posicion - 1);
	}

	public static void registrarSerie(Scanner sc, CatalogoEntrenamiento catalogo) {
		EjercicioEntrenamiento ejercicio = seleccionarEjercicio(sc, catalogo);
		if (ejercicio == null) {
			return;
		}

		System.out.println("Peso en kg:");
		double peso = EntradaConsola.leerPeso(sc);
		int repeticiones = EntradaConsola.leerRepeticiones(sc);
		int descanso = EntradaConsola.leerDescanso(sc);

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

	public static void editarEjercicioDeEntrenamiento(Scanner sc, CatalogoEntrenamiento catalogo,
			CatalogoEjercicios catalogoEjercicios) {
		Entrenamiento entrenamiento = seleccionarEntrenamiento(sc, catalogo);
		if (entrenamiento == null) {
			return;
		}
		EjercicioEntrenamiento ejercicio = seleccionarEjercicio(sc, entrenamiento);
		if (ejercicio == null) {
			return;
		}

		System.out.println("1. Cambiar ejercicio y conservar sus series");
		System.out.println("2. Cambiar posición");
		System.out.println("3. Volver");
		int opcion = EntradaConsola.leerEnRango(sc, 3);
		if (opcion == 1) {
			Ejercicio nuevoEjercicio = seleccionarEjercicioDelCatalogo(sc, catalogoEjercicios);
			if (nuevoEjercicio == null) {
				return;
			}
			ejercicio.setEjercicio(nuevoEjercicio);
		} else if (opcion == 2) {
			System.out.println("Introduce la nueva posición:");
			int nuevaPosicion = EntradaConsola.leerEnRango(sc, entrenamiento.getEjercicios().size());
			if (!entrenamiento.moverEjercicio(ejercicio, nuevaPosicion)) {
				System.out.println("Ese cambio separaría un superset. Deshazlo primero desde la opción 13.");
				return;
			}
		} else {
			return;
		}
		System.out.println("Ejercicio actualizado.");
		entrenamiento.mostrarEjercicios();
	}

	public static void eliminarEjercicioDeEntrenamiento(Scanner sc, CatalogoEntrenamiento catalogo) {
		Entrenamiento entrenamiento = seleccionarEntrenamiento(sc, catalogo);
		if (entrenamiento == null) {
			return;
		}
		EjercicioEntrenamiento ejercicio = seleccionarEjercicio(sc, entrenamiento);
		if (ejercicio == null) {
			return;
		}

		ejercicio.mostrarSeries();
		System.out.println("¿Eliminar este ejercicio del entrenamiento junto con todas sus series? (sí/no)");
		if (EntradaConsola.confirmarEliminacion(sc)) {
			entrenamiento.eliminarEjercicio(ejercicio);
			System.out.println("Ejercicio eliminado del entrenamiento.");
			entrenamiento.mostrarEjercicios();
		} else {
			System.out.println("Eliminación cancelada.");
		}
	}

	private static Serie seleccionarSerie(Scanner sc, EjercicioEntrenamiento ejercicio) {
		ejercicio.mostrarSeries();
		if (ejercicio.obtenerCantidadSeries() == 0) {
			return null;
		}
		System.out.println("Introduce el número de la serie:");
		int numero = EntradaConsola.leerEnRango(sc, ejercicio.obtenerCantidadSeries());
		return ejercicio.obtenerSerie(numero);
	}

	public static void editarSerie(Scanner sc, CatalogoEntrenamiento catalogo) {
		EjercicioEntrenamiento ejercicio = seleccionarEjercicio(sc, catalogo);
		if (ejercicio == null) {
			return;
		}
		Serie serie = seleccionarSerie(sc, ejercicio);
		if (serie == null) {
			return;
		}

		System.out.println("1. Cambiar peso");
		System.out.println("2. Cambiar repeticiones");
		System.out.println("3. Cambiar descanso");
		System.out.println("4. Cambiar los tres datos");
		System.out.println("5. Volver");
		int opcion = EntradaConsola.leerEnRango(sc, 5);
		if (opcion == 5) {
			return;
		}
		if (opcion == 1 || opcion == 4) {
			System.out.println("Peso en kg:");
			serie.setPeso(EntradaConsola.leerPeso(sc));
		}
		if (opcion == 2 || opcion == 4) {
			serie.setRepeticiones(EntradaConsola.leerRepeticiones(sc));
		}
		if (opcion == 3 || opcion == 4) {
			serie.setTiempoDescanso(EntradaConsola.leerDescanso(sc));
		}
		System.out.println("Serie actualizada.");
		ejercicio.mostrarSeries();
	}

	public static void eliminarSerie(Scanner sc, CatalogoEntrenamiento catalogo) {
		EjercicioEntrenamiento ejercicio = seleccionarEjercicio(sc, catalogo);
		if (ejercicio == null) {
			return;
		}
		Serie serie = seleccionarSerie(sc, ejercicio);
		if (serie == null) {
			return;
		}

		System.out.println("¿Eliminar la serie " + serie.getNumero() + "? (sí/no)");
		if (EntradaConsola.confirmarEliminacion(sc)) {
			ejercicio.eliminarSerie(serie);
			System.out.println("Serie eliminada.");
			ejercicio.mostrarSeries();
		} else {
			System.out.println("Eliminación cancelada.");
		}
	}

	public static void organizarSupersets(Scanner sc, CatalogoEntrenamiento catalogo) {
		Entrenamiento entrenamiento = seleccionarEntrenamiento(sc, catalogo);
		if (entrenamiento == null) {
			return;
		}

		int cantidad = entrenamiento.getEjercicios().size();
		if (cantidad < 2) {
			System.out.println("Necesitas al menos dos ejercicios en el entrenamiento para crear un superset.");
			return;
		}

		entrenamiento.mostrarEjercicios();
		System.out.println("1. Crear superset");
		System.out.println("2. Deshacer superset");
		System.out.println("3. Volver");
		int opcion = EntradaConsola.leerEnRango(sc, 3);

		if (opcion == 1) {
			crearSuperset(sc, entrenamiento);
		} else if (opcion == 2) {
			int cantidadSupersets = entrenamiento.obtenerCantidadSupersets();
			if (cantidadSupersets == 0) {
				System.out.println("Este entrenamiento todavía no tiene supersets.");
				return;
			}
			System.out.println("Introduce el número del superset que quieres deshacer:");
			int numero = EntradaConsola.leerEnRango(sc, cantidadSupersets);
			entrenamiento.deshacerSuperset(numero);
			System.out.println("Superset deshecho. Se conservan los ejercicios y sus series.");
			entrenamiento.mostrarEjercicios();
		}
	}

	private static void crearSuperset(Scanner sc, Entrenamiento entrenamiento) {
		int cantidad = entrenamiento.getEjercicios().size();
		if (cantidad - entrenamiento.obtenerCantidadSupersets() * 2 < 2) {
			System.out.println("Necesitas dos ejercicios que no pertenezcan a ningún superset.");
			return;
		}

		System.out.println("Introduce la posición del primer ejercicio:");
		int primera = EntradaConsola.leerEnRango(sc, cantidad);
		System.out.println("Introduce la posición del segundo ejercicio. Se colocará justo después del primero:");
		int segunda = EntradaConsola.leerEnRango(sc, cantidad);
		EjercicioEntrenamiento primero = entrenamiento.getEjercicios().get(primera - 1);
		EjercicioEntrenamiento segundo = entrenamiento.getEjercicios().get(segunda - 1);
		if (!entrenamiento.crearSuperset(primero, segundo)) {
			System.out.println("Elige dos posiciones distintas que no pertenezcan a otro superset.");
			return;
		}
		System.out.println("Superset creado.");
		entrenamiento.mostrarEjercicios();
	}

	public static void gestionarEntrenamientos(Scanner sc, CatalogoEntrenamiento catalogo,
			CatalogoEjercicios catalogoEjercicios, ServidorWeb servidor) {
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
					+ "9. Editar ejercicio de un entrenamiento\r\n"
					+ "10. Eliminar ejercicio de un entrenamiento\r\n"
					+ "11. Editar serie\r\n"
					+ "12. Eliminar serie\r\n"
					+ "13. Organizar supersets\r\n"
					+ "14. Volver\r\n"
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
				editarEjercicioDeEntrenamiento(sc, catalogo, catalogoEjercicios);
				break;
			case 10:
				eliminarEjercicioDeEntrenamiento(sc, catalogo);
				break;
			case 11:
				editarSerie(sc, catalogo);
				break;
			case 12:
				eliminarSerie(sc, catalogo);
				break;
			case 13:
				organizarSupersets(sc, catalogo);
				break;
			case 14:
				System.out.println("Volviendo al menú principal");
				break;	
			default:
				System.out.println("Introduce una opción del 1 al 14.");
			}
			servidor.actualizar();
		}while(opcion != 14);
		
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
