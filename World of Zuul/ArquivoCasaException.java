/**
 * Erro no arquivo da casa (casa.txt): ele nao pode ser aberto ou lido, ou o
 * conteudo esta fora do formato esperado (secao faltando, linha com campos a
 * menos, numero invalido, ambiente desconhecido, ponto de referencia em uma
 * parede...).
 *
 * E uma excecao verificada: quem le o arquivo precisa declarar ou tratar o
 * erro. Ela sobe ate o metodo main, que mostra a mensagem ao usuario em vez
 * de deixar o programa terminar com um rastro de pilha.
 */
public class ArquivoCasaException extends Exception
{
    /** Versao da classe para serializacao (exigido por Exception). */
    private static final long serialVersionUID = 1L;

    /**
     * Cria a excecao com uma mensagem.
     * @param mensagem explicacao do problema, para mostrar ao usuario.
     */
    public ArquivoCasaException(String mensagem)
    {
        super(mensagem);
    }

    /**
     * Cria a excecao guardando o erro original que a causou.
     * @param mensagem explicacao do problema, para mostrar ao usuario.
     * @param causa excecao original (ex.: IOException ou NumberFormatException).
     */
    public ArquivoCasaException(String mensagem, Throwable causa)
    {
        super(mensagem, causa);
    }
}
