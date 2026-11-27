/**
 * Dica que informa um ambiente onde o tesouro NAO esta.
 */
public class Dica extends Item
{
    /** Ambiente que a dica descarta. */
    private final Ambiente semTesouro;

    /**
     * @param semTesouro ambiente onde o tesouro nao esta.
     */
    public Dica(Ambiente semTesouro)
    {
        this.semTesouro = semTesouro;
    }

    /**
     * Anota a dica no jogador, para aparecer no painel de dicas.
     * @param jogador jogador que encontrou a dica.
     * @return mensagem com a dica.
     */
    @Override
    public String coletar(Explorador jogador)
    {
        jogador.guardarDica(this);
        return "Você encontrou uma dica: o tesouro NÃO está " + semTesouro.getDescricao() + ".";
    }

    /**
     * @return texto da dica para o jogador (ex.: "O tesouro não está na cozinha").
     */
    public String getMensagem()
    {
        return "O tesouro não está " + semTesouro.getDescricao();
    }

    /**
     * @return descricao para o gabarito (ex.: "o tesouro não está em Cozinha").
     */
    @Override
    public String getDescricao()
    {
        return "o tesouro não está em " + semTesouro.getNome();
    }
}
