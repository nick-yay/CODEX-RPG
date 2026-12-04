package br.com.codexrpg;

public enum Item {
    POCAO("Poção de cura", Tipo.CONSUMIVEL, 0, 0, 0),
    ESPADA("Espada antiga", Tipo.ARMA, 5, 0, 0),
    ARCO("Arco reforçado", Tipo.ARMA, 4, 0, 0),
    CAJADO("Cajado rúnico", Tipo.ARMA, 4, 0, 0),
    MANTO("Manto de viagem", Tipo.ARMADURA, 0, 15, 2),
    PEITORAL("Peitoral de guarda", Tipo.ARMADURA, 0, 25, 3);

    public enum Tipo { CONSUMIVEL, ARMA, ARMADURA }

    private final String nome;
    private final Tipo tipo;
    private final int bonusDano;
    private final int bonusVida;
    private final int bonusDefesa;

    Item(String nome, Tipo tipo, int bonusDano, int bonusVida, int bonusDefesa) {
        this.nome = nome;
        this.tipo = tipo;
        this.bonusDano = bonusDano;
        this.bonusVida = bonusVida;
        this.bonusDefesa = bonusDefesa;
    }

    public String getNome() { return nome; }
    public Tipo getTipo() { return tipo; }
    public int getBonusDano() { return bonusDano; }
    public int getBonusVida() { return bonusVida; }
    public int getBonusDefesa() { return bonusDefesa; }
}
