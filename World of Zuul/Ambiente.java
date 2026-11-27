import java.util.HashMap;

/**
 * Classe Ambiente - um ambiente em um jogo adventure.
 *
 * Esta classe eh parte da aplicacao "World of Zuul".
 * "World of Zuul" eh um jogo de aventura muito simples, baseado em texto.
 *
 * Um "Ambiente" representa uma localizacao no cenario do jogo. Ele eh
 * conectado aos outros ambientes atraves de portas, uma para cada
 * direcao de saida. Pode guardar um item (tesouro, dica ou chave mestra).
 *
 * @author  Michael Kölling and David J. Barnes (traduzido por Julio Cesar Alves)
 * @version 2011.07.31 (2016.02.01)
 */
public class Ambiente
{
    /** Nome do ambiente, igual ao do arquivo da casa (ex.: "Cozinha"). */
    private String nome;
    /** Complemento usado nas frases do jogo (ex.: "na cozinha"). */
    private String descricao;
    /** Porta de cada direcao de saida (ex.: "norte" -> porta). */
    private HashMap<String, Porta> saidas;
    /** Item escondido aqui, ou null se nao houver. */
    private Item item;
    /** Se o jogador ja entrou aqui; o item so e coletado na primeira visita. */
    private boolean visitado;

    /**
     * Cria um ambiente sem saidas e sem item.
     * @param nome nome do ambiente, como no arquivo da casa (ex.: "Cozinha").
     * @param descricao descricao usada nas frases do jogo (ex.: "na cozinha").
     */
    public Ambiente(String nome, String descricao)
    {
        this.nome = nome;
        this.descricao = descricao;
        saidas = new HashMap<>();
    }

    /**
     * Liga uma porta a uma direcao de saida deste ambiente.
     * @param direcao direcao da saida (ex.: "norte").
     * @param porta porta que leva ao ambiente vizinho.
     */
    public void ajustarSaida(String direcao, Porta porta)
    {
        saidas.put(direcao, porta);
    }

    /**
     * Procura a porta de uma direcao.
     * @param direcao direcao da saida (ex.: "norte").
     * @return a porta na direcao informada, ou null se nao ha saida.
     */
    public Porta getSaida(String direcao)
    {
        return saidas.get(direcao);
    }

    /**
     * @return nome do ambiente (ex.: "Cozinha").
     */
    public String getNome()
    {
        return nome;
    }

    /**
     * @return A descricao do ambiente (ex.: "na cozinha").
     */
    public String getDescricao()
    {
        return descricao;
    }

    /**
     * @return as direcoes de saida separadas por espaco (ex.: "norte leste ").
     */
    public String direcoesDeSaida() {
        String texto = "";
        for (String direcao : saidas.keySet()) {
            texto += direcao + " ";
        }
        return texto;
    }

    /**
     * @return onde o jogador esta e quais sao as saidas, em duas linhas.
     */
    public String getDescricaoLonga() {
        String desc = "Você está " + getDescricao() + "\n";
        desc += "Saídas: " + direcoesDeSaida();
        return desc;
    }

    /**
     * @return o item escondido aqui, ou null se nao houver.
     */
    public Item getItem()
    {
        return item;
    }

    /**
     * Esconde um item neste ambiente (feito no sorteio da partida).
     * @param item item a esconder.
     */
    public void colocarItem(Item item)
    {
        this.item = item;
    }

    /**
     * Retira o item, depois que o jogador o coleta.
     */
    public void removerItem()
    {
        item = null;
    }

    /**
     * @return true se o tesouro esta escondido neste ambiente.
     */
    public boolean temTesouro()
    {
        return item != null && item.ehTesouro();
    }

    /**
     * Marca o ambiente como visitado.
     * @return true se esta e a primeira entrada do jogador no ambiente.
     */
    public boolean registrarVisita()
    {
        boolean primeiraVez = !visitado;
        visitado = true;
        return primeiraVez;
    }
}
