package gymapp;

import java.util.Scanner;

import gymapp.catalogo.CatalogoEjercicios;
import gymapp.catalogo.CatalogoEntrenamiento;
import gymapp.consola.EntradaConsola;
import gymapp.consola.GestionEjercicios;
import gymapp.consola.GestionEntrenamientos;

public class GymAppMain {
	
	
	
	public static void main(String[] args) {
		CatalogoEjercicios catalogo = new CatalogoEjercicios();
		CatalogoEntrenamiento aCatalogoEntrenamientos = new CatalogoEntrenamiento();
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
			opcion = EntradaConsola.leerEntero(sc);
				
			switch(opcion) {
				case 1:
					GestionEjercicios.gestionarEjercicios(sc, catalogo);
					break;
				case 2:
					GestionEntrenamientos.gestionarEntrenamientos(sc, aCatalogoEntrenamientos, catalogo);
					break;
				case 3:
					System.out.println("Hasta pronto");
					sc.close();
					break;
				default:
					System.out.println("Introduce una opción del 1 al 3.");
			}
		}while(opcion != 3);
		
	}
	
	

}
