package service;

import model.DadoEstatistico;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Classe responsável por processar os dados e gerar estatísticas e gráficos.
 * Isso faz parte da camada 'Service' (Serviço).
 */
public class GraficoService {

    // --- Parte Estatística ---

    public double calcularMedia(List<DadoEstatistico> dados) {
        if (dados == null || dados.isEmpty()) return 0.0;
        
        double soma = 0;
        for (DadoEstatistico dado : dados) {
            soma += dado.getValor();
        }
        return soma / dados.size();
    }

    public double encontrarMaximo(List<DadoEstatistico> dados) {
        if (dados == null || dados.isEmpty()) return 0.0;
        
        // Assumimos que o primeiro é o maior inicialmente
        double maximo = dados.get(0).getValor();
        for (DadoEstatistico dado : dados) {
            if (dado.getValor() > maximo) {
                maximo = dado.getValor();
            }
        }
        return maximo;
    }

    public double encontrarMinimo(List<DadoEstatistico> dados) {
        if (dados == null || dados.isEmpty()) return 0.0;
        
        // Assumimos que o primeiro é o menor inicialmente
        double minimo = dados.get(0).getValor();
        for (DadoEstatistico dado : dados) {
            if (dado.getValor() < minimo) {
                minimo = dado.getValor();
            }
        }
        return minimo;
    }

    // --- Parte de Geração de Gráficos (JFreeChart) ---

    public JFreeChart criarGraficoBarras(List<DadoEstatistico> dados) {
        // O Dataset é como se fosse a tabela de dados que o gráfico vai ler
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        for (DadoEstatistico dado : dados) {
            // (valor, legenda comum, categoria/eixo X)
            dataset.addValue(dado.getValor(), "Valores", dado.getCategoria());
        }

        // Criando o gráfico de fato
        return ChartFactory.createBarChart(
                "Comparação por Categoria (Barras)", // Título
                "Categorias",                       // Eixo X
                "Valores",                          // Eixo Y
                dataset,                            // Dataset com os dados
                PlotOrientation.VERTICAL,           // Orientação do gráfico
                false,                              // Incluir legenda?
                true,                               // Usar tooltips?
                false                               // Usar URLs?
        );
    }

    public JFreeChart criarGraficoPizza(List<DadoEstatistico> dados) {
        // Dataset específico para gráficos de Pizza
        DefaultPieDataset dataset = new DefaultPieDataset();
        
        for (DadoEstatistico dado : dados) {
            dataset.setValue(dado.getCategoria(), dado.getValor());
        }

        return ChartFactory.createPieChart(
                "Distribuição Percentual (Pizza)", // Título
                dataset,                           // Dataset com os dados
                true,                              // Incluir legenda?
                true,                              // Usar tooltips?
                false                              // Usar URLs?
        );
    }

    // --- Exportação do Gráfico como Imagem ---

    /**
     * Salva o gráfico gerado como ficheiro de imagem PNG.
     * @param grafico O gráfico JFreeChart a exportar.
     * @param ficheiro O ficheiro de destino.
     * @param largura Largura da imagem em pixels.
     * @param altura Altura da imagem em pixels.
     * @throws IOException Se houver erro ao gravar o ficheiro.
     */
    public void exportarComoImagem(JFreeChart grafico, File ficheiro, int largura, int altura) throws IOException {
        ChartUtils.saveChartAsPNG(ficheiro, grafico, largura, altura);
    }
}
