import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Liga o jogo World of Zuul a interface grafica: envia os comandos digitados
 * para o Jogo, mostra os textos dele na janela, atualiza os paineis laterais
 * e, quando o jogador troca de ambiente, anda com ele pelo mapa usando o A*.
 * @author David J. Barnes and Michael Kolling and Luiz Merschmann
 */
public class Simulacao implements ObservadorJogo {
    /** Arquivo com a descricao da casa, na raiz do projeto. */
    private static final String ARQUIVO_CASA = "casa.txt";
    /** Pausa, em milissegundos, entre um passo e outro da animacao do jogador. */
    private static final int PAUSA_ENTRE_PASSOS = 100;
    /** Mostrado no lugar da durabilidade enquanto o jogador nao tem a chave. */
    private static final String SEM_CHAVE = "—";

    /** Boneco que anda pelo mapa. */
    private Jogador jogador;
    /** Janela do jogo (Figura 2). */
    private JanelaSimulacao janelaSimulacao;
    /** Desenho da casa e posicao de cada comodo. */
    private PlantaCasa planta;
    /** Paredes, letreiros e jogador. */
    private Mapa mapa;
    /** Calcula o caminho do jogador entre dois comodos. */
    private HeuristicaAEstrela heuristica;
    /** Regras e estado da partida do World of Zuul. */
    private Jogo jogo;
    /**
     * Executa os comandos fora da thread da interface, para que a animacao
     * do jogador (que espera entre os passos) nao trave a janela.
     */
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    /**
     * Le a casa, sorteia a partida e so entao abre a janela, para que um
     * arquivo invalido nao deixe uma janela vazia aberta.
     * @throws ArquivoCasaException se o arquivo da casa nao puder ser lido ou estiver fora do formato.
     */
    public Simulacao() throws ArquivoCasaException {
        String arquivoCasa = localizarArquivoCasa();
        planta = new PlantaCasa(arquivoCasa);
        mapa = new Mapa(planta);
        heuristica = new HeuristicaAEstrela(mapa);
        jogador = new Jogador();
        jogo = new Jogo(this);
        janelaSimulacao = new JanelaSimulacao(mapa);
    }

    /**
     * Coloca o jogador no ambiente inicial, mostra as boas-vindas e passa
     * a aceitar comandos.
     */
    public void iniciar() {
        jogador.moverPara(planta.getPosicaoComodo(jogo.getNomeAmbienteAtual()));
        mapa.adicionarJogador(jogador);
        janelaSimulacao.atualizar();
        jogo.iniciar();
        atualizarPaineis();
        janelaSimulacao.aoDigitarComando(new OuvinteComando() {
            @Override
            public void comandoDigitado(String linha) {
                receberComando(linha);
            }
        });
    }

    /**
     * Chamado na thread da interface quando o jogador digita um comando.
     * Bloqueia o campo de comando e executa o comando em segundo plano.
     * @param linha texto digitado.
     */
    private void receberComando(final String linha) {
        janelaSimulacao.mostrarMensagem("> " + linha);
        janelaSimulacao.habilitarComando(false);
        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    jogo.executarComando(linha);
                    atualizarPaineis();
                } finally {
                    // libera o campo de novo, a menos que o jogo tenha acabado
                    janelaSimulacao.habilitarComando(!jogo.estaTerminado());
                }
            }
        });
    }

    /**
     * Copia para os paineis laterais as tentativas, a durabilidade da chave
     * e as dicas que o jogador tem agora.
     */
    private void atualizarPaineis() {
        janelaSimulacao.mostrarTentativas(jogo.getTentativasRestantes());
        String durabilidade = SEM_CHAVE;
        if (jogo.temChaveMestra()) {
            durabilidade = String.valueOf(jogo.getDurabilidadeChaveMestra());
        }
        janelaSimulacao.mostrarDurabilidadeChave(durabilidade);
        janelaSimulacao.mostrarDicas(jogo.getDicasEncontradas());
    }

    /**
     * Mostra na area de mensagens um texto enviado pelo jogo.
     * @param texto linha de texto do jogo.
     */
    @Override
    public void exibirMensagem(String texto) {
        janelaSimulacao.mostrarMensagem(texto);
    }

    /**
     * Anima o jogador ate o comodo onde ele acabou de entrar.
     * @param nomeAmbiente nome do novo ambiente.
     */
    @Override
    public void aoMudarDeAmbiente(String nomeAmbiente) {
        moverJogadorAte(planta.getPosicaoComodo(nomeAmbiente));
    }

    /**
     * Anda com o jogador, passo a passo, pelo caminho que o A* encontrar
     * entre a posicao atual e o destino. Se nao houver caminho, o jogador
     * e colocado direto no destino.
     * @param destino ponto de referencia do comodo de destino.
     */
    private void moverJogadorAte(Posicao destino) {
        List<Posicao> caminho = heuristica.encontrarCaminho(jogador.getPosicao(), destino);
        if (caminho.isEmpty()) {
            janelaSimulacao.mostrarMensagem("Não foi possível encontrar um caminho para o destino.");
            executarUmPasso(destino);
            return;
        }
        for (Posicao posicao : caminho) {
            executarUmPasso(posicao);
            esperar(PAUSA_ENTRE_PASSOS);
        }
    }

    /**
     * Move o jogador uma posicao e redesenha o mapa.
     * @param proximaPosicao posicao seguinte do caminho.
     */
    private void executarUmPasso(Posicao proximaPosicao) {
        jogador.moverPara(proximaPosicao);
        janelaSimulacao.atualizar();
    }

    /**
     * Procura o arquivo da casa na pasta atual e, se nao achar, na pasta de cima,
     * para funcionar executando tanto da raiz do projeto quanto da pasta GUI.
     * @return caminho do arquivo da casa.
     */
    private static String localizarArquivoCasa() {
        if (new File(ARQUIVO_CASA).isFile()) {
            return ARQUIVO_CASA;
        }
        return ".." + File.separator + ARQUIVO_CASA;
    }

    /**
     * Pausa a thread atual (a de segundo plano, nunca a da interface).
     * @param milisegundos tempo de espera.
     */
    private void esperar(int milisegundos){
        try{
            Thread.sleep(milisegundos);
        }catch(InterruptedException e){
            // restaura o aviso de interrupcao para quem estiver controlando a thread
            Thread.currentThread().interrupt();
        }
    }

}
