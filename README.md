# ViDeGS — Visualização de Dados e Gráficos Estatísticos

Aplicação desktop em **Java Swing** com **JFreeChart** para visualização de dados estatísticos através de gráficos interativos.

## Funcionalidades

- **Entrada de Dados** — Inserção de categorias e valores numéricos
- **Estatísticas** — Cálculo automático de Média, Máximo e Mínimo
- **Gráfico de Barras** — Comparação visual entre categorias
- **Gráfico de Pizza** — Distribuição percentual dos valores
- **Exportação** — Guardar gráficos como imagem PNG

## Estrutura do Projeto

```
src/
├── Main.java                  ← Ponto de entrada
├── model/
│   └── DadoEstatistico.java   ← Modelo de dados
├── service/
│   └── GraficoService.java    ← Lógica de cálculos e gráficos
└── view/
    └── TelaPrincipal.java     ← Interface gráfica (Swing)
```

## Requisitos

- **JDK 8** ou superior
- **JFreeChart 1.5.6** (incluído na pasta `lib/`)

## Como Executar

```bash
# Compilar
javac -cp "lib/jfreechart-1.5.6.jar" -d out src/Main.java src/model/DadoEstatistico.java src/service/GraficoService.java src/view/TelaPrincipal.java

# Executar (Windows)
java -cp "out;lib/jfreechart-1.5.6.jar" Main

# Executar (Linux/Mac)
java -cp "out:lib/jfreechart-1.5.6.jar" Main
```

## Arquitectura

O projecto segue o padrão **Model-View-Service**:

| Camada | Responsabilidade |
|--------|------------------|
| **Model** | Representação dos dados (`DadoEstatistico`) |
| **View** | Interface gráfica do utilizador (`TelaPrincipal`) |
| **Service** | Lógica de negócio, cálculos e geração de gráficos (`GraficoService`) |

## Tecnologias

- Java Swing (GUI)
- JFreeChart 1.5.6 (Gráficos)
