/**
 * Chave mestra: abre qualquer porta, mesmo emperrada, mas se desgasta
 * a cada uso e quebra quando a durabilidade chega a zero.
 */
public class ChaveMestra extends Item
{
    /** Usos que ainda restam. */
    private int durabilidade;

    /**
     * @param durabilidade quantidade de usos antes de quebrar.
     */
    public ChaveMestra(int durabilidade)
    {
        this.durabilidade = durabilidade;
    }

    /**
     * Coloca a chave na mochila do jogador.
     * @param jogador jogador que encontrou a chave.
     * @return mensagem contando o que a chave faz.
     */
    @Override
    public String coletar(Explorador jogador)
    {
        jogador.guardarChaveMestra(this);
        return "Você encontrou a chave mestra! Ela abre qualquer porta e aguenta "
            + durabilidade + " uso(s). Use: usar <direção>.";
    }

    /**
     * @return descricao para o gabarito.
     */
    @Override
    public String getDescricao()
    {
        return "Chave mestra (durabilidade " + durabilidade + ")";
    }

    /**
     * Gasta um uso da chave (nunca fica negativo).
     */
    public void usar()
    {
        if (durabilidade > 0) {
            durabilidade--;
        }
    }

    /**
     * @return usos que ainda restam.
     */
    public int getDurabilidade()
    {
        return durabilidade;
    }

    /**
     * @return true se a chave nao tem mais usos.
     */
    public boolean estaQuebrada()
    {
        return durabilidade == 0;
    }
}
