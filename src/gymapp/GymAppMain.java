package gymapp;

import java.util.Scanner;

public class GymAppMain {
	
	public static void añadirEjercicio(Scanner sc, CatalogoEjercicios catalogo) {
		int id;
		String nombre, grupoMuscular;
		System.out.println("ID del ejercicio:");
		id = sc.nextInt();
		while(id <= 0 || catalogo.buscar(id) != null) {
			if(id <= 0) {
				System.out.println("Error, el id no puede ser negativo o 0");
			}
			if(catalogo.buscar(id) != null) {
				System.out.println("Error, ese id ya existe");
			}
			id = sc.nextInt();
		}

		System.out.println("Nombre del ejercicio:");
		sc.nextLine();
		nombre = sc.nextLine();
		while(nombre.isBlank()) {
			System.out.println("El nombre no puede estar vacio");
			nombre = sc.nextLine();
		}
		
		System.out.println("Que grupo muscular ejercita?");
		grupoMuscular = sc.nextLine();
		while(grupoMuscular.isBlank()) {
			System.out.println("El grupo muscular no puede estar vacio");
			grupoMuscular = sc.nextLine();
		}
		Ejercicio ejercicio1 = new Ejercicio(id,nombre,grupoMuscular);
		catalogo.añadirEjercicio(ejercicio1);
		System.out.println("Ejercicio añadido correctamente");
	}
	
	public static void mostrarEjercicios(CatalogoEjercicios catalogo) {
		catalogo.mostrarEjercicios();
	}
	
	public static void buscarEjercicio(Scanner sc, CatalogoEjercicios catalogo) {
		int id;
		Ejercicio e1;
		System.out.println("Que ejercicio buscas?");
		id = sc.nextInt();
		while(id <= 0) {
			System.out.println("Error,el id no puede ser negativo");
			id = sc.nextInt();
		}
		e1 = catalogo.buscar(id);
		if(e1 == null) {
			System.out.println("No se ha encontrado el ejercicio que buscas");
		}
		else {
			System.out.println(e1.toString());
		}
	}
	
	public static void gestionarEjercicios(Scanner sc,CatalogoEjercicios catalogo) {
		int opcion = 0;
		do {
			System.out.println("====== GESTIONAR EJERCICIOS ======\r\n"
					+ "\r\n"
					+ "1. Añadir ejercicio\r\n"
					+ "2. Mostrar ejercicios\r\n"
					+ "3. Buscar ejercicio\r\n"
					+ "4. Editar ejercicio\r\n"
					+ "5. Eliminar ejercicio\r\n"
					+ "6. Volver\r\n"
					+ "\r\n"
					+ "Selecciona una opción:");
			opcion = sc.nextInt();
			switch(opcion) {
			case 1:
				añadirEjercicio(sc, catalogo);
				break;
			case 2:
				if(catalogo.obtenerCantidadEjercicios() == 0) {
					System.out.println("No hay ejercicios añadidos");
				}
				else {
					catalogo.mostrarEjercicios();
				}
				break;
			case 3:
				if(catalogo.obtenerCantidadEjercicios() == 0) {
					System.out.println("No hay ejercicios añadidos");
				}
				else {
					buscarEjercicio(sc, catalogo);
				}
				break;
			case 4:
				if(catalogo.obtenerCantidadEjercicios() == 0) {
					System.out.println("No hay ejercicios añadidos");
				}
				else {
					modificarEjercicio(sc,catalogo);
				}
				break;
			case 5:
				if(catalogo.obtenerCantidadEjercicios() == 0) {
					System.out.println("No hay ejercicios añadidos");
				}
				else {
					eliminarEjercicio(sc,catalogo);
				}
				break;
			case 6:
				System.out.println("Volviendo al menu principal");
				break;	
			default:
				System.out.println("Error, introduce una opcion del 1 al 5");
			}
		}while(opcion != 6);
		
	}
	
	public static void modificarEjercicio(Scanner sc, CatalogoEjercicios catalogo) {
		int opcion = 0;
		int id;
		String nombre, grupoMuscular;
		boolean continuar = true;
		Ejercicio ejercicio = null;
		
			System.out.println("Que ejercicio buscas?");
			id = sc.nextInt();
			ejercicio = catalogo.buscar(id);
			if(ejercicio == null) {
			    continuar = false;
			    System.out.println("Ejercicio no encontrado");
			}
		while(opcion != 4 && continuar){
			System.out.println("=============MODIFICAR EJERCICIO==============");
			System.out.println("1. Modificar nombre\r\n"
					+ "2. Modificar grupo muscular\r\n"
					+ "3. Modificar ambos\r\n"
					+ "4. Volver\r\n"
					+ "\r\n"
					+ "Selecciona una opción:");
			opcion = sc.nextInt();
			switch(opcion) {
				case 1:
					System.out.println("Que nombre le quieres poner?");
					sc.nextLine();
					nombre = sc.nextLine();
					while(nombre.isBlank()) {
						System.out.println("El nombre no puede estar vacio");
						nombre = sc.nextLine();
					}
					ejercicio.setNombre(nombre);
					System.out.println("Nombre actualizado");
					break;
				case 2:
					System.out.println("Que grupo muscular afecta?");
					sc.nextLine();
					grupoMuscular = sc.nextLine();
					while(grupoMuscular.isBlank()) {
						System.out.println("El grupo muscular no puede estar vacio");
						grupoMuscular = sc.nextLine();
					}
					ejercicio.setGrupoMuscular(grupoMuscular);
					System.out.println("Grupo muscular actualizado");
					break;
				case 3:
					System.out.println("Que nombre le quieres poner?");
					sc.nextLine();
					nombre = sc.nextLine();
					while(nombre.isBlank()) {
						System.out.println("El nombre no puede estar vacio");
						nombre = sc.nextLine();
					}
					ejercicio.setNombre(nombre);
					System.out.println("Que grupo muscular afecta?");
					grupoMuscular = sc.nextLine();
					while(grupoMuscular.isBlank()) {
						System.out.println("El grupo muscular no puede estar vacio");
						grupoMuscular = sc.nextLine();
					}
					ejercicio.setGrupoMuscular(grupoMuscular);
					System.out.println("Nombre y grupo muscular actualizado");
					break;
				case 4:
					break;
				default:
					System.out.println("Error, introduce un numero del 1 al 4");
			}
		}
	}
	
	public static void eliminarEjercicio(Scanner sc, CatalogoEjercicios catalogo) {
		int id;
		String eliminar;
		Ejercicio ejercicio = null;
		System.out.println("Que ejercicio deseas eliminar?");
		id = sc.nextInt();
		ejercicio = catalogo.buscar(id);
		if(ejercicio == null) {
		    System.out.println("Ejercicio no encontrado");
		}
		else {
			System.out.println("¿Estás seguro de eliminar el ejercicio " + ejercicio + "? (si/no)");
			eliminar = sc.next();
			while(!eliminar.equalsIgnoreCase("si") && !eliminar.equalsIgnoreCase("no")) {
				System.out.println("Error, debes introducir si o no");
				eliminar = sc.next();
			}
			if(eliminar.equalsIgnoreCase("si")) {
				catalogo.eliminarEjercicio(ejercicio);
				System.out.println("Ejercicio eliminado correctamente");
			}
			else {
				System.out.println("Finalmente, no se ha eliminado el ejercicio");
			}
			
		}
	}
	
	public static void main(String[] args) {
		CatalogoEjercicios catalogo = new CatalogoEjercicios();
		Scanner sc = new Scanner(System.in);
		int opcion;
		do {
			System.out.println("========= GYMTRACKER =========\r\n"
				+ "\r\n"
				+ "1. Gestionar ejercicios\r\n"
				+ "2. Gestionar entrenamientos\r\n"
				+ "3. Salir\r\n"
				+ "\r\n"
				+ "Selecciona una opción:");
				opcion = sc.nextInt();
				
			switch(opcion) {
				case 1:
					gestionarEjercicios(sc, catalogo);
					break;
				case 2:
					break;
				case 3:
					System.out.println("Hasta pronto");
					sc.close();
					break;
				default:
					System.out.println("Error, debes introducir una opcion del 1 al 3");
			}
		}while(opcion != 3);
		
	}
	
	

}
