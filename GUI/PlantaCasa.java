import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Descreve a casa da simulacao: o desenho de paredes e letreiros e o
 * ponto de referencia de cada comodo. Tudo e lido do arquivo da casa
 * (secoes [PLANTA] e [AMBIENTES]); para trocar de casa, muda-se o arquivo.
 */
public class PlantaCasa {

    /** Caractere que representa uma posicao vazia no desenho. */
    private static final char VAZIO = ' ';
    /** Campos de uma linha de [AMBIENTES]: nome;x;y;descricao. */
    private static final int CAMPOS_AMBIENTE = 4;

    /** '#' = parede, espaco = vazio, qualquer outro caractere = letra do letreiro. */
    private final List<String> desenho = new ArrayList<>();

    /** Ponto de referencia de cada comodo, na ordem do arquivo. */
    private final Map<String, Posicao> comodos = new LinkedHashMap<>();

    /**
     * Le e valida o arquivo da casa.
     * @param nomeArquivo caminho do arquivo da casa (ex.: casa.txt).
     * @throws ArquivoCasaException se o arquivo nao puder ser lido ou estiver fora do formato.
     */
    public PlantaCasa(String nomeArquivo) throws ArquivoCasaException {
        List<String[]> ambientes = carregarDados(nomeArquivo);
        validarDesenho();
        for (String[] campos : ambientes) {
            adicionarComodo(campos);
        }
    }

    /**
     * Le o arquivo da casa: as linhas de [PLANTA] vao para o desenho e as
     * linhas de [AMBIENTES] sao devolvidas ja divididas em campos.
     * O try-with-resources fecha o arquivo mesmo se a leitura falhar.
     * @param nomeArquivo caminho do arquivo da casa.
     * @return linhas de [AMBIENTES], divididas em campos.
     * @throws ArquivoCasaException se o arquivo nao existir ou nao puder ser lido.
     */
    private List<String[]> carregarDados(String nomeArquivo) throws ArquivoCasaException {
        List<String[]> ambientes = new ArrayList<>();
        try (BufferedReader arq = new BufferedReader(new FileReader(nomeArquivo, StandardCharsets.UTF_8))) {
            String secao = "";
            String linha = arq.readLine();
            while (linha != null) {
                String limpa = linha.trim();
                if (limpa.startsWith("[")) {
                    secao = limpa;
                } else if (!limpa.isEmpty() && !limpa.startsWith("//")) {
                    if (secao.equals("[PLANTA]")) {
                        desenho.add(linha); // sem trim: os espacos fazem parte do desenho
                    } else if (secao.equals("[AMBIENTES]")) {
                        ambientes.add(limpa.split(";"));
                    }
                }
                linha = arq.readLine();
            }
        } catch (FileNotFoundException e) {
            throw new ArquivoCasaException("Impossivel abrir o arquivo " + nomeArquivo + ".", e);
        } catch (IOException e) {
            throw new ArquivoCasaException("Problema na leitura do arquivo " + nomeArquivo + ".", e);
        }
        return ambientes;
    }

    /**
     * @return quantidade de colunas do desenho.
     */
    public int getLargura() {
        return desenho.get(0).length();
    }

    /**
     * @return quantidade de linhas do desenho.
     */
    public int getAltura() {
        return desenho.size();
    }

    /**
     * Cria o item correspondente a uma posicao do desenho.
     * @param x coluna do desenho.
     * @param y linha do desenho.
     * @return uma Parede, uma Letra ou null se a posicao estiver vazia.
     */
    public ItemMapa criarItem(int x, int y) {
        char c = desenho.get(y).charAt(x);
        if (c == Parede.SIMBOLO) {
            return new Parede(new Posicao(x, y));
        } else if (c != VAZIO) {
            return new Letra(new Posicao(x, y), c);
        }
        return null;
    }

    /**
     * @return nomes dos comodos, na ordem em que foram cadastrados (somente leitura).
     */
    public Set<String> getNomesComodos() {
        return Collections.unmodifiableSet(comodos.keySet());
    }

    /**
     * @param nome nome do comodo.
     * @return posicao de referencia do comodo.
     * @throws IllegalArgumentException se o comodo nao existir (erro de programacao:
     *         os nomes vem do mesmo arquivo usado pelo jogo).
     */
    public Posicao getPosicaoComodo(String nome) {
        Posicao posicao = comodos.get(nome);
        if (posicao == null) {
            throw new IllegalArgumentException("Comodo desconhecido: " + nome);
        }
        return posicao;
    }

    /**
     * Todas as linhas precisam ter o mesmo tamanho; senao o mapa fica torto.
     * @throws ArquivoCasaException se faltar a secao [PLANTA] ou uma linha tiver outro tamanho.
     */
    private void validarDesenho() throws ArquivoCasaException {
        if (desenho.isEmpty()) {
            throw new ArquivoCasaException("O arquivo da casa nao tem a secao [PLANTA].");
        }
        for (int y = 0; y < desenho.size(); y++) {
            if (desenho.get(y).length() != getLargura()) {
                throw new ArquivoCasaException("A linha " + y + " da planta tem "
                    + desenho.get(y).length() + " caracteres; o esperado e " + getLargura() + ".");
            }
        }
    }

    /**
     * Registra um comodo a partir de uma linha de [AMBIENTES], conferindo se
     * a linha esta completa e se o ponto de referencia esta dentro da planta
     * e nao cai numa parede. Se a planta mudar e uma referencia ficar
     * invalida, o erro aparece ao criar a planta.
     * @param campos campos da linha: nome;x;y;descricao.
     * @throws ArquivoCasaException se a linha estiver incompleta, x ou y nao
     *         forem numeros, ou o ponto for invalido.
     */
    private void adicionarComodo(String[] campos) throws ArquivoCasaException {
        if (campos.length < CAMPOS_AMBIENTE) {
            throw new ArquivoCasaException("Linha de [AMBIENTES] incompleta: \""
                + String.join(";", campos) + "\". O formato e nome;x;y;descricao.");
        }
        String nome = campos[0].trim();
        int x;
        int y;
        try {
            x = Integer.parseInt(campos[1].trim());
            y = Integer.parseInt(campos[2].trim());
        } catch (NumberFormatException e) {
            throw new ArquivoCasaException("As coordenadas do comodo \"" + nome
                + "\" precisam ser numeros inteiros.", e);
        }

        boolean dentro = x >= 0 && x < getLargura() && y >= 0 && y < getAltura();
        ItemMapa item = dentro ? criarItem(x, y) : null;
        if (!dentro || (item != null && item.bloqueiaPassagem())) {
            throw new ArquivoCasaException("O comodo \"" + nome + "\" aponta para (" + x + ", " + y
                + "), que esta fora da planta ou numa parede.");
        }
        comodos.put(nome, new Posicao(x, y));
    }
}
