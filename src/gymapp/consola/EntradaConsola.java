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

	public static double leerPeso(Scanner sc) {
		while (true) {
			String texto = sc.nextLine().trim().replace(',', '.');
			if (esDecimalPositivoOCero(texto)) {
				double peso = Double.parseDouble(texto);
				if (Double.isFinite(peso)) {
					return peso;
				}
			}
			System.out.println("Introduce un peso en kg igual o mayor que cero:");
		}
	}

	private static boolean esDecimalPositivoOCero(String texto) {
		boolean tienePunto = false;
		boolean tieneDigitos = false;
		for (int i = 0; i < texto.length(); i++) {
			char caracter = texto.charAt(i);
			if (caracter >= '0' && caracter <= '9') {
				tieneDigitos = true;
			} else if (caracter == '.' && !tienePunto) {
				tienePunto = true;
			} else {
				return false;
			}
		}
		return tieneDigitos;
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
