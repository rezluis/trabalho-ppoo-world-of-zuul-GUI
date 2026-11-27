/**
 * Representa um mapa com todos os itens que participam da simulacao:
 * o cenario fixo (paredes e letras), montado a partir da planta, e o jogador,
 * guardado a parte porque se move.
 * @author David J. Barnes and Michael Kolling and Luiz Merschmann
 */
public class Mapa {
    /** Itens fixos de cada posicao [x][y]; null quando a posicao esta vazia. */
    private ItemMapa[][] cenario;
    /** Jogador no mapa, ou null se ele nao estiver sendo mostrado. */
    private Jogador jogador;
    /** Quantidade de colunas. */
    private int largura;
    /** Quantidade de linhas. */
    private int altura;

    /**
     * Cria o mapa a partir de uma planta: o tamanho e os itens vem dela.
     * @param planta descricao da casa a ser carregada.
     */
    public Mapa(PlantaCasa planta) {
        largura = planta.getLargura();
        altura = planta.getAltura();
        cenario = new ItemMapa[largura][altura];
        for (int x = 0; x < largura; x++) {
            for (int y = 0; y < altura; y++) {
                cenario[x][y] = planta.criarItem(x, y);
            }
        }
    }

    /**
     * Coloca o jogador no mapa, na posicao que ele ja tem.
     * @param jogador jogador a mostrar.
     */
    public void adicionarJogador(Jogador jogador) {
        this.jogador = jogador;
    }

    /**
     * Tira o jogador do mapa.
     */
    public void removerJogador() {
        this.jogador = null;
    }

    /**
     * @return o jogador no mapa, ou null se nao houver.
     */
    public Jogador getJogador() {
        return jogador;
    }

    /**
     * Consulta o cenario fixo.
     * @param x coluna.
     * @param y linha.
     * @return o item do cenario na posicao (x, y), ou null se ela estiver vazia.
     */
    public ItemMapa getItem(int x, int y){
        return cenario[x][y];
    }

    /**
     * @return quantidade de colunas do mapa.
     */
    public int getLargura() {
        return largura;
    }

    /**
     * @return quantidade de linhas do mapa.
     */
    public int getAltura() {
        return altura;
    }

    /**
     * @param x coluna.
     * @param y linha.
     * @return true se (x, y) esta dentro do mapa e nao tem obstaculo.
     */
    public boolean podePassar(int x, int y) {
        return estaDentro(x, y) && !temObstaculo(x, y);
    }

    /**
     * @param x coluna (dentro do mapa).
     * @param y linha (dentro do mapa).
     * @return true se ha um item que bloqueia a passagem em (x, y).
     */
    private boolean temObstaculo(int x, int y) {
        ItemMapa itemMapa = cenario[x][y];
        return itemMapa != null && itemMapa.bloqueiaPassagem();
    }

    /**
     * @param x coluna.
     * @param y linha.
     * @return true se (x, y) esta dentro dos limites do mapa.
     */
    public boolean estaDentro(int x, int y) {
        return x >= 0 && x < largura
            && y >= 0 && y < altura;
    }

}
