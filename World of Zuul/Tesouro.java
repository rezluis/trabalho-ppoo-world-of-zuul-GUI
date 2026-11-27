/**
 * O tesouro escondido. Nao pode ser coletado: o jogador precisa usar o
 * explosivo no ambiente certo.
 */
public class Tesouro extends Item
{
    /**
     * Cria o tesouro; o ambiente onde ele fica e sorteado pelo Jogo.
     */
    public Tesouro()
    {
    }

    /**
     * O tesouro nao e coletado ao entrar no ambiente.
     * @param jogador jogador que entrou no ambiente.
     * @return null, pois o tesouro continua escondido.
     */
    @Override
    public String coletar(Explorador jogador)
    {
        return null; // continua escondido
    }

    /**
     * @return descricao para o gabarito.
     */
    @Override
    public String getDescricao()
    {
        return "Tesouro";
    }

    /**
     * @return true: este e o tesouro.
     */
    @Override
    public boolean ehTesouro()
    {
        return true;
    }
}
