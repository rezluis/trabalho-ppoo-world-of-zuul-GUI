/**
 * No da busca A*: uma posicao do mapa, o no de onde se chegou nela e os
 * custos usados para decidir qual no explorar primeiro.
 */
public class No {

    /** Posicao do mapa representada pelo no. */
    private Posicao posicao;
    /** No anterior no caminho (null na origem); usado para reconstruir o caminho. */
    private No pai;

    /** Custo G: passos dados desde a origem. */
    private int custoG;
    /** Custo H: estimativa de passos ate o destino. */
    private int custoH;

    /**
     * @param posicao posicao do mapa.
     * @param pai no anterior no caminho, ou null na origem.
     * @param custoG passos desde a origem.
     * @param custoH estimativa de passos ate o destino.
     */
    public No(Posicao posicao, No pai, int custoG, int custoH) {
        this.posicao = posicao;
        this.pai = pai;
        this.custoG = custoG;
        this.custoH = custoH;
    }

    /**
     * @return posicao do mapa representada pelo no.
     */
    public Posicao getPosicao() {
        return posicao;
    }

    /**
     * @return no anterior no caminho, ou null na origem.
     */
    public No getPai() {
        return pai;
    }

    /**
     * @return passos dados desde a origem.
     */
    public int getCustoG() {
        return custoG;
    }

    /**
     * @return estimativa de passos ate o destino.
     */
    public int getCustoH() {
        return custoH;
    }

    /**
     * @return custo total estimado do caminho passando por este no (G + H).
     */
    public int getCustoF() {
        return custoG + custoH;
    }
}
