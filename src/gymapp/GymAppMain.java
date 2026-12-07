package gymapp;

import java.util.Scanner;

public class GymAppMain {
	
	public static void gestionarEjercicios(Scanner sc) {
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
				break;
			case 2:
				break;
			case 3:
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
					gestionarEjercicios(sc);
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
