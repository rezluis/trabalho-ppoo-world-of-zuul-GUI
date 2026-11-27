import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.Border;

/**
 * Janela do jogo (Figura 2): mapa da casa no centro, tentativas restantes e
 * durabilidade da chave mestra a esquerda, dicas encontradas a direita e,
 * embaixo, as mensagens do jogo com o campo onde o jogador digita os comandos.
 *
 * A janela so mostra informacoes: quem decide o que aparecer e o que fazer
 * com cada comando digitado e a Simulacao.
 * Todos os metodos publicos podem ser chamados de qualquer thread.
 * @author David J. Barnes and Michael Kolling and Luiz Merschmann
 */
public class JanelaSimulacao extends JFrame{
    /** Versao da classe para serializacao (exigido por JFrame). */
    private static final long serialVersionUID = 1L;
    /** Fonte dos titulos dos paineis laterais. */
    private static final Font FONTE_TITULO = new Font("Arial", Font.BOLD, 17);
    /** Fonte dos numeros (tentativas e durabilidade). */
    private static final Font FONTE_VALOR = new Font("Arial", Font.PLAIN, 22);
    /** Fonte das mensagens, das dicas e do campo de comando. */
    private static final Font FONTE_TEXTO = new Font("Arial", Font.PLAIN, 15);
    /** Borda preta que separa as areas da janela, como na Figura 2. */
    private static final Border BORDA = BorderFactory.createLineBorder(Color.BLACK, 2);
    /** Largura, em pixels, dos paineis da esquerda e da direita. */
    private static final int LARGURA_LATERAL = 210;
    /** Linhas visiveis na area de mensagens. */
    private static final int LINHAS_MENSAGENS = 9;

    /** Mapa desenhado no centro da janela. */
    private Mapa mapa;
    /** Componente que desenha o mapa. */
    private VisaoMapa visaoMapa;
    /** Numero de tentativas restantes (painel da esquerda). */
    private JLabel rotuloTentativas;
    /** Durabilidade da chave mestra (painel da esquerda). */
    private JLabel rotuloDurabilidade;
    /** Dicas encontradas (painel da direita). */
    private JTextArea areaDicas;
    /** Historico de mensagens do jogo (parte de baixo). */
    private JTextArea areaMensagens;
    /** Campo onde o jogador digita os comandos (parte de baixo). */
    private JTextField campoComando;
    /** Uma imagem por simbolo, criada na primeira vez e reaproveitada. */
    private final Map<Character, Image> imagens = new HashMap<>();

    /**
     * Monta e mostra a janela.
     * @param mapa mapa a desenhar no centro.
     */
    public JanelaSimulacao(Mapa mapa){
        this.mapa = mapa;
        visaoMapa = new VisaoMapa(mapa.getLargura(),mapa.getAltura());
        // o mapa e redesenhado quando a janela muda de tamanho
        visaoMapa.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                atualizar();
            }
        });

        JPanel painelMapa = new JPanel(new BorderLayout());
        painelMapa.setBorder(BORDA);
        painelMapa.add(visaoMapa, BorderLayout.CENTER);

        Container conteudo = getContentPane();
        conteudo.add(criarPainelSituacao(), BorderLayout.WEST);
        conteudo.add(painelMapa, BorderLayout.CENTER);
        conteudo.add(criarPainelDicas(), BorderLayout.EAST);
        conteudo.add(criarPainelMensagens(), BorderLayout.SOUTH);

        setTitle("World of Zuul");
        setSize(1000, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
        campoComando.requestFocusInWindow();
    }

    /**
     * Painel da esquerda: tentativas restantes e durabilidade da chave mestra.
     * @return o painel montado.
     */
    private JPanel criarPainelSituacao() {
        rotuloTentativas = criarRotulo("-", FONTE_VALOR);
        rotuloDurabilidade = criarRotulo("-", FONTE_VALOR);

        JPanel painel = new JPanel(new GridLayout(4, 1));
        painel.setBorder(BORDA);
        painel.setPreferredSize(new Dimension(LARGURA_LATERAL, 0));
        painel.add(criarRotulo("<html><center>Nº de Tentativas<br>Restantes:</center></html>", FONTE_TITULO));
        painel.add(rotuloTentativas);
        painel.add(criarRotulo("<html><center>Durabilidade da<br>Chave Mestra:</center></html>", FONTE_TITULO));
        painel.add(rotuloDurabilidade);
        return painel;
    }

    /**
     * Painel da direita: dicas que o jogador ja encontrou.
     * @return o painel montado.
     */
    private JPanel criarPainelDicas() {
        areaDicas = criarAreaTexto();
        areaDicas.setOpaque(false);

        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.setBorder(BorderFactory.createCompoundBorder(BORDA,
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        painel.setPreferredSize(new Dimension(LARGURA_LATERAL, 0));
        painel.add(criarRotulo("<html><center>Dicas<br>Encontradas:</center></html>", FONTE_TITULO),
            BorderLayout.NORTH);
        painel.add(areaDicas, BorderLayout.CENTER);
        return painel;
    }

    /**
     * Parte de baixo: historico de mensagens e campo de comando.
     * @return o painel montado.
     */
    private JPanel criarPainelMensagens() {
        areaMensagens = criarAreaTexto();
        areaMensagens.setRows(LINHAS_MENSAGENS);
        JScrollPane rolagem = new JScrollPane(areaMensagens);
        rolagem.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));

        campoComando = new JTextField();
        campoComando.setFont(FONTE_TEXTO);
        campoComando.setBorder(BorderFactory.createEmptyBorder());
        JLabel prompt = new JLabel("> ");
        prompt.setFont(FONTE_TEXTO);

        JPanel linhaComando = new JPanel(new BorderLayout());
        linhaComando.setBorder(BorderFactory.createEmptyBorder(0, 8, 6, 8));
        linhaComando.setBackground(Color.WHITE);
        linhaComando.add(prompt, BorderLayout.WEST);
        linhaComando.add(campoComando, BorderLayout.CENTER);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BORDA);
        painel.setBackground(Color.WHITE);
        painel.add(rolagem, BorderLayout.CENTER);
        painel.add(linhaComando, BorderLayout.SOUTH);
        return painel;
    }

    /**
     * @param texto texto do rotulo (aceita HTML simples para quebrar linha).
     * @param fonte fonte do texto.
     * @return rotulo centralizado.
     */
    private static JLabel criarRotulo(String texto, Font fonte) {
        JLabel rotulo = new JLabel(texto, SwingConstants.CENTER);
        rotulo.setFont(fonte);
        return rotulo;
    }

    /**
     * @return area de texto somente leitura, com quebra de linha entre palavras.
     */
    private static JTextArea criarAreaTexto() {
        JTextArea area = new JTextArea();
        area.setFont(FONTE_TEXTO);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    /**
     * Mostra o estado atual do mapa. O desenho e feito na thread da interface.
     */
    public void atualizar(){
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                redesenharMapa();
            }
        });
    }

    /**
     * Desenha o cenario e, por cima, o jogador. Roda na thread da interface.
     */
    private void redesenharMapa() {
        if (!visaoMapa.preparePaint()) {
            return; // a janela ainda nao tem tamanho
        }
        for(int i = 0; i < mapa.getLargura(); i++){
            for(int j = 0; j < mapa.getAltura(); j++){
                ItemMapa item = mapa.getItem(i, j);
                if(item != null){
                    desenhar(item);
                }
            }
        }
        Jogador jogador = mapa.getJogador();
        if (jogador != null && jogador.getPosicao() != null) {
            desenhar(jogador);
        }

        visaoMapa.repaint();
    }

    /**
     * Acrescenta uma linha a area de mensagens e rola ate o fim.
     * @param mensagem texto a acrescentar.
     */
    public void mostrarMensagem(final String mensagem) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                areaMensagens.append(mensagem + "\n");
                areaMensagens.setCaretPosition(areaMensagens.getDocument().getLength());
            }
        });
    }

    /**
     * @param tentativas tentativas restantes, mostradas no painel da esquerda.
     */
    public void mostrarTentativas(final int tentativas) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                rotuloTentativas.setText(String.valueOf(tentativas));
            }
        });
    }

    /**
     * @param texto durabilidade ja formatada (ex.: "7", ou um traco sem chave).
     */
    public void mostrarDurabilidadeChave(final String texto) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                rotuloDurabilidade.setText(texto);
            }
        });
    }

    /**
     * @param dicas textos das dicas encontradas, mostrados no painel da direita.
     */
    public void mostrarDicas(List<String> dicas) {
        final String texto = String.join("\n\n", dicas);
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                areaDicas.setText(texto);
            }
        });
    }

    /**
     * Define quem recebe cada comando digitado. Linhas em branco sao ignoradas.
     * @param ouvinte recebe o texto digitado, na thread da interface.
     */
    public void aoDigitarComando(final OuvinteComando ouvinte) {
        campoComando.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String linha = campoComando.getText().trim();
                campoComando.setText("");
                if (!linha.isEmpty()) {
                    ouvinte.comandoDigitado(linha);
                }
            }
        });
    }

    /**
     * Libera ou bloqueia o campo de comando (bloqueado enquanto o jogador anda
     * e depois que o jogo termina).
     * @param habilitado true para liberar o campo.
     */
    public void habilitarComando(final boolean habilitado) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                campoComando.setEnabled(habilitado);
                if (habilitado) {
                    campoComando.requestFocusInWindow();
                }
            }
        });
    }

    /**
     * Desenha um item na celula da posicao dele.
     * @param item item a desenhar.
     */
    private void desenhar(ItemMapa item) {
        Posicao posicao = item.getPosicao();
        visaoMapa.desenharImagem(posicao.getX(), posicao.getY(), imagemDe(item));
    }

    /**
     * @param item item do mapa.
     * @return a imagem do simbolo do item, criada so na primeira vez.
     */
    private Image imagemDe(ItemMapa item) {
        char simbolo = item.getSimbolo();
        Image imagem = imagens.get(simbolo);
        if (imagem == null) {
            imagem = criarImagem(simbolo);
            imagens.put(simbolo, imagem);
        }
        return imagem;
    }

    /**
     * A interface decide como cada item aparece a partir do simbolo dele.
     * Simbolos sem imagem propria sao desenhados como texto.
     * @param simbolo simbolo do item.
     * @return imagem a desenhar.
     */
    private Image criarImagem(char simbolo) {
        switch (simbolo) {
            case Parede.SIMBOLO:
                return carregarImagem("/Imagens/tijolo.png");
            case Jogador.SIMBOLO:
                return carregarImagem("/Imagens/pessoa.png");
            default:
                return desenharCaractere(simbolo);
        }
    }

    /**
     * Carrega uma imagem que esta junto das classes (pasta Imagens).
     * @param caminho caminho da imagem a partir da raiz do classpath.
     * @return a imagem carregada.
     * @throws IllegalStateException se a imagem nao existir (falha na instalacao do jogo).
     */
    private Image carregarImagem(String caminho) {
        URL url = JanelaSimulacao.class.getResource(caminho);
        if (url == null) {
            throw new IllegalStateException("Imagem nao encontrada: " + caminho);
        }
        return new ImageIcon(url).getImage();
    }

    /**
     * Cria uma imagem 40x40 com o caractere centralizado (usada nos letreiros).
     * @param c caractere a desenhar.
     * @return imagem transparente com o caractere em preto.
     */
    private static Image desenharCaractere(char c) {
        int largura = 40;
        int altura = 40;

        BufferedImage imagem = new BufferedImage(
            largura,
            altura,
            BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = imagem.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                           RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.setColor(Color.BLACK);

        // centraliza a letra na celula
        FontMetrics medidas = g.getFontMetrics();
        String texto = String.valueOf(c);
        int x = (largura - medidas.stringWidth(texto)) / 2;
        int y = (altura - medidas.getHeight()) / 2 + medidas.getAscent();
        g.drawString(texto, x, y);

        g.dispose();

        return imagem;
    }

    /**
     * Fornece uma visualizacao grafica do mapa. Esta eh
     * uma classe interna que define os componentes da GUI.
     * Ela contém alguns detalhes mais avancados sobre GUI
     * que voce pode ignorar para realizacao do seu trabalho.
     */
    private class VisaoMapa extends JPanel{

        /** Versao da classe para serializacao (exigido por JPanel). */
        private static final long serialVersionUID = 1L;
        /** Tamanho de cada celula, em pixels, usado para o tamanho preferido. */
        private final int VIEW_SCALING_FACTOR = 6;
        /** Colunas do mapa. */
        private int larguraMapa;
        /** Linhas do mapa. */
        private int alturaMapa;
        /** Largura de cada celula na tela, em pixels. */
        private int xScale;
        /** Altura de cada celula na tela, em pixels. */
        private int yScale;
        /** Tamanho do componente no ultimo desenho; quando muda, a imagem e recriada. */
        private Dimension tamanho;
        /** Pincel que desenha na imagem interna. */
        private Graphics g;
        /** Imagem interna onde o mapa e desenhado antes de ir para a tela. */
        private Image imagemMapa;

        /**
         * Cria um novo componente VisaoMapa.
         * @param largura colunas do mapa.
         * @param altura linhas do mapa.
         */
        public VisaoMapa(int largura, int altura)
        {
            larguraMapa = largura;
            alturaMapa = altura;
            setBackground(Color.white);
            tamanho = new Dimension(0, 0);
        }

        /**
         * Informa para o gerenciador GUI o tamanho.
         * @return tamanho preferido do componente.
         */
        public Dimension getPreferredSize()
        {
            return new Dimension(larguraMapa * VIEW_SCALING_FACTOR,
                                 alturaMapa * VIEW_SCALING_FACTOR);
        }

        /**
         * Prepara para um novo ciclo de exibicao. Uma vez que o componente
         * pode ser redimensionado, calcula o "fator de escala" novamente.
         * @return false se o componente ainda nao tem tamanho para ser desenhado.
         */
        public boolean preparePaint()
        {
            if(getWidth() <= 0 || getHeight() <= 0) {
                return false;
            }
            if(!tamanho.equals(getSize())) {  // se o tamanho mudou...
                tamanho = getSize();
                imagemMapa = visaoMapa.createImage(tamanho.width, tamanho.height);
                g = imagemMapa.getGraphics();

                xScale = tamanho.width / larguraMapa;
                if(xScale < 1) {
                    xScale = VIEW_SCALING_FACTOR;
                }
                yScale = tamanho.height / alturaMapa;
                if(yScale < 1) {
                    yScale = VIEW_SCALING_FACTOR;
                }
            }
            g.setColor(Color.white);
            g.fillRect(0, 0, tamanho.width, tamanho.height);
            g.setColor(Color.gray);
            for(int i = 0, x = 0; x < tamanho.width; i++, x = i * xScale) {
                g.drawLine(x, 0, x, tamanho.height - 1);
            }
            for(int i = 0, y = 0; y < tamanho.height; i++, y = i * yScale) {
                g.drawLine(0, y, tamanho.width - 1, y);
            }
            return true;
        }

        /**
         * Desenha a imagem para um determinado item.
         * @param x coluna da celula.
         * @param y linha da celula.
         * @param image imagem do item.
         */
        public void desenharImagem(int x, int y, Image image)
        {
            g.drawImage(image, x * xScale + 1, y * yScale + 1,
                        xScale - 1, yScale - 1, this);
        }

        /**
         * O componente VisaoMapa precisa ser reexibido. Copia a
         * imagem interna para a tela.
         * @param g pincel da tela, fornecido pelo Swing.
         */
        public void paintComponent(Graphics g)
        {
            super.paintComponent(g);
            if(imagemMapa != null) {
                g.drawImage(imagemMapa, 0, 0, null);
            }
        }
    }

}
