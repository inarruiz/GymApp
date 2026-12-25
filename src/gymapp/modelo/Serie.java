package gymapp.modelo;

public class Serie {
	private int numero,repeticiones,tiempoDescanso;
	private double peso;
	
	public Serie(int numero, double peso, int repeticiones, int tiempoDescanso) {
		this.numero = numero;
		this.peso = peso;
		this.repeticiones = repeticiones;
		this.tiempoDescanso = tiempoDescanso;
	}

	public int getNumero() {
		return numero;
	}

	public void setNumero(int numero) {
		this.numero = numero;
	}

	public int getRepeticiones() {
		return repeticiones;
	}

	public void setRepeticiones(int repeticiones) {
		this.repeticiones = repeticiones;
	}

	public int getTiempoDescanso() {
		return tiempoDescanso;
	}

	public void setTiempoDescanso(int tiempoDescanso) {
		this.tiempoDescanso = tiempoDescanso;
	}

	public double getPeso() {
		return peso;
	}

	public void setPeso(double peso) {
		this.peso = peso;
	}

	@Override
	public String toString() {
		return "Serie [numero=" + numero + ", repeticiones=" + repeticiones + ", tiempoDescanso=" + tiempoDescanso
				+ ", peso=" + peso + "]";
	}
	
	public void mostrar() {
		String unidad = "repeticiones";
		if (repeticiones == 1) {
			unidad = "repetición";
		}
		System.out.println("Serie " + numero + " | " + peso + " kg | " + repeticiones
				+ " " + unidad + " | Descanso: " + tiempoDescanso + " s");
	}
	

}
