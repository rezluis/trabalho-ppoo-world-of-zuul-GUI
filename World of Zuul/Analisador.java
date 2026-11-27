/**
 * Esta classe eh parte da aplicacao "World of Zuul".
 * "World of Zuul" eh um jogo de aventura muito simples, baseado em texto.
 *
 * Esse analisador interpreta uma linha digitada pelo usuario (no campo de
 * comando da interface grafica) como um comando "Adventure" de duas
 * palavras. Ele retorna o comando como um objeto da classe Comando.
 *
 * O analisador tem um conjunto de palavras de comando conhecidas. Ele compara
 * a entrada do usuario com os comandos conhecidos, e se a entrada nao eh um
 * dos comandos conhecidos, ele retorna um objeto comando que eh marcado como
 * um comando desconhecido.
 *
 * @author  Michael Kölling and David J. Barnes (traduzido por Julio Cesar Alves)
 * @version 2011.07.31 (2016.02.01)
 */
public class Analisador
{
    /** Guarda todas as palavras de comando validas. */
    private PalavrasComando palavrasDeComando;

    /**
     * Cria um analisador com as palavras de comando do jogo.
     */
    public Analisador()
    {
        palavrasDeComando = new PalavrasComando();
    }

    /**
     * Interpreta uma linha digitada pelo usuario.
     * @param linha texto digitado pelo usuario.
     * @return o comando correspondente.
     */
    public Comando analisar(String linha)
    {
        String palavra1 = null;
        String palavra2 = null;

        // Tenta encontrar ate duas palavras na linha
        String[] palavras = linha.trim().split("\\s+");
        if (!palavras[0].isEmpty()) {
            palavra1 = palavras[0];      // pega a primeira palavra
            if (palavras.length > 1) {
                palavra2 = palavras[1];  // pega a segunda palavra
                // obs: nos simplesmente ignoramos o resto da linha.
            }
        }

        // Agora verifica se esta palavra eh conhecida. Se for, cria um comando
        // com ela. Se nao, cria um comando "null" (para comando desconhecido)
        if(palavrasDeComando.ehComando(palavra1)) {
            return new Comando(palavra1, palavra2);
        }
        else {
            return new Comando(null, palavra2);
        }
    }

    /**
     * @return todas as palavras de comando, separadas por espaco (para a ajuda).
     */
    public String getComandosValidos(){
        return palavrasDeComando.getComandosValidos();
    }
}
