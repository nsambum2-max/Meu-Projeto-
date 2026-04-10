package model;

/**
 * Classe responsável por representar os dados que serão usados no gráfico.
 * Isso faz parte da camada 'Model' (Modelo).
 */
public class DadoEstatistico {
    private String categoria;
    private double valor;

    // Construtor para inicializar o objeto com os dados
    public DadoEstatistico(String categoria, double valor) {
        this.categoria = categoria;
        this.valor = valor;
    }

    // Métodos Getters para acessar os dados
    public String getCategoria() {
        return categoria;
    }

    public double getValor() {
        return valor;
    }
}
