/**
 * Recebe cada comando que o jogador digita no campo de comando da
 * JanelaSimulacao. Assim a janela nao precisa conhecer o jogo: ela so
 * repassa o texto para quem se registrou como ouvinte.
 */
public interface OuvinteComando {

    /**
     * Chamado na thread da interface quando o jogador aperta Enter.
     * @param linha texto digitado, sem espacos nas pontas e nunca vazio.
     */
    void comandoDigitado(String linha);
}
