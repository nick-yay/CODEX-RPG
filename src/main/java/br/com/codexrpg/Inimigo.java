package br.com.codexrpg;

public final class Inimigo {
    private final String nome;
    private final int dano;
    private final int experiencia;
    private final int pontosSkill;
    private final int ouro;
    private final Item item;
    private int vida;

    private Inimigo(String nome, int vida, int dano, int experiencia, int pontosSkill, int ouro, Item item) {
        this.nome = nome;
        this.vida = vida;
        this.dano = dano;
        this.experiencia = experiencia;
        this.pontosSkill = pontosSkill;
        this.ouro = ouro;
        this.item = item;
    }

    public static Inimigo daSala(Sala sala) {
        return switch (sala) {
            case PORTAO -> new Inimigo("Saqueador", 42, 9, 350, 6, 12, Item.MANTO);
            case CATACUMBA -> new Inimigo("Cavaleiro esquelético", 68, 13, 500, 6, 20, Item.PEITORAL);
            case BOSS -> new Inimigo("Guardião da Fenda", 120, 17, 900, 7, 60, Item.ESPADA);
            default -> throw new IllegalArgumentException("Esta sala não tem inimigos.");
        };
    }

    public String getNome() { return nome; }
    public int getVida() { return vida; }
    public int getDano() { return dano; }
    public int getExperiencia() { return experiencia; }
    public int getPontosSkill() { return pontosSkill; }
    public int getOuro() { return ouro; }
    public Item getItem() { return item; }
    public boolean estaVivo() { return vida > 0; }
    public void receberDano(int dano) { vida = Math.max(0, vida - dano); }
}
