package br.com.codexrpg;

public final class Personagem {
    private final Classe classe;
    private int vida;

    public Personagem(Classe classe) {
        this.classe = classe;
        this.vida = classe.getVidaMaxima();
    }

    public Classe getClasse() { return classe; }
    public int getVida() { return vida; }
    public boolean estaVivo() { return vida > 0; }

    public void receberDano(int dano) {
        vida = Math.max(0, vida - dano);
    }
}
