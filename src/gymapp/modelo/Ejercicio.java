package gymapp.modelo;

public class Ejercicio {

	private int id;
	private String nombre, grupoMuscular;
	
	public Ejercicio(int id, String nombre, String grupoMuscular) {
		this.id = id;
		this.nombre = nombre;
		this.grupoMuscular = grupoMuscular;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getGrupoMuscular() {
		return grupoMuscular;
	}

	public void setGrupoMuscular(String grupoMuscular) {
		this.grupoMuscular = grupoMuscular;
	}
	
	public void mostrar() {
		System.out.println("id: " + id);
		System.out.println("nombre: " + nombre);
		System.out.println("Grupo muscular:" + grupoMuscular);
	}

	@Override
	public String toString() {
		return "Ejercicio [id=" + id + ", nombre=" + nombre + ", grupoMuscular=" + grupoMuscular + "]";
	}
	
	
}
