package gymapp;

import java.io.IOException;
import java.util.Scanner;

import gymapp.catalogo.CatalogoEjercicios;
import gymapp.catalogo.CatalogoEntrenamiento;
import gymapp.consola.EntradaConsola;
import gymapp.consola.GestionEjercicios;
import gymapp.consola.GestionEntrenamientos;
import gymapp.web.ServidorWeb;

public class GymAppMain {
	
	
	
	public static void main(String[] args) {
		CatalogoEjercicios catalogo = new CatalogoEjercicios();
		CatalogoEntrenamiento aCatalogoEntrenamientos = new CatalogoEntrenamiento();
		ServidorWeb servidor = new ServidorWeb(aCatalogoEntrenamientos, catalogo);
		try {
			servidor.iniciar();
			System.out.println("Deja la consola en el menú principal para registrar datos desde la web.");
		} catch (IOException error) {
			System.out.println("No se pudo iniciar la web. Puedes seguir usando la consola.");
		}

		Scanner sc = new Scanner(System.in);
		try {
			ejecutarMenu(sc, catalogo, aCatalogoEntrenamientos, servidor);
		} finally {
			servidor.detener();
			sc.close();
		}
	}

	private static void ejecutarMenu(Scanner sc, CatalogoEjercicios catalogo,
			CatalogoEntrenamiento aCatalogoEntrenamientos, ServidorWeb servidor) {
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
				case 2:
					if (!servidor.entrarConsola()) {
						System.out.println("La web está guardando datos. Vuelve a elegir la opción.");
						break;
					}
					try {
						if (opcion == 1) {
							GestionEjercicios.gestionarEjercicios(sc, catalogo, servidor);
						} else {
							GestionEntrenamientos.gestionarEntrenamientos(sc, aCatalogoEntrenamientos, catalogo, servidor);
						}
					} finally {
						servidor.salirConsola();
					}
					break;
				case 3:
					System.out.println("Hasta pronto");
					break;
				default:
					System.out.println("Introduce una opción del 1 al 3.");
			}
		}while(opcion != 3);
		
	}
	
	

}
