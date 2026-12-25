package gymapp.consola;

import java.util.Scanner;

public class EntradaConsola {

	public static int leerEntero(Scanner sc) {
		while (!sc.hasNextInt()) {
			sc.nextLine();
			System.out.println("Introduce un número entero:");
		}
		int numero = sc.nextInt();
		sc.nextLine();
		return numero;
	}

	public static int leerIdPositivo(Scanner sc) {
		int id = leerEntero(sc);
		while (id <= 0) {
			System.out.println("El ID debe ser mayor que cero. Introduce otro ID:");
			id = leerEntero(sc);
		}
		return id;
	}
}
