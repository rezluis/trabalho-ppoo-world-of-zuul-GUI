/**
 * Representa uma parede do mapa, que bloqueia a passagem.
 * @author David J. Barnes and Michael Kolling and Luiz Merschmann
 */
public class Parede extends ItemMapa{

    /** Simbolo da parede, usado tambem no desenho da PlantaCasa. */
    public static final char SIMBOLO = '#';

    /**
     * @param posicao posicao da parede no mapa.
     */
    public Parede(Posicao posicao) {
        super(posicao);
    }

    /**
     * @return true: ninguem atravessa paredes.
     */
    @Override
    public boolean bloqueiaPassagem() {
        return true;
    }

    /**
     * @return o simbolo da parede ('#').
     */
    @Override
    public char getSimbolo() {
        return SIMBOLO;
    }

}
