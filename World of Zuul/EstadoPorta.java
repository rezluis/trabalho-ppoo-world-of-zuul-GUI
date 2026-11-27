/**
 * Estados possiveis de uma porta.
 */
public enum EstadoPorta
{
    /** A porta abre normalmente. */
    FUNCIONANDO("funcionando"),
    /** A porta nao abre nesta tentativa. */
    EMPERRADA("emperrada");

    /** Texto usado nas mensagens do jogo. */
    private final String descricao;

    /**
     * @param descricao texto usado nas mensagens do jogo.
     */
    EstadoPorta(String descricao)
    {
        this.descricao = descricao;
    }

    /**
     * @return texto do estado (ex.: "emperrada").
     */
    @Override
    public String toString()
    {
        return descricao;
    }
}
