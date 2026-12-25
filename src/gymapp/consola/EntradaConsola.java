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

	public static int leerEnRango(Scanner sc, int maximo) {
		int numero = leerEntero(sc);
		while (numero < 1 || numero > maximo) {
			System.out.println("Introduce un número del 1 al " + maximo + ":");
			numero = leerEntero(sc);
		}
		return numero;
	}

	public static boolean confirmarEliminacion(Scanner sc) {
		String respuesta = sc.nextLine().trim();
		while (!respuesta.equalsIgnoreCase("si") && !respuesta.equalsIgnoreCase("sí")
				&& !respuesta.equalsIgnoreCase("no")) {
			System.out.println("Introduce sí o no:");
			respuesta = sc.nextLine().trim();
		}
		return !respuesta.equalsIgnoreCase("no");
	}

	public static int leerRepeticiones(Scanner sc) {
		System.out.println("Número de repeticiones:");
		int repeticiones = leerEntero(sc);
		while (repeticiones <= 0) {
			System.out.println("Introduce al menos una repetición:");
			repeticiones = leerEntero(sc);
		}
		return repeticiones;
	}

	public static int leerDescanso(Scanner sc) {
		System.out.println("Tiempo de descanso en segundos:");
		int descanso = leerEntero(sc);
		while (descanso < 0) {
			System.out.println("Introduce un descanso igual o mayor que cero:");
			descanso = leerEntero(sc);
		}
		return descanso;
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
