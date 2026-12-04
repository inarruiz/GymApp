package gymapp;

public class GymAppMain {

	public static void main(String[] args) {
		CatalogoEjercicios catalogo1 = new CatalogoEjercicios();
		Ejercicio e1 = new Ejercicio(1,"Press banca","pecho");
		Ejercicio e2 = new Ejercicio(2,"curl biceps","biceps");
		Ejercicio e3 = new Ejercicio(3,"Dominadas","espalda");
		CatalogoEjercicios catalogo2 = new CatalogoEjercicios();
		
		catalogo1.añadirEjercicio(e1);
		catalogo1.añadirEjercicio(e2);
		catalogo1.añadirEjercicio(e3);
		
		catalogo1.mostrarEjercicios();
		
		System.out.println(catalogo1.buscar(1));
		System.out.println(catalogo1.buscar(5));
		System.out.println(catalogo2.buscar(5));
		

	}

}
