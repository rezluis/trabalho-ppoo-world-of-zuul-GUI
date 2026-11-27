import java.util.Random;

/**
 * Porta entre dois ambientes. A mesma porta serve para os dois sentidos.
 * O estado (funcionando ou emperrada) e sorteado de novo a cada tentativa
 * de abri-la.
 */
public class Porta
{
    /** Chance de a porta estar emperrada em cada tentativa (0 a 1). */
    private static final double CHANCE_EMPERRAR = 0.5;

    /** Um dos ambientes ligados pela porta. */
    private final Ambiente ladoA;
    /** O outro ambiente ligado pela porta. */
    private final Ambiente ladoB;
    /** Gerador de numeros aleatorios compartilhado com o jogo. */
    private final Random sorteador;
    /** Resultado da ultima tentativa de abrir a porta. */
    private EstadoPorta estado;

    /**
     * Cria a porta funcionando.
     * @param ladoA um dos ambientes ligados pela porta.
     * @param ladoB o outro ambiente.
     * @param sorteador gerador de numeros aleatorios do jogo.
     */
    public Porta(Ambiente ladoA, Ambiente ladoB, Random sorteador)
    {
        this.ladoA = ladoA;
        this.ladoB = ladoB;
        this.sorteador = sorteador;
        this.estado = EstadoPorta.FUNCIONANDO;
    }

    /**
     * Tenta abrir a porta normalmente: sorteia o estado dela.
     * @return true se a porta abriu (estava funcionando).
     */
    public boolean tentarAbrir()
    {
        estado = sorteador.nextDouble() < CHANCE_EMPERRAR ? EstadoPorta.EMPERRADA : EstadoPorta.FUNCIONANDO;
        return estado == EstadoPorta.FUNCIONANDO;
    }

    /**
     * @return estado sorteado na ultima tentativa de abrir a porta.
     */
    public EstadoPorta getEstado()
    {
        return estado;
    }

    /**
     * Descobre para onde a porta leva.
     * @param origem ambiente de onde o jogador esta saindo.
     * @return o ambiente do outro lado da porta.
     * @throws IllegalArgumentException se a porta nao ligar o ambiente de origem
     *         (erro de programacao, nunca causado pelo jogador).
     */
    public Ambiente getOutroLado(Ambiente origem)
    {
        if (origem == ladoA) {
            return ladoB;
        }
        if (origem == ladoB) {
            return ladoA;
        }
        throw new IllegalArgumentException("A porta nao liga o ambiente " + origem.getNome());
    }
}
