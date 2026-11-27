import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * O jogador: onde ele esta, quantas tentativas ainda tem, o que leva
 * na mochila (1 explosivo e, depois de encontrada, a chave mestra)
 * e as dicas que ja encontrou.
 */
public class Explorador
{
    /** Ambiente onde o jogador esta. */
    private Ambiente ambienteAtual;
    /** Tentativas de abrir portas que ainda restam; em 0 o jogador perde. */
    private int tentativasRestantes;
    /** Explosivos na mochila (comeca com 1). */
    private int explosivos;
    /** Chave mestra, ou null se ainda nao foi encontrada ou ja quebrou. */
    private ChaveMestra chaveMestra;
    /** Dicas encontradas, na ordem em que foram achadas. */
    private final List<Dica> dicas = new ArrayList<>();

    /**
     * Cria o jogador com 1 explosivo e sem chave mestra.
     * @param inicio ambiente onde o jogador comeca.
     * @param tentativas tentativas de abrir portas que o jogador tem.
     */
    public Explorador(Ambiente inicio, int tentativas)
    {
        ambienteAtual = inicio;
        tentativasRestantes = tentativas;
        explosivos = 1;
    }

    /**
     * @return ambiente onde o jogador esta.
     */
    public Ambiente getAmbienteAtual()
    {
        return ambienteAtual;
    }

    /**
     * Leva o jogador para outro ambiente.
     * @param ambiente novo ambiente.
     */
    public void moverPara(Ambiente ambiente)
    {
        ambienteAtual = ambiente;
    }

    /**
     * @return tentativas que ainda restam.
     */
    public int getTentativasRestantes()
    {
        return tentativasRestantes;
    }

    /**
     * Gasta uma tentativa (nunca fica negativo).
     */
    public void gastarTentativa()
    {
        if (tentativasRestantes > 0) {
            tentativasRestantes--;
        }
    }

    /**
     * @return true se ainda ha explosivo na mochila.
     */
    public boolean temExplosivo()
    {
        return explosivos > 0;
    }

    /**
     * Gasta o explosivo (nunca fica negativo).
     */
    public void usarExplosivo()
    {
        if (explosivos > 0) {
            explosivos--;
        }
    }

    /**
     * Coloca a chave mestra na mochila.
     * @param chave chave encontrada.
     */
    public void guardarChaveMestra(ChaveMestra chave)
    {
        chaveMestra = chave;
    }

    /**
     * @return true se o jogador tem uma chave mestra que ainda funciona.
     */
    public boolean temChaveMestra()
    {
        return chaveMestra != null;
    }

    /**
     * @return durabilidade da chave mestra, ou 0 se o jogador nao a tem.
     */
    public int getDurabilidadeChaveMestra()
    {
        if (chaveMestra == null) {
            return 0;
        }
        return chaveMestra.getDurabilidade();
    }

    /**
     * Anota uma dica encontrada.
     * @param dica dica encontrada.
     */
    public void guardarDica(Dica dica)
    {
        dicas.add(dica);
    }

    /**
     * @return textos das dicas encontradas, na ordem em que foram achadas (somente leitura).
     */
    public List<String> getDicasEncontradas()
    {
        List<String> textos = new ArrayList<>();
        for (Dica dica : dicas) {
            textos.add(dica.getMensagem());
        }
        return Collections.unmodifiableList(textos);
    }

    /**
     * Gasta um uso da chave mestra; se ela quebrar, sai da mochila.
     * Deve ser chamado apenas quando temChaveMestra() for true.
     * @return durabilidade que sobrou.
     */
    public int usarChaveMestra()
    {
        chaveMestra.usar();
        int restante = chaveMestra.getDurabilidade();
        if (chaveMestra.estaQuebrada()) {
            chaveMestra = null;
        }
        return restante;
    }

    /**
     * @return o que o jogador carrega, para mostrar na tela.
     */
    public String getDescricaoMochila()
    {
        String texto = "Mochila: " + explosivos + " explosivo(s)";
        if (chaveMestra != null) {
            texto += ", chave mestra (durabilidade " + chaveMestra.getDurabilidade() + ")";
        }
        return texto;
    }
}
