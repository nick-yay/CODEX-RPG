package br.com.codexrpg;

public enum Classe {
    MAGO("Mago", 70, 12, 20, 22, "Bola de Fogo"),
    ARQUEIRO("Arqueiro", 90, 15, 24, 20, "Tiro Preciso"),
    GUERREIRO("Guerreiro", 130, 14, 20, 18, "Postura Defensiva"),
    MONGE("Monge", 105, 12, 22, 18, "Meditação"),
    LADINO("Ladino", 85, 16, 26, 24, "Ataque Furtivo");

    private final String nome;
    private final int vidaMaxima;
    private final int dano;
    private final int recursoMaximo;
    private final int danoHabilidade;
    private final String habilidade;

    Classe(String nome, int vidaMaxima, int dano, int recursoMaximo, int danoHabilidade, String habilidade) {
        this.nome = nome;
        this.vidaMaxima = vidaMaxima;
        this.dano = dano;
        this.recursoMaximo = recursoMaximo;
        this.danoHabilidade = danoHabilidade;
        this.habilidade = habilidade;
    }

    public String getNome() { return nome; }
    public int getVidaMaxima() { return vidaMaxima; }
    public int getDano() { return dano; }
    public int getRecursoMaximo() { return recursoMaximo; }
    public int getDanoHabilidade() { return danoHabilidade; }
    public String getHabilidade() { return habilidade; }

    @Override
    public String toString() { return nome; }
}
