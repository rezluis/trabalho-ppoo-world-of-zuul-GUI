/**
 * Item que pode estar em um ambiente da casa.
 * Cada tipo de item decide o que acontece quando o jogador o encontra.
 */
public abstract class Item
{
    /**
     * Construtor usado pelas subclasses.
     */
    protected Item()
    {
    }

    /**
     * Chamado na primeira vez que o jogador entra no ambiente do item.
     * @param jogador jogador que encontrou o item.
     * @return mensagem para o jogador se o item foi coletado (e sai do
     *         ambiente), ou null se ele continua escondido ali.
     */
    public abstract String coletar(Explorador jogador);

    /**
     * @return descricao do item para o gabarito.
     */
    public abstract String getDescricao();

    /**
     * @return true apenas para o tesouro.
     */
    public boolean ehTesouro()
    {
        return false;
    }
}
