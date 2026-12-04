package br.com.codexrpg;

public enum Classe {
    MAGO("Mago", 70, 12, "Bola de Fogo"),
    ARQUEIRO("Arqueiro", 90, 15, "Tiro Preciso"),
    GUERREIRO("Guerreiro", 130, 14, "Postura Defensiva"),
    MONGE("Monge", 105, 12, "Meditação"),
    LADINO("Ladino", 85, 16, "Ataque Furtivo");

    private final String nome;
    private final int vidaMaxima;
    private final int dano;
    private final String habilidade;

    Classe(String nome, int vidaMaxima, int dano, String habilidade) {
        this.nome = nome;
        this.vidaMaxima = vidaMaxima;
        this.dano = dano;
        this.habilidade = habilidade;
    }

    public String getNome() { return nome; }
    public int getVidaMaxima() { return vidaMaxima; }
    public int getDano() { return dano; }
    public String getHabilidade() { return habilidade; }
}
