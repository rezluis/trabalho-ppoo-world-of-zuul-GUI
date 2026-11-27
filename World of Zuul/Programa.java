/**
 * Ponto de entrada antigo do jogo em texto. O jogo agora roda so pela
 * interface grafica, entao este main apenas abre a GUI (igual a Principal).
 */
public class Programa {

	/**
	 * Nao e instanciada: serve so para guardar o main.
	 */
	private Programa() {
	}

	/**
	 * Abre a interface grafica do jogo.
	 * @param args nao usados.
	 */
	public static void main(String[] args) {
		Principal.main(args);
	}

}
