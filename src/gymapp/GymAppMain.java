package gymapp;

import java.time.LocalDate;

public class GymAppMain {

	public static void main(String[] args) {
		Entrenamiento entreno1 = new Entrenamiento(1,LocalDate.of(2026, 12, 7));
		Ejercicio ej1 = new Ejercicio(1,"Press banca","Pecho");
		Ejercicio ej2 = new Ejercicio(2,"Dominadas", "Espalda");
		EjercicioEntrenamiento ejercicio1 = new EjercicioEntrenamiento(ej1,1);
		EjercicioEntrenamiento ejercicio2 = new EjercicioEntrenamiento(ej2,2);
		Serie s1 = new Serie(1,50,12,180);
		Serie s2 = new Serie(2,50,10,180);
		Serie s3 = new Serie(3,50,8,180);
		ejercicio1.añadirSerie(s1);
		ejercicio1.añadirSerie(s2);
		ejercicio1.añadirSerie(s3);
		entreno1.añadirEjercicio(ejercicio1);
		entreno1.añadirEjercicio(ejercicio2);
		
		
		System.out.println(entreno1.toString());
		entreno1.mostrarEjercicios();
	}

}
