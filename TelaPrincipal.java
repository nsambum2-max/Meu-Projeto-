package view;

import model.DadoEstatistico;
import service.GraficoService;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * A nossa interface principal. Ela herda o JFrame, a janela base do Java Swing.
 * Isso faz parte da camada 'View' (Visão).
 */
public class TelaPrincipal extends JFrame {

    // Lista onde guardamos os dados em memória enquanto rodamos o app
    private List<DadoEstatistico> meusDados;
    // Classe de serviço para cálculos e gráficos
    private GraficoService servico;

    // Elementos visuais que precisamos alterar depois
    private JTextField campoCategoria;
    private JTextField campoValor;
    private JTextArea areaTextoDados;
    private JLabel labelEstatisticas;
    private JPanel painelCentroGrafico;

    // Guarda o último gráfico gerado para poder exportar
    private JFreeChart ultimoGraficoGerado;

    public TelaPrincipal() {
        meusDados = new ArrayList<>();
        servico = new GraficoService();

        configurarJanelaBase();
        montarInterfaceVisual();
    }

    private void configurarJanelaBase() {
        setTitle("Visualização de Dados com JFreeChart");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Posição no centro da tela
        setLayout(new BorderLayout(10, 10)); // Divide a tela em 5 regiões (N, S, E, W, C)
    }

    private void montarInterfaceVisual() {
        // ---- CIMA (Entrada de Dados) ----
        JPanel painelTopo = new JPanel(new FlowLayout());
        
        painelTopo.add(new JLabel("Categoria:"));
        campoCategoria = new JTextField(15);
        painelTopo.add(campoCategoria);

        painelTopo.add(new JLabel("Valor (Nº):"));
        campoValor = new JTextField(10);
        painelTopo.add(campoValor);

        JButton btnAdicionar = new JButton("Adicionar");
        btnAdicionar.addActionListener(e -> acaoAdicionarDado());
        painelTopo.add(btnAdicionar);

        add(painelTopo, BorderLayout.NORTH); // Adiciona na parte de cima do BorderLayout

        // ---- ESQUERDA (Dados Inseridos e Estatísticas) ----
        JPanel painelEsquerda = new JPanel(new BorderLayout());
        painelEsquerda.setPreferredSize(new Dimension(250, 0));
        painelEsquerda.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        areaTextoDados = new JTextArea();
        areaTextoDados.setEditable(false); // O utilizador não pode escrever direto aqui
        JScrollPane scrollPane = new JScrollPane(areaTextoDados);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Lista de Dados"));
        painelEsquerda.add(scrollPane, BorderLayout.CENTER);

        labelEstatisticas = new JLabel("<html>Média: 0.0 <br>Máximo: 0.0 <br>Mínimo: 0.0</html>");
        labelEstatisticas.setBorder(BorderFactory.createTitledBorder("Estatísticas Opcionais"));
        painelEsquerda.add(labelEstatisticas, BorderLayout.SOUTH);

        add(painelEsquerda, BorderLayout.WEST); // Adiciona na parte esquerda

        // ---- CENTRO (Área do Gráfico) ----
        painelCentroGrafico = new JPanel(new BorderLayout());
        painelCentroGrafico.setBorder(BorderFactory.createTitledBorder("Exibição do Gráfico"));
        add(painelCentroGrafico, BorderLayout.CENTER); // Toma o resto da tela

        // ---- BAIXO (Botões de Ação Final) ----
        JPanel painelBaixo = new JPanel(new FlowLayout());

        JButton btnBarra = new JButton("Gerar Gráfico de Barras");
        btnBarra.addActionListener(e -> exibirGrafico(true));

        JButton btnPizza = new JButton("Gerar Gráfico de Pizza");
        btnPizza.addActionListener(e -> exibirGrafico(false));
        
        JButton btnLimpar = new JButton("Limpar Tudo");
        btnLimpar.addActionListener(e -> acaoLimparTudo());

        JButton btnExportar = new JButton("Exportar Imagem");
        btnExportar.addActionListener(e -> acaoExportarImagem());

        painelBaixo.add(btnBarra);
        painelBaixo.add(btnPizza);
        painelBaixo.add(btnExportar);
        painelBaixo.add(btnLimpar);

        add(painelBaixo, BorderLayout.SOUTH);
    }

    // --- Métodos de Ação (Acontecem quando clicamos nos botões) ---

    private void acaoAdicionarDado() {
        String categoria = campoCategoria.getText();
        String valorTexto = campoValor.getText();

        // 1. Validar se não está vazio
        if (categoria.isEmpty() || valorTexto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preenche os dois campos!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return; // Interrompe
        }

        try {
            // 2. Tentar transformar o texto do valor para número Decimal
            // O replace garante que se usar vírgula, muda para ponto.
            double valorNum = Double.parseDouble(valorTexto.replace(",", "."));
            
            // 3. Adicionar na nossa lista
            DadoEstatistico novo = new DadoEstatistico(categoria, valorNum);
            meusDados.add(novo);

            // 4. Limpar os campos e atualizar ecrã
            campoCategoria.setText("");
            campoValor.setText("");
            campoCategoria.requestFocus(); // Volta o cursor pro 1º campo

            atualizarTelaEsquerda();

        } catch (NumberFormatException error) {
            // Tratamento de erro se ele puser letras no campo de valor
            JOptionPane.showMessageDialog(this, "Deves digitar um NÚMERO no campo Valor.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarTelaEsquerda() {
        // Atualiza a caixa de texto
        StringBuilder textoEcra = new StringBuilder();
        for (DadoEstatistico d : meusDados) {
            textoEcra.append(d.getCategoria()).append(" => ").append(d.getValor()).append("\n");
        }
        areaTextoDados.setText(textoEcra.toString());

        // Atualiza Estatísticas
        if (!meusDados.isEmpty()) {
            double med = servico.calcularMedia(meusDados);
            double max = servico.encontrarMaximo(meusDados);
            double min = servico.encontrarMinimo(meusDados);

            // Uso do <html> para poder pular linhas no JLabel. Uso %.2f para ter duas casas decimais.
            String refEstatistica = String.format("<html><b>Resumo:</b><br><br>Média: %.2f<br>Máximo: %.2f<br>Mínimo: %.2f</html>", 
                                                  med, max, min);
            labelEstatisticas.setText(refEstatistica);
        }
    }

    private void exibirGrafico(boolean ehBarras) {
        // Validação p/ não gerar gráfico em vazio
        if (meusDados.isEmpty()) {
            JOptionPane.showMessageDialog(this, "A tua lista de dados está vazia! Adiciona itens primeiro.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFreeChart graficoGerado;
        
        if (ehBarras) {
            graficoGerado = servico.criarGraficoBarras(meusDados);
        } else {
            graficoGerado = servico.criarGraficoPizza(meusDados);
        }

        // Guardar referência para exportação
        ultimoGraficoGerado = graficoGerado;

        // Limpar painel velho e adicionar novo
        painelCentroGrafico.removeAll();
        // O ChartPanel é um container especial do JFreeChart p/ colocar num JFrame
        ChartPanel meuPainelGrafico = new ChartPanel(graficoGerado);
        painelCentroGrafico.add(meuPainelGrafico, BorderLayout.CENTER);
        
        // Forçar "refresh" gráfico visual do Swing
        painelCentroGrafico.validate();
        painelCentroGrafico.repaint();
    }
    
    private void acaoLimparTudo() {
        meusDados.clear(); // Esvazia a memória
        areaTextoDados.setText("");
        labelEstatisticas.setText("<html>Média: 0.0 <br>Máximo: 0.0 <br>Mínimo: 0.0</html>");
        ultimoGraficoGerado = null; // Limpa a referência do gráfico
        painelCentroGrafico.removeAll(); // Tira o grafico
        painelCentroGrafico.validate();
        painelCentroGrafico.repaint();
    }

    /**
     * Exporta o último gráfico gerado como ficheiro PNG.
     * Usa JFileChooser para o utilizador escolher onde e com que nome guardar.
     */
    private void acaoExportarImagem() {
        if (ultimoGraficoGerado == null) {
            JOptionPane.showMessageDialog(this, 
                "Gera um gráfico primeiro antes de exportar!", 
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Abrir diálogo para o utilizador escolher onde guardar
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Gráfico como Imagem");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Imagem PNG (*.png)", "png"));
        fileChooser.setSelectedFile(new File("grafico.png")); // Nome sugerido

        int resultado = fileChooser.showSaveDialog(this);

        if (resultado == JFileChooser.APPROVE_OPTION) {
            File ficheiro = fileChooser.getSelectedFile();

            // Garantir que o ficheiro tem extensão .png
            if (!ficheiro.getName().toLowerCase().endsWith(".png")) {
                ficheiro = new File(ficheiro.getAbsolutePath() + ".png");
            }

            try {
                servico.exportarComoImagem(ultimoGraficoGerado, ficheiro, 800, 600);
                JOptionPane.showMessageDialog(this, 
                    "Gráfico exportado com sucesso!\n" + ficheiro.getAbsolutePath(), 
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Erro ao guardar a imagem: " + ex.getMessage(), 
                    "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
