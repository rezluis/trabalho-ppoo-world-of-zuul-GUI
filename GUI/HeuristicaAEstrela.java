import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Busca o menor caminho entre duas posicoes do mapa com o algoritmo A*.
 * O jogador anda nas quatro direcoes (sem diagonais), cada passo custa 1 e
 * a estimativa ate o destino (heuristica) e a distancia de Manhattan.
 */
public class HeuristicaAEstrela {
    /** Mapa consultado para saber por onde o jogador pode passar. */
    private Mapa mapa;

    /**
     * @param mapa mapa onde os caminhos serao procurados.
     */
    public HeuristicaAEstrela(Mapa mapa) {
        this.mapa = mapa;
    }

    /**
     * Procura o menor caminho entre a origem e o destino.
     * @param origem posicao de partida.
     * @param destino posicao de chegada.
     * @return as posicoes do caminho, da origem ate o destino (inclusive),
     *         ou uma lista vazia se nao existir caminho.
     */
    public List<Posicao> encontrarCaminho(
            Posicao origem,
            Posicao destino) {

        // nos ainda a explorar, sempre tirando primeiro o de menor custo F = G + H
        PriorityQueue<No> abertos =
                new PriorityQueue<>(
                    new Comparator<No>() {
                        @Override
                        public int compare(No a, No b) {
                            return Integer.compare(a.getCustoF(), b.getCustoF());
                        }
                    }
                );

        // posicoes ja exploradas, que nao precisam ser vistas de novo
        Set<Posicao> fechados = new HashSet<>();

        // menor custo G conhecido ate cada posicao
        Map<Posicao, Integer> melhoresCustos =
                new HashMap<>();

        No noInicial = new No(
            origem,
            null,
            0,
            distanciaManhattan(origem, destino)
        );

        abertos.add(noInicial);
        melhoresCustos.put(origem, 0);

        while (!abertos.isEmpty()) {
            No atual = abertos.poll();

            Posicao posicaoAtual = atual.getPosicao();

            if (posicaoAtual.equals(destino)) {
                return reconstruirCaminho(atual);
            }

            fechados.add(posicaoAtual);

            for (Posicao vizinho : obterVizinhos(posicaoAtual)) {

                if (fechados.contains(vizinho)) {
                    continue;
                }

                int novoCustoG =
                    atual.getCustoG() + 1;

                Integer melhorCusto =
                    melhoresCustos.get(vizinho);

                // so vale a pena seguir por este vizinho se o caminho for melhor
                if (melhorCusto == null ||
                    novoCustoG < melhorCusto) {

                    melhoresCustos.put(
                        vizinho,
                        novoCustoG
                    );

                    int custoH =
                        distanciaManhattan(
                            vizinho,
                            destino
                        );

                    No novoNo = new No(
                        vizinho,
                        atual,
                        novoCustoG,
                        custoH
                    );

                    abertos.add(novoNo);
                }
            }
        }

        // Não existe caminho
        return Collections.emptyList();
    }

    /**
     * Volta do no de destino ate a origem seguindo os pais.
     * @param no no do destino.
     * @return caminho na ordem origem -> destino.
     */
    private List<Posicao> reconstruirCaminho(No no) {

        List<Posicao> caminho = new ArrayList<>();

        while (no != null) {
            caminho.add(no.getPosicao());
            no = no.getPai();
        }

        Collections.reverse(caminho);

        return caminho;
    }

    /**
     * Heuristica do A*: numero minimo de passos sem considerar paredes.
     * @param a uma posicao.
     * @param b outra posicao.
     * @return |xa - xb| + |ya - yb|.
     */
    private int distanciaManhattan(
            Posicao a,
            Posicao b) {

        return Math.abs(a.getX() - b.getX())
             + Math.abs(a.getY() - b.getY());
    }

    /**
     * @param posicao posicao atual.
     * @return posicoes vizinhas (direita, esquerda, baixo, cima) por onde se pode passar.
     */
    private List<Posicao> obterVizinhos(
            Posicao posicao) {

        List<Posicao> vizinhos = new ArrayList<>();

        int x = posicao.getX();
        int y = posicao.getY();

        adicionarSePossivel(vizinhos, x + 1, y);
        adicionarSePossivel(vizinhos, x - 1, y);
        adicionarSePossivel(vizinhos, x, y + 1);
        adicionarSePossivel(vizinhos, x, y - 1);

        return vizinhos;
    }

    /**
     * Acrescenta (x, y) a lista se a posicao estiver no mapa e nao for parede.
     * @param vizinhos lista que recebe a posicao.
     * @param x coluna.
     * @param y linha.
     */
    private void adicionarSePossivel(
            List<Posicao> vizinhos,
            int x,
            int y) {

        if (mapa.podePassar(x, y)) {
            vizinhos.add(new Posicao(x, y));
        }
    }
}
