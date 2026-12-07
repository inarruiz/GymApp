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
					+ "4. Volver\r\n"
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
				buscarEjercicio(sc, catalogo);
				break;
			case 4:
				System.out.println("Volviendo al menu principal");
				break;
			default:
				System.out.println("Error, introduce una opcion del 1 al 4");
			}
		}while(opcion != 4);
		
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
