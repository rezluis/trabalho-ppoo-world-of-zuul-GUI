import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 *  Essa eh a classe principal da aplicacao "World of Zull".
 *  "World of Zuul" eh um jogo de aventura muito simples, baseado em texto.
 *
 *  Nesta versao o jogador procura um tesouro escondido em um dos ambientes
 *  da casa. As portas podem emperrar, cada tentativa de abrir uma porta
 *  gasta uma tentativa, e o jogador tem um unico explosivo para abrir o
 *  esconderijo do tesouro.
 *
 *  Essa classe principal cria e inicializa todas as outras: ela cria os
 *  ambientes, sorteia os itens, cria o analisador e comeca o jogo. Ela tambem
 *  avalia e executa os comandos que o analisador retorna. Os comandos chegam
 *  da interface grafica e os textos sao enviados a ela pelo ObservadorJogo.
 *
 * @author  Michael Kölling and David J. Barnes (traduzido por Julio Cesar Alves)
 * @version 2011.07.31 (2016.02.01)
 */
public class Jogo
{
    /** Arquivo com a descricao da casa, na raiz do projeto. */
    private static final String ARQUIVO_CASA = "casa.txt";
    /** Arquivo onde o gabarito da partida e gravado, na mesma pasta da casa. */
    private static final String ARQUIVO_GABARITO = "gabarito.txt";

    /** Quantidade de dicas escondidas na casa. */
    private static final int QUANTIDADE_DICAS = 2;
    /** Menor durabilidade sorteada para a chave mestra. */
    private static final int DURABILIDADE_MINIMA = 1;
    /** Maior durabilidade sorteada para a chave mestra. */
    private static final int DURABILIDADE_MAXIMA = 10;
    /** Menor numero de tentativas sorteado para o jogador. */
    private static final int TENTATIVAS_MINIMAS = 10;
    /** Maior numero de tentativas sorteado para o jogador. */
    private static final int TENTATIVAS_MAXIMAS = 30;
    /** Campos de uma linha de [AMBIENTES]: nome;x;y;descricao. */
    private static final int CAMPOS_AMBIENTE = 4;
    /** Campos de uma linha de [SAIDAS]: ambiente;direcao;destino. */
    private static final int CAMPOS_SAIDA = 3;
    /**
     * Ambientes necessarios para sortear a partida: o inicial, o do tesouro,
     * um para cada dica e o da chave mestra.
     */
    private static final int AMBIENTES_MINIMOS = 3 + QUANTIDADE_DICAS;

    /** Transforma o texto digitado em um Comando. */
    private Analisador analisador;
    /** Gerador de numeros aleatorios da partida (itens, tentativas e portas). */
    private Random sorteador;
    /** Ambientes da casa pelo nome, na ordem do arquivo. */
    private Map<String, Ambiente> ambientes;
    /** Ambiente onde o jogador comeca (secao [INICIO]). */
    private Ambiente ambienteInicial;
    /** O jogador: posicao, tentativas, mochila e dicas. */
    private Explorador jogador;
    /** Quem mostra os textos do jogo (a interface grafica). */
    private ObservadorJogo observador;
    /** Verdadeiro depois de vitoria, derrota ou do comando sair. */
    private boolean terminado;
    /** Caminho do arquivo onde o gabarito sera gravado. */
    private String arquivoGabarito;

    // gabarito da partida

    /** Ambiente onde o tesouro foi escondido. */
    private Ambiente ambienteTesouro;
    /** Cada dica sorteada e o ambiente onde ela foi escondida. */
    private Map<Ambiente, Dica> dicas;
    /** Ambiente onde a chave mestra foi escondida. */
    private Ambiente ambienteChave;
    /** Durabilidade sorteada para a chave mestra. */
    private int durabilidadeChave;

    /**
     * Cria o jogo: le a casa e sorteia a partida. O gabarito e gravado em
     * iniciar(), quando ja ha onde mostrar uma eventual falha.
     * @param observador recebe os textos do jogo e os avisos de mudanca de ambiente.
     * @throws ArquivoCasaException se o arquivo da casa nao puder ser lido ou estiver fora do formato.
     */
    public Jogo(ObservadorJogo observador) throws ArquivoCasaException
    {
        this.observador = observador;
        sorteador = new Random();
        String arquivoCasa = localizarArquivoCasa();
        criarAmbientes(arquivoCasa);
        sortearPartida();
        File pasta = new File(arquivoCasa).getAbsoluteFile().getParentFile();
        arquivoGabarito = new File(pasta, ARQUIVO_GABARITO).getPath();
        analisador = new Analisador();
    }

    /**
     * Cria todos os ambientes e liga as portas entre eles, lendo as secoes
     * [AMBIENTES], [SAIDAS] e [INICIO] do arquivo da casa.
     * O try-with-resources fecha o arquivo mesmo se a leitura falhar.
     * @param nomeArquivo caminho do arquivo da casa.
     * @throws ArquivoCasaException se o arquivo nao puder ser lido, uma linha
     *         estiver incompleta ou citar um ambiente nao cadastrado.
     */
    private void criarAmbientes(String nomeArquivo) throws ArquivoCasaException
    {
        ambientes = new LinkedHashMap<>();
        List<String[]> saidas = new ArrayList<>();
        String inicio = null;

        try (BufferedReader arq = new BufferedReader(new FileReader(nomeArquivo, StandardCharsets.UTF_8))) {
            String secao = "";
            String linha = arq.readLine();
            while (linha != null) {
                linha = linha.trim();
                if (linha.startsWith("[")) {
                    secao = linha;
                } else if (!linha.isEmpty() && !linha.startsWith("//")) {
                    String[] campos = linha.split(";");
                    if (secao.equals("[AMBIENTES]")) {
                        // nome;x;y;descricao (x e y sao usados so pela simulacao grafica)
                        verificarCampos(campos, CAMPOS_AMBIENTE, linha, "nome;x;y;descricao");
                        String nome = campos[0].trim();
                        ambientes.put(nome, new Ambiente(nome, campos[3].trim()));
                    } else if (secao.equals("[SAIDAS]")) {
                        // as saidas sao ligadas depois, quando todos os ambientes ja existem
                        verificarCampos(campos, CAMPOS_SAIDA, linha, "ambiente;direcao;destino");
                        saidas.add(campos);
                    } else if (secao.equals("[INICIO]")) {
                        inicio = linha;
                    }
                }
                linha = arq.readLine();
            }
        } catch (FileNotFoundException e) {
            throw new ArquivoCasaException("Impossivel abrir o arquivo " + nomeArquivo + ".", e);
        } catch (IOException e) {
            throw new ArquivoCasaException("Problema na leitura do arquivo " + nomeArquivo + ".", e);
        }

        if (inicio == null) {
            throw new ArquivoCasaException("O arquivo da casa nao tem a secao [INICIO].");
        }
        if (ambientes.size() < AMBIENTES_MINIMOS) {
            throw new ArquivoCasaException("A casa precisa de pelo menos " + AMBIENTES_MINIMOS
                + " ambientes para esconder o tesouro, as dicas e a chave; tem " + ambientes.size() + ".");
        }

        // ambiente;direcao;destino. Ida e volta usam a mesma porta.
        Map<String, Porta> portas = new HashMap<>();
        for (String[] campos : saidas) {
            Ambiente origem = buscarAmbiente(campos[0].trim());
            Ambiente destino = buscarAmbiente(campos[2].trim());
            String chave = chavePorta(origem, destino);
            Porta porta = portas.get(chave);
            if (porta == null) {
                porta = new Porta(origem, destino, sorteador);
                portas.put(chave, porta);
            }
            origem.ajustarSaida(campos[1].trim(), porta);
        }

        ambienteInicial = buscarAmbiente(inicio);
    }

    /**
     * Confere se uma linha do arquivo tem todos os campos esperados.
     * @param campos campos da linha, ja separados por ";".
     * @param minimo quantidade de campos esperada.
     * @param linha a linha original, para a mensagem de erro.
     * @param formato formato da linha, para a mensagem de erro.
     * @throws ArquivoCasaException se faltarem campos.
     */
    private void verificarCampos(String[] campos, int minimo, String linha, String formato)
        throws ArquivoCasaException
    {
        if (campos.length < minimo) {
            throw new ArquivoCasaException("Linha incompleta no arquivo da casa: \"" + linha
                + "\". O formato e " + formato + ".");
        }
    }

    /**
     * @param a um dos ambientes ligados pela porta.
     * @param b o outro ambiente.
     * @return identificador da porta entre dois ambientes, igual nos dois sentidos.
     */
    private String chavePorta(Ambiente a, Ambiente b)
    {
        if (a.getNome().compareTo(b.getNome()) < 0) {
            return a.getNome() + "|" + b.getNome();
        }
        return b.getNome() + "|" + a.getNome();
    }

    /**
     * @param nome nome do ambiente, como escrito no arquivo.
     * @return o ambiente com o nome informado.
     * @throws ArquivoCasaException se ele nao estiver em [AMBIENTES].
     */
    private Ambiente buscarAmbiente(String nome) throws ArquivoCasaException
    {
        Ambiente ambiente = ambientes.get(nome);
        if (ambiente == null) {
            throw new ArquivoCasaException("Ambiente \"" + nome + "\" nao cadastrado em [AMBIENTES].");
        }
        return ambiente;
    }

    /**
     * Sorteia onde ficam o tesouro, as dicas e a chave mestra (cada um em um
     * ambiente diferente, fora o inicial), a durabilidade da chave e as
     * tentativas do jogador.
     */
    private void sortearPartida()
    {
        List<Ambiente> lugares = new ArrayList<>(ambientes.values());
        lugares.remove(ambienteInicial);
        Collections.shuffle(lugares, sorteador);

        ambienteTesouro = lugares.get(0);
        ambienteTesouro.colocarItem(new Tesouro());

        // cada dica aponta para um ambiente X diferente do tesouro, do
        // ambiente inicial (o tesouro nunca fica la, entao a dica seria inutil),
        // do proprio ambiente da dica e do X da outra dica
        dicas = new LinkedHashMap<>();
        List<Ambiente> alvosUsados = new ArrayList<>();
        for (int i = 0; i < QUANTIDADE_DICAS; i++) {
            Ambiente lugarDica = lugares.get(1 + i);
            List<Ambiente> alvos = new ArrayList<>(ambientes.values());
            alvos.remove(ambienteTesouro);
            alvos.remove(ambienteInicial);
            alvos.remove(lugarDica);
            alvos.removeAll(alvosUsados);
            Ambiente alvo = alvos.get(sorteador.nextInt(alvos.size()));
            alvosUsados.add(alvo);

            Dica dica = new Dica(alvo);
            lugarDica.colocarItem(dica);
            dicas.put(lugarDica, dica);
        }

        ambienteChave = lugares.get(1 + QUANTIDADE_DICAS);
        durabilidadeChave = sortearEntre(DURABILIDADE_MINIMA, DURABILIDADE_MAXIMA);
        ambienteChave.colocarItem(new ChaveMestra(durabilidadeChave));

        jogador = new Explorador(ambienteInicial, sortearEntre(TENTATIVAS_MINIMAS, TENTATIVAS_MAXIMAS));
    }

    /**
     * @param minimo menor valor possivel.
     * @param maximo maior valor possivel.
     * @return numero aleatorio entre minimo e maximo, inclusive.
     */
    private int sortearEntre(int minimo, int maximo)
    {
        return minimo + sorteador.nextInt(maximo - minimo + 1);
    }

    /**
     * Grava em um arquivo texto onde ficou cada item da partida.
     * O try-with-resources fecha o arquivo mesmo se a escrita falhar.
     * Uma falha aqui nao impede o jogo: o jogador e apenas avisado.
     * @param nomeArquivo caminho do arquivo do gabarito.
     */
    private void gravarGabarito(String nomeArquivo)
    {
        try (FileWriter arq = new FileWriter(nomeArquivo, StandardCharsets.UTF_8)) {
            arq.write("Gabarito da partida\n");
            arq.write("Ambiente inicial: " + ambienteInicial.getNome() + "\n");
            arq.write("Tesouro: " + ambienteTesouro.getNome() + "\n");
            for (Map.Entry<Ambiente, Dica> entrada : dicas.entrySet()) {
                arq.write("Dica em " + entrada.getKey().getNome() + ": " + entrada.getValue().getDescricao() + "\n");
            }
            arq.write("Chave mestra: " + ambienteChave.getNome() + " (durabilidade " + durabilidadeChave + ")\n");
            arq.write("Tentativas: " + jogador.getTentativasRestantes() + "\n");
        } catch (IOException e) {
            exibir("Aviso: falha ao salvar o gabarito em " + nomeArquivo + " (" + e.getMessage() + ").");
        }
    }

    /**
     * Procura o arquivo da casa na pasta atual e, se nao achar, na pasta de cima,
     * para funcionar executando tanto da raiz do projeto quanto da pasta do jogo.
     * @return caminho do arquivo da casa.
     */
    private static String localizarArquivoCasa()
    {
        if (new File(ARQUIVO_CASA).isFile()) {
            return ARQUIVO_CASA;
        }
        return ".." + File.separator + ARQUIVO_CASA;
    }

    /**
     * Grava o gabarito e mostra as boas-vindas e o ambiente inicial. Depois disso a interface
     * grafica envia cada comando digitado com executarComando.
     */
    public void iniciar()
    {
        gravarGabarito(arquivoGabarito);
        imprimirBoasVindas();
    }

    /**
     * Executa uma linha digitada pelo jogador (ex.: "ir norte").
     * @param linha texto do comando.
     * @return true se o jogo terminou.
     */
    public boolean executarComando(String linha)
    {
        if (!terminado) {
            executar(analisador.analisar(linha));
        }
        return terminado;
    }

    /**
     * Processa um comando e, se ele encerrar o jogo, se despede do jogador.
     * @param comando comando ja interpretado.
     */
    private void executar(Comando comando)
    {
        terminado = processarComando(comando);
        if (terminado) {
            exibir("Obrigado por jogar. Ate mais!");
        }
    }

    /**
     * @return true depois de vitoria, derrota ou do comando sair.
     */
    public boolean estaTerminado()
    {
        return terminado;
    }

    // Consultas usadas pela interface grafica para montar os paineis

    /**
     * @return nome do ambiente onde o jogador esta (usado para achar a posicao no mapa).
     */
    public String getNomeAmbienteAtual()
    {
        return jogador.getAmbienteAtual().getNome();
    }

    /**
     * @return tentativas que ainda restam ao jogador.
     */
    public int getTentativasRestantes()
    {
        return jogador.getTentativasRestantes();
    }

    /**
     * @return true se o jogador tem uma chave mestra que ainda funciona.
     */
    public boolean temChaveMestra()
    {
        return jogador.temChaveMestra();
    }

    /**
     * @return durabilidade da chave mestra, ou 0 se o jogador nao tem a chave.
     */
    public int getDurabilidadeChaveMestra()
    {
        return jogador.getDurabilidadeChaveMestra();
    }

    /**
     * @return textos das dicas que o jogador ja encontrou (somente leitura).
     */
    public List<String> getDicasEncontradas()
    {
        return jogador.getDicasEncontradas();
    }

    /**
     * Envia uma linha de texto para quem esta mostrando o jogo.
     * @param texto linha a mostrar (pode ser vazia).
     */
    private void exibir(String texto)
    {
        observador.exibirMensagem(texto);
    }

    /**
     * Imprime a mensagem de abertura para o jogador.
     */
    private void imprimirBoasVindas()
    {
        exibir("");
        exibir("Bem-vindo ao World of Zuul!");
        exibir("Há um tesouro escondido em algum ambiente desta casa.");
        exibir("Você tem 1 explosivo para abrir o esconderijo: use-o no lugar certo!");
        exibir("Digite 'ajuda' se voce precisar de ajuda.");
        exibir("");

        entrarNoAmbiente();
    }

    /**
     * Mostra o ambiente atual e, na primeira entrada, coleta o item que houver nele.
     */
    private void entrarNoAmbiente()
    {
        Ambiente ambiente = jogador.getAmbienteAtual();
        exibir(ambiente.getDescricaoLonga());
        if (ambiente.registrarVisita() && ambiente.getItem() != null) {
            String mensagem = ambiente.getItem().coletar(jogador);
            if (mensagem != null) {
                exibir(mensagem);
                ambiente.removerItem();
            }
        }
        imprimirSituacao();
    }

    /**
     * Mostra as tentativas restantes e o que ha na mochila.
     */
    private void imprimirSituacao()
    {
        exibir("Tentativas restantes: " + jogador.getTentativasRestantes()
            + " | " + jogador.getDescricaoMochila());
        exibir("");
    }

    /**
     * Dado um comando, processa-o (ou seja, executa-o)
     * @param comando O Comando a ser processado.
     * @return true se o comando finaliza o jogo.
     */
    private boolean processarComando(Comando comando)
    {
        if(comando.ehDesconhecido()) {
            exibir("Eu nao entendi o que voce disse...");
            return false;
        }

        String palavraDeComando = comando.getPalavraDeComando();
        if (palavraDeComando.equals("ajuda")) {
            imprimirAjuda();
        }
        else if (palavraDeComando.equals("ir")) {
            irParaAmbiente(comando);
        }
        else if (palavraDeComando.equals("usar")) {
            usarChaveMestra(comando);
        }
        else if (palavraDeComando.equals("explodir")) {
            return explodir();
        }
        else if (palavraDeComando.equals("sair")) {
            return sair(comando);
        }

        if (jogador.getTentativasRestantes() == 0) {
            exibir("Suas tentativas acabaram. Você perdeu!");
            exibir("O tesouro estava " + ambienteTesouro.getDescricao() + ".");
            return true;
        }
        return false;
    }

    // Implementacoes dos comandos do usuario

    /**
     * Mostra o objetivo e o que cada comando faz.
     */
    private void imprimirAjuda()
    {
        exibir("Encontre o tesouro escondido na casa e use o explosivo no ambiente dele.");
        exibir("Cada tentativa de abrir uma porta gasta 1 tentativa, e a porta pode estar emperrada.");
        exibir("");
        exibir("Suas palavras de comando sao: " + analisador.getComandosValidos());
        exibir("  ir <direção>     tenta abrir a porta e passar (gasta 1 tentativa)");
        exibir("  usar <direção>   usa a chave mestra: a porta sempre abre, sem gastar");
        exibir("                   tentativa, mas a chave perde 1 de durabilidade");
        exibir("  explodir         usa o explosivo aqui: acerta o tesouro e vence, erra e perde");
        exibir("  ajuda            mostra esta mensagem");
        exibir("  sair             encerra o jogo");
        exibir("");
        exibir(jogador.getAmbienteAtual().getDescricaoLonga());
        imprimirSituacao();
    }

    /**
     * Tenta abrir a porta em uma direcao. Gasta uma tentativa; se a porta
     * estiver emperrada, o jogador continua onde esta.
     * @param comando comando "ir" com a direcao na segunda palavra.
     */
    private void irParaAmbiente(Comando comando)
    {
        Porta porta = buscarPorta(comando, "Ir pra onde?");
        if (porta == null) {
            return;
        }

        jogador.gastarTentativa();
        if (porta.tentarAbrir()) {
            atravessar(porta);
        } else {
            exibir("A porta está " + porta.getEstado() + "! Você não conseguiu passar.");
            imprimirSituacao();
        }
    }

    /**
     * Passa pela porta usando a chave mestra: abre sempre, nao gasta
     * tentativa e diminui a durabilidade da chave.
     * @param comando comando "usar" com a direcao na segunda palavra.
     */
    private void usarChaveMestra(Comando comando)
    {
        if (!jogador.temChaveMestra()) {
            exibir("Você não tem a chave mestra.");
            return;
        }
        Porta porta = buscarPorta(comando, "Usar a chave em qual direção?");
        if (porta == null) {
            return;
        }

        int restante = jogador.usarChaveMestra();
        if (restante == 0) {
            exibir("A chave mestra abriu a porta e se quebrou.");
        } else {
            exibir("A chave mestra abriu a porta. Durabilidade restante: " + restante + ".");
        }
        atravessar(porta);
    }

    /**
     * Procura a porta na direcao pedida no comando.
     * @param comando comando com a direcao na segunda palavra.
     * @param perguntaSemDirecao mensagem mostrada se faltar a direcao.
     * @return a porta na direcao do comando, ou null (com mensagem) se nao houver.
     */
    private Porta buscarPorta(Comando comando, String perguntaSemDirecao)
    {
        if(!comando.temSegundaPalavra()) {
            exibir(perguntaSemDirecao);
            return null;
        }
        Porta porta = jogador.getAmbienteAtual().getSaida(comando.getSegundaPalavra());
        if (porta == null) {
            exibir("Nao ha passagem!");
        }
        return porta;
    }

    /**
     * Leva o jogador para o outro lado da porta, avisa a interface (que anima
     * o boneco no mapa) e descreve o novo ambiente.
     * @param porta porta ja aberta.
     */
    private void atravessar(Porta porta)
    {
        jogador.moverPara(porta.getOutroLado(jogador.getAmbienteAtual()));
        observador.aoMudarDeAmbiente(jogador.getAmbienteAtual().getNome());
        entrarNoAmbiente();
    }

    /**
     * Usa o unico explosivo no ambiente atual.
     * @return true, pois o jogo sempre termina: vitoria ou derrota.
     */
    private boolean explodir()
    {
        jogador.usarExplosivo();
        Ambiente ambiente = jogador.getAmbienteAtual();
        if (ambiente.temTesouro()) {
            exibir("BOOM! O esconderijo se abriu: você encontrou o tesouro " + ambiente.getDescricao() + "!");
            exibir("Você venceu!");
        } else {
            exibir("BOOM! Não havia nada " + ambiente.getDescricao() + ". Seu único explosivo se foi.");
            exibir("O tesouro estava " + ambienteTesouro.getDescricao() + ". Você perdeu!");
        }
        return true;
    }

    /**
     * "Sair" foi digitado. Verifica o resto do comando pra ver
     * se nos queremos realmente sair do jogo.
     * @param comando comando "sair" digitado.
     * @return true, se este comando sai do jogo, false, caso contrario
     */
    private boolean sair(Comando comando)
    {
        if(comando.temSegundaPalavra()) {
            exibir("Sair o que?");
            return false;
        }
        else {
            return true;  // sinaliza que nos queremos sair
        }
    }
}
