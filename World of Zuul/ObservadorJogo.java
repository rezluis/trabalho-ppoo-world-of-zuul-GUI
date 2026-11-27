/**
 * Quem acompanha uma partida: recebe os textos que o jogo quer mostrar e e
 * avisado quando o jogador muda de ambiente. Assim o Jogo nao depende da
 * interface grafica: ele so conversa com esta interface, implementada
 * pela Simulacao.
 */
public interface ObservadorJogo
{
    /**
     * Mostra um texto do jogo para o jogador.
     * @param texto uma linha de texto do jogo (pode ser vazia).
     */
    void exibirMensagem(String texto);

    /**
     * Chamado quando o jogador passa por uma porta, antes de o novo
     * ambiente ser descrito.
     * @param nomeAmbiente nome do ambiente onde o jogador entrou.
     */
    void aoMudarDeAmbiente(String nomeAmbiente);
}
