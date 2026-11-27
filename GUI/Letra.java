/**
 * Representa uma letra dos letreiros dos comodos. Nao bloqueia a passagem.
 */
public class Letra extends ItemMapa{

    /** Caractere mostrado na celula. */
    private final char letra;

    /**
     * @param posicao posicao da letra no mapa.
     * @param letra caractere do letreiro.
     */
    public Letra(Posicao posicao, char letra) {
        super(posicao);
        this.letra = letra;
    }

    /**
     * @return false: o jogador pode passar por cima das letras.
     */
    @Override
    public boolean bloqueiaPassagem() {
        return false;
    }

    /**
     * @return o proprio caractere do letreiro.
     */
    @Override
    public char getSimbolo() {
        return letra;
    }

}
